# TomasPalmaCartelera

Aplicación 2 de Programación multimedia y dispositivos móviles (enunciado en `MyCartelera.pdf`).

Cartelera de cine para Android (Kotlin, ViewBinding):

- Pantalla principal con logo y `RecyclerView` en cuadrícula de 2 columnas (carteles con Glide).
- Al pulsar una película se abre `DetailActivity` con el cartel y la descripción (la película viaja en un `Intent`, `Parcelable`).
- Flecha de volver en la barra superior (`parentActivityName`).

Tests y capturas sin emulador (Robolectric): `./gradlew testDebugUnitTest` (genera `capturas/`).

La entrega es el PDF `memoria.pdf` (generado desde `memoria.Rmd`) y un `.zip` del proyecto.
