# App Revista Científica

## Menú lateral (NavigationView)

La app usa una sola `MainActivity` con `DrawerLayout`, `MaterialToolbar` y `NavigationView`. Las pantallas son Fragments conectados con Navigation Component (`res/navigation/nav_graph.xml`):

- **Revistas científicas** → ediciones → artículos → vista HTML (el PDF se descarga).
- **Acerca de la app**.
- **UTEQ en línea**: Noticias, Videos (YouTube) y TikTok oficiales de la UTEQ, que se abren en el navegador.

El encabezado del menú muestra la foto de perfil (se carga con Glide desde el SGA, con un avatar por defecto si no hay conexión), el nombre y un subtítulo. Para cambiarlos, edita `perfil_nombre`, `perfil_detalle` y `perfil_foto_url` en `app/src/main/res/values/strings.xml`.

## Revistas científicas de la UTEQ

<img src="screenshots/1.webp" width="300">

## Artículos científicos dentro de las revistas

<img src="screenshots/2.webp" width="300">

## Visualización en PDF o HTML

<img src="screenshots/3.webp" width="300">

## Ejemplo de visualización en HTML

<img src="screenshots/4.webp" width="300">
