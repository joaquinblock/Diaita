# 3: Ver mi gasto basal

**Tipo:** Story
**Estado:** terminado
**Funcionalidad:** Épica 2, gasto energético (Fase 1), #2

## Historia
Como **usuario**,
quiero **cargar mi sexo, edad, peso y altura**,
para **saber cuánto gasta mi cuerpo en reposo y tener la base de todos los cálculos de gasto**.

## Contexto
La basal se calcula con la ecuación de Ten Haaf ([ADR 0001](../adr/0001-gasto-energetico.md), punto 3.1), en kcal/día:

$$
\text{Basal} = 11{,}936 \times \text{peso (kg)} + 587{,}728 \times \text{altura (m)} - 8{,}129 \times \text{edad} + 191{,}027 \times \text{sexo} + 29{,}279
$$

con sexo = 1 para hombre y 0 para mujer. Esta story no tiene pantalla: se verifica con tests sobre el cálculo, la validación y el repositorio del perfil. La pantalla de Perfil es otra story, que se vincula con esta.

## Criterios de aceptación
- **CA1: Basal exacta y redondeo solo al mostrar**
  Dado un perfil de hombre de 80 kg, 178 cm y 26 años
  Cuando se calcula la basal
  Entonces el cálculo devuelve 2009,98784 sin redondear, y el formateador de presentación lo muestra como "2.010 kcal". El de una mujer con los mismos datos devuelve 1818,96084 ("1.819 kcal")
- **CA2: Primer arranque sin perfil**
  Dado una base vacía
  Cuando se lee el perfil
  Entonces el repositorio devuelve `null`, sin lanzar una excepción
- **CA3: Guardar y editar el perfil**
  Dado que guardé un perfil con 80 kg y después lo actualicé a 78 kg
  Cuando la app abre de nuevo sobre la misma base
  Entonces hay un único perfil, con 78 kg
- **CA4: Valores límite válidos**
  Dado un perfil con edad 18 o 100, peso 30 o 300 kg, o altura 100 o 250 cm
  Cuando se valida
  Entonces pasa sin error
- **CA5: Valores inválidos**
  Dado un perfil con edad, peso o altura fuera de rango, negativa, 0, NaN o Infinity, o con un sexo que no es `male` ni `female`
  Cuando se valida
  Entonces la validación marca qué campo falla y cuál es su rango, y el perfil no se puede guardar
- **CA6: Aviso desde los 36 años**
  Dado un perfil de hombre de 80 kg y 178 cm
  Cuando se calcula la basal con 35 años
  Entonces devuelve el resultado completo sin aviso
  Y con 36 años devuelve el mismo resultado completo, calculado con la misma ecuación, más un campo `warning` con el texto: "Esta ecuación se validó en deportistas recreativos de 18 a 35 años. A partir de los ~35–40 años suele bajar la proporción de masa magra respecto al peso total, así que la estimación puede desviarse respecto a una calorimetría real."

## Fuera de alcance
- La pantalla de Perfil y el ícono de info con la fuente.
- El trabajo, el objetivo y el ritmo del perfil.
- El peso de la tendencia: por ahora es el peso cargado en el perfil.

## Notas técnicas
- La validación es un único esquema Zod. En la pantalla de Perfil se usa el mismo con React Hook Form y el error se ve mientras se escribe o al salir del campo, sin esperar a que el usuario toque Guardar.
- Rangos válidos (criterio de la app; la edad mínima de 18 sale de Ten Haaf): edad 18–100, peso 30–300 kg, altura 100–250 cm, límites incluidos.
- La edad y la altura son enteros (la altura en cm, como se mide en antropometría); el peso acepta decimales. El cálculo pasa la altura a metros para Ten Haaf (178 cm → 1,78 m).
- Convención de ausencia: `null` cuando algo no existe en la base (`Promise<Profile | null>`); `undefined` solo para campos opcionales (`warning?: string`).
- El aviso no bloquea: la fórmula sirve igual, solo se comunica que puede tener más desvío.

## Definition of Done
- [ ] Cada criterio tiene un test que pasa
- [ ] Review aprobada
- [ ] Documentación afectada actualizada
