# ADR 0007: Historial de peso, peso estimado y objetivo

- **Estado:** aceptada
- **Fecha:** 2026-12-22
- **Origen:** spike de Health Connect (`spike-android/`, en el tag `ts-final`) y [ticket 17](../stories/17-android-nativo.md)
- **Reemplaza, del [ADR 0001](0001-gasto-energetico.md):** "Un pesaje por día" (punto 2), la EMA (puntos 4.3 y 6.4), "El % de grasa no se guarda" (punto 5.1.1) y el reinicio con cualquier cambio de objetivo (punto 4.2)

## Resumen

Diaita guarda su propio historial, con un pesaje por día. De ahí calcula el **peso estimado**, que es el promedio de los últimos 7 días. Cada objetivo (bajar, mantener o ganar músculo) es una fila nueva, y su meta puede ser un peso o un porcentaje de grasa.

## Contexto

- En el spike, la balanza escribió tres registros en un minuto, porque la persona se bajó y se volvió a subir. El primero era el más alejado de los otros dos.
- Sin un permiso extra, Health Connect solo deja leer desde 30 días antes de dar el permiso, y no tiene los pesos cargados a mano. La recalibración y el gráfico necesitan un historial que dure.
- Un pesaje suelto oscila por el agua: no sirve como "tu peso".
- El objetivo cambia con el tiempo: déficit, mantenimiento, volumen y de nuevo déficit.

## Decisión

### 1. Qué pesaje cuenta

1. **Sesión:** pesajes seguidos, cada uno a menos de 5 minutos del anterior.
2. **El pesaje del día es el último de la primera sesión** del día, en la hora local.

| Hora (dato real) | Peso | ¿Cuenta? |
|---|---|---|
| 16:29:47 | 85,0 kg | No |
| 16:30:04 | 83,1 kg | No |
| 16:30:49 | 83,6 kg | **Sí**, es el último de la sesión |
| 21:00:00 (supuesto) | 84,4 kg | No, es otra sesión |

### 2. Tabla `pesaje`

El peso es un atributo multivaluado del perfil, así que va en su propia tabla. No lleva FK porque hay un solo usuario.

| Columna | Regla |
|---|---|
| `id_pesaje` | Clave |
| `momento` | Obligatorio. El instante, en milisegundos UTC (SQLite no tiene `timestamptz`) |
| `fecha` | Obligatoria y **única**. El día local al que pertenece |
| `peso_kg` | Obligatorio, de 30 a 300 |
| `grasa_pct` | `null` si no se midió |
| `origen` | Obligatorio: `manual` o el paquete de la app que lo escribió (`com.renpho.health`) |

- **`fecha` nunca se carga:** se calcula de `momento` y la zona horaria, en un solo lugar.
- **La balanza se copia a la tabla** cada vez que se lee Health Connect. Leer dos veces lo mismo no cambia nada. Los pesajes que no cuentan no se guardan.
- **La carga manual es para hoy:** el usuario pone los kg, y la app completa la fecha y la hora. Es un pesaje más del día, con la misma regla: si llega 5 minutos o más después del que ya cuenta, no lo reemplaza y la app lo dice.

### 3. Lo que se calcula y no se guarda

| Dato | Cálculo |
|---|---|
| **Peso estimado** | Promedio de los pesajes de los últimos 7 días |
| **Grasa estimada** | Igual, con los pesajes que la midieron |
| **Masa magra** | peso × (1 − grasa). Ejemplo: 83,6 kg con 19,9 % son **67,0 kg**. La de cada pesaje sale de la vista `v_pesaje`; la actual, del peso y la grasa estimados |

- El peso estimado pide **3 pesajes en los 7 días**. Con menos, queda el último estimado que los tuvo; si nunca hubo uno, el promedio de lo que haya.
- `perfil` no guarda el peso: la basal usa el peso estimado.
- **`perfil` guarda `fecha_nacimiento`, no la edad:** la edad se calcula con la fecha de hoy, que entra como parámetro. Tiene que dar de 18 a 100 años.
- **La basal y el gasto teórico tampoco se guardan:** salen del perfil y del peso estimado.
- **La recalibración no usa el peso estimado:** sigue con la recta sobre todos los pesajes de la ventana (ADR 0001, punto 4.3).
- **La masa magra no es el músculo:** también cuenta agua, huesos y órganos. Health Connect no tiene un tipo de dato para el músculo.

### 4. Tabla `objetivo`: una fila por etapa

