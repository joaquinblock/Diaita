# TODO

Trabajo fuera del alcance del ticket en curso, para tomar en otro ticket.

## Datos de alimentos y medidas

Salen de la pantalla Plan del mockup, que se sacó con el [ADR 0004](adr/0004-organizacion-de-la-app.md).

- [ ] (Medio) **Pan casero:** pesar el pan entero al salir del horno y una rodaja. Con 500 g da 421 kcal cada 100 g; con 750 g, 281.
- [ ] (Medio) **Mignon tostado:** faltan grasas, carbos, azúcares y fibra.
- [ ] (Medio) **Factor de colmada** para dulce de leche, miel, mermelada, avena y azúcar en cuchara ([ADR 0003](adr/0003-alimentos-y-medidas.md), pendiente).
- [ ] (Bajo) **Chorro de aceite:** pesar la botella antes y después.
- [ ] (Bajo) **Cuchara verde de Tang:** es un medidor, así que hay que medirla con agua; hoy tiene 11 ml estimados.
- [ ] (Medio) **Densidades** del resto de los alimentos que van en recipiente (dulce de leche, miel, mermeladas, harina, arroz), crudos y cocidos, con su fuente.

## Repo

- [ ] (Bajo) **Imágenes del mockup a WebP:** hoy son PNG y ocupan unos 20 MB.
- [ ] (Bajo) **`jumbo.json` en un repo público:** decidir si los datos sacados del supermercado se quedan versionados o se regeneran con `recolectar.py`.

## Motor de gasto energético

- [ ] (Medio) **Fase 2: recalibración con el peso (TDEE empírico).** Ya decidida en el [ADR 0001](adr/0001-gasto-energetico.md), punto 4. Depende del registro de comidas y del de pesajes. Antes de implementarla, cerrar el pendiente de cómo se trata el repunte de agua al empezar una pausa o el mantenimiento.

## Base de datos

- [ ] (Medio) **Segunda pestaña:** hoy muestra "No se pudo abrir la base" con el motivo de SQLite, porque `opfs-sahpool` no deja abrir el pool desde dos pestañas a la vez. Conviene detectarlo y mostrar un mensaje propio ("La app ya está abierta en otra pestaña"). Surgió en el ticket 9.
- [ ] (Bajo) **Worker que no carga:** si falla el script del worker, los pedidos quedan esperando sin error y la app no muestra nada. Habría que escuchar `worker.onerror` en `openAppDatabase` y rechazar con el motivo.

## Documentación

- [ ] (Bajo) **README desactualizado:** dice "Hay 6 tablas" y su diagrama ER no tiene `rango_tamano` ni las columnas `descripcion`, `base_referencia`, `verificada` y `nota`. El esquema real es la migración `0001-esquema-comida.sql` (8 tablas).
- [ ] (Bajo) **Ticket 9:** el criterio de la base persistente dice `npm run preview`, y el proyecto usa `pnpm run preview`.

## App

- [ ] (Bajo) **Logo e íconos:** la PWA usa una "D" blanca sobre tostado, provisoria. La propuesta es la manzana con la aguja de balanza, redibujada como SVG sin texto, con pocas marcas gruesas y dentro de la zona segura del ícono *maskable*. Falta decidir el color (verde oscuro o el tostado de la app) y corregir el nombre, que dice "Daitia". Después, regenerar los PNG de `public/`.
