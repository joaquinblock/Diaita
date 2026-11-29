# Integración con relojes y balanzas vía Health Connect

La app no se conecta con cada marca: **lee todo de Health Connect**, el centro de datos de salud de Android. Cada reloj o balanza escribe ahí a través de la app de su fabricante. Para leerlo, la app tiene que ser Android nativa (Capacitor, ver [ADR 0002](../adr/0002-plataforma.md)); una PWA no puede.

> Relevamiento del 2026-11-27. Lo decidido (qué dato se usa y cómo) está en el [ADR 0001](../adr/0001-gasto-energetico.md), punto 2; este documento queda como referencia de marcas y permisos.

## Cómo llega el dato

```mermaid
flowchart LR
    R["Reloj"] -- "sincroniza [Bluetooth]" --> F["App del fabricante<br/>(Garmin Connect, Samsung Health, Zepp…)"]
    B["Balanza"] -- "sube el peso [Wi-Fi o Bluetooth]" --> F
    F -- "escribe registros [Health Connect API]" --> HC["Health Connect"]
    HC -- "lee con permiso [Capacitor plugin]" --> A["Nuestra app"]
```

- **El dato aparece cuando la app del fabricante sincroniza.** Garmin lo hace en segundo plano cada vez que el reloj se conecta al celu. Si esa app no sincroniza, Health Connect no tiene nada nuevo.
- **Casi todas las marcas solo escriben.** Garmin y Zepp mandan datos a Health Connect pero no leen nada de vuelta.
- **Las métricas propias de cada marca no viajan.** Body Battery, VO₂max, VFC, carga de entrenamiento y similares no tienen tipo en Health Connect.
- **En Android 14 o más nuevo**, Health Connect viene con el sistema. En Android 9 a 13 hay que instalar la app de Health Connect. Necesita Google Play services, así que no anda en celulares Huawei sin Google.

## Permisos que hay que pedir

Cada permiso se declara en el `AndroidManifest.xml` y el usuario lo aprueba uno por uno; lo puede revocar cuando quiera desde Health Connect. **Solo se piden los que la app usa:** Google Play revisa cada permiso declarado y exige que cada uno dé un beneficio claro.

### De acceso

| Permiso | Para qué |
|---|---|
| `android.permission.health.READ_HEALTH_DATA_IN_BACKGROUND` | Leer sin que la app esté abierta. Sin él, los datos se leen solo al abrirla |
| `android.permission.health.READ_HEALTH_DATA_HISTORY` | Leer más de **30 días hacia atrás** desde que se dio el permiso. Sin él, la historia previa queda cortada en 30 días |

### De datos

| Permiso | Dato | Para qué en la app | ¿Confiable? |
|---|---|---|---|
| `READ_WEIGHT` | Peso | Basal de Ten Haaf ([ADR 0001](../adr/0001-gasto-energetico.md)) y tendencia del peso para calibrar el gasto | **Sí**, el más sólido |
| `READ_BODY_FAT` | Grasa corporal | A definir | Orientativo (bioimpedancia) |
| `READ_STEPS` | Pasos | Detectar caminatas: bloques de ≥ 15 min a ≥ 100 pasos/min ([ADR 0001](../adr/0001-gasto-energetico.md)) | Sí |
| `READ_DISTANCE` | Distancia | Actividad del día | Sí |
| `READ_EXERCISE` | Sesiones de ejercicio (tipo y duración) | Cargar solas las actividades con su MET ([ADR 0001](../adr/0001-gasto-energetico.md)) | Sí, en tipo y duración |
| `READ_HEART_RATE` | Frecuencia cardíaca | A definir | Bastante; peor en series intensas |
| `READ_ACTIVE_CALORIES_BURNED` | Calorías activas | Solo como comparación | **No mucho:** 10 a 40 % de error |
| `READ_TOTAL_CALORIES_BURNED` | Calorías totales | Solo como comparación | **No mucho** |
| `READ_SLEEP` | Sueño | A definir | Orientativo |

Todos llevan el prefijo `android.permission.health.`. Lo que dice "A definir" no se pide hasta que tenga un uso (YAGNI).

### Otros requisitos

- **Pantalla de política de privacidad:** Health Connect exige que la app tenga una pantalla que explique para qué usa los datos, y la abre desde su propio diálogo de permisos.
- **Plugin de Capacitor:** `@capgo/capacitor-health` o `@capawesome-team/capacitor-health`. Los dos leen pasos y peso; confirmar en su README los tipos y el manejo de `READ_HEALTH_DATA_HISTORY` antes de elegir.

## Qué tan exacto es cada dato