| Columna | Regla |
|---|---|
| `id_objetivo` | Clave |
| `fecha_inicio` | Obligatoria y **única** |
| `tipo` | Obligatorio: bajar, mantener o ganar |
| `meta_peso_kg` | De 30 a 300 |
| `meta_grasa_pct` | Mayor que 0 y menor que 100 |
| `ritmo_pct_semana` | El ritmo R del ADR 0001, punto 5.1: de 0,25 a 1 al bajar y de 0,25 a 0,5 al ganar. Siempre positivo: `tipo` dice si sube o baja |

- **Bajar y ganar llevan una sola meta y un ritmo.** La columna cargada dice qué eligió el usuario; la otra queda en `null`. **Mantener** lleva las tres en `null`. Se valida en Kotlin: un objetivo que no cumple no se puede crear.
- **El vigente es el último que empezó.** No hay fecha de fin: es el inicio del siguiente. Sin filas, no hay objetivo.
- **Todo cambio es una fila nueva**, sea de tipo, de meta o de ritmo. Si hay dos cambios el mismo día, vale el último (upsert por `fecha_inicio`). Las etapas viejas no se editan.
- **La recalibración se reinicia solo si cambia `tipo`:** pasar de déficit a mantener mueve agua y glucógeno; pasar de 15 % a 12 % no. El reinicio no se guarda, se calcula: la ventana empieza donde arrancó la racha actual del mismo tipo.

| `fecha_inicio` | `tipo` | Meta | ¿Reinicia? |
|---|---|---|---|
| 22/12 | bajar | 15 % | Sí, es el primero |
| 10/02 | bajar | 12 % | No, sigue desde el 22/12 |
| 10/04 | mantener | — | Sí, desde el 10/04 |

**Meta por grasa:** el porcentaje queda fijo y los kg se calculan en el momento, con la masa magra actual:

$$
\text{Peso objetivo} = \frac{\text{masa magra}}{1 - \%\text{ grasa objetivo}}
$$

- **Ejemplo:** con 67,0 kg de masa magra, el 15 % son 67,0 ÷ 0,85 = **78,8 kg**. La pantalla aclara que dependen de la masa magra de hoy.
- Necesita una grasa medida. Sin ella no se pueden calcular los kg, y la app lo dice.
- **Se llega** cuando el peso estimado o la grasa estimada, según la meta, cruza el valor.

## Alternativas descartadas

| Alternativa | Por qué no |
|---|---|
| Contar el primer pesaje del día | En el ejemplo daba 85,0 kg |
| Contar el último del día | A la noche pesás más, por la comida y el agua |
| `origen` y `app` en dos columnas | Una se deduce de la otra: hay que controlar que coincidan |
| Fecha y hora en dos columnas, sin el instante | Un cambio de zona horaria desordena los pesajes |
| Guardar el peso estimado en `perfil` | Queda viejo con cada pesaje nuevo |
| Guardar la edad en `perfil` | Queda vieja en cada cumpleaños |
| EMA de 20 días como tendencia | Se atrasa unos 10 días; el promedio de 7, unos 3 |
| Guardar las dos metas, la elegida y la calculada | No se sabe cuál se eligió, y la calculada queda vieja |
| `meta_tipo` y `meta_valor` | Mezcla kg y % en una columna |
| El objetivo en columnas de `perfil` | Cada etapa nueva pisaría a la anterior |
| Meta en kg de músculo | Con el peso y la grasa solo se deduce la masa magra |
| Triggers para reforzar las reglas | Escribe una sola app, y el DAO solo deja guardar y leer |

## Consecuencias

- Corregir un pesaje malo es volver a pesarse, o volver a cargarlo, antes de los 5 minutos.
- El historial dura aunque se revoque el permiso o se cambie de balanza.
- **Negativa:** si el que sale mal es el último de la sesión, cuenta igual.
- **Negativa:** la balanza estima la grasa, y su error pasa a los kg del objetivo.
- **Negativa:** si se borra un pesaje en Health Connect, la copia de Diaita queda.
- **Negativa:** los 5 minutos, los 7 días y los 3 pesajes son criterio de la app.

## Pendiente

- Guardar el gasto recalibrado, una fila por revisión, porque cada una parte del vigente. Se define en el ticket de la recalibración.
- Guardar el gasto y la meta de cada día al cerrarlo, para que cambiar el perfil no cambie los días pasados. Se define en el ticket del Diario.
- Cargar a mano el peso de un día pasado, y corregir o borrar uno guardado.
- Agua y hueso: Health Connect los admite; falta ver si la balanza los manda y para qué se usarían.
- El objetivo por grasa al ganar músculo: la cuenta supone que la masa magra no cambia, y ahí cambia.