Las calorías del reloj son su medición más floja. Una revisión de 65 estudios encontró más de 30 % de error en todas las marcas ([JMIR 2022](https://www.jmir.org/2022/1/e30791/)), y una de 2026 habla de 10 a 40 % incluso en relojes nuevos ([Frontiers 2026](https://www.frontiersin.org/journals/digital-health/articles/10.3389/fdgth.2026.1820224/full)). En [Shcherbina y otros (2017)](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC5491979/), ninguno de siete relojes bajó del 20 %.

Por eso el gasto real sale mejor de **lo que se come + la tendencia del peso** que de las calorías del reloj. El reloj aporta pasos y sesiones de ejercicio.

## Marcas

| Marca | App | ¿Escribe en Health Connect? | ¿Sincroniza sin abrir la app? | Balanza | Ojo con |
|---|---|---|---|---|---|
| **Garmin** ✅ | Garmin Connect | Sí: pasos, calorías, frecuencia cardíaca, distancia, pisos, sueño, peso, grasa corporal y entrenamientos | Sí | Index S2 por **Wi-Fi**, sin el celu cerca | Una sola vía. Reportes de pasos que faltan a veces y de la S2 sincronizando a destiempo. Tiene una API personal desde 2026-10, sin confirmar si está abierta |
| **Samsung** | Samsung Health | Sí: pasos, presión, glucosa y oxígeno confirmados por Samsung; peso y calorías sin confirmar | Sí | No tiene propia | El Galaxy Watch solo empareja con Android |
| **Amazfit** | Zepp | Sí, 26 tipos de datos | Sí | Combinable con Renpho | Una sola vía (dato de 2025-01) |
| **Renpho** | Renpho Health | Sí, peso y composición (fuente secundaria) | No: es Bluetooth, hay que tener el celu cerca | Sí | Confirmar el interruptor de Health Connect en la app |
| **Pixel Watch / Fitbit** | Google Health (ex Fitbit) | Sí: pasos, distancia y calorías | Sí | No tiene propia | En 2026, entrenamientos que no llegaban y pasos contados de más (ya corregido) |
| **Withings** ⚠️ | Withings | Sí | **Solo pagando** | Muy buenas, por Wi-Fi | Desde 2026-10, las cuentas nuevas necesitan Withings Plus (~US$ 100 por año) |
| **Xiaomi** ❌ | Zepp Life / Mi Fitness | Solo vía Google Fit, que se está dando de baja | No es confiable | Sí | La S200 solo funciona con Xiaomi Home |
| **Huawei** ❌ | Huawei Health | No: usa su propio Health Kit | — | Sí | Muchos de sus celulares no tienen Google Play services |
| **Apple Watch** ❌ | — | — | — | — | Solo funciona con iPhone |

**Recomendación del relevamiento:** Garmin para el reloj y la balanza. Es una sola app, la balanza va por Wi-Fi y no hay suscripción.

## Pendiente

- Relevar modelo por modelo los relojes que se consiguen en Argentina, con precio y si escriben en Health Connect.
- Confirmar en las páginas oficiales de Garmin y Samsung la lista exacta de datos que mandan.
- Confirmar si la API personal de Garmin está abierta y qué pide.
- Decidir qué permisos de "A definir" se usan.

## Fuentes

- Garmin: [Tom's Guide](https://www.tomsguide.com/wellness/fitness-trackers/garmin-clarifies-what-data-its-sharing-with-google-health-connect-heres-the-full-list), [Android Central](https://www.androidcentral.com/wearables/garmin/heres-everything-garmin-will-and-wont-share-with-google-health-connect), [foro: pasos faltantes](https://forums.garmin.com/apps-software/mobile-apps-web/f/garmin-connect-mobile-andriod/442637/android-health-connect---missing-steps-intermittently-during-sync-no-reconciliation/2066799), [manual Index S2](https://static.garmin.com/pumac/indexs2_OM_EN-SG.pdf), [foro: S2 sincroniza a destiempo](https://forums.garmin.com/sports-fitness/healthandwellness/f/index-s2-smart-scale/401720/index-s2-scales-not-syncing-weigh-ins-reliably-only-syncing-randomly-at-night-tried-removing-re-adding-via-hotspot-checked-wi-fi-protocols-attempted-manual-updates-no-progress-bar-and-repeated-the-process-multiple-times-still), [API personal](https://the5krunner.com/2026/10/22/garmin-personal-api/), [Developer Program](https://developer.garmin.com/gc-developer-program/overview)
- Samsung: [Samsung Developer](https://developer.samsung.com/health/blog/en/accessing-samsung-health-data-through-health-connect)
- Amazfit: [Gadgets & Wearables](https://gadgetsandwearables.com/2025/01/24/zepp-health-connect/)
- Renpho: [Sahha](https://sahha.ai/integrations/in/renpho)
- Fitbit: [comunidad Fitbit](https://community.fitbit.com/t5/Android-App/Exercise-data-no-longer-synching-to-Health-Connect/td-p/5824599), [estado de Fitbit](https://status.fitbit.com/incidents/8HyJLsVv9fGR4buCwoa9)
- Withings: [Android Authority](https://androidauthority.com/withings-apple-health-google-health-connect-sync-paywall-3724240)
- Xiaomi: [Android Authority](https://androidauthority.com/mi-band-samsung-health-3246266), [Xiaomi S200](https://www.mi.com/ae-en/xiaomi-smart-scale-s200/), [fin de las APIs de Google Fit](https://d.Android.com/health-and-fitness/guides/health-connect/migrate/fit-apis-end-of-service)
- Health Connect: [FAQ](https://developer.android.com/guide/health-and-fitness/health-connect/develop/frequently-asked-questions), [SDK beta: lectura en segundo plano e historial](https://android-developers.googleblog.com/2025/03/health-connect-jetpack-sdk-now-in-beta.html), [política de Google Play](https://support.google.com/googleplay/android-developer/answer/12991134)
- Plugins: [@capgo/capacitor-health](https://cdn.jsdelivr.net/npm/@capgo/capacitor-health@8.7.0/README.md), [Capawesome Health](https://capawesome.io/docs/sdks/capacitor/health/)
