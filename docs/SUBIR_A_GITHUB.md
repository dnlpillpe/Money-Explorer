# Como subir Money Explorer a GitHub y obtener el APK

Esta guia no necesita instalar Git ni Android Studio: se hace todo desde el navegador.

## 1. Crear el repositorio

1. Entra en <https://github.com/new>.
2. **Repository name**: `money-explorer-android`
3. Visibilidad: `Public` (o `Private`, funciona igual).
4. **No** marques "Add a README file" ni ninguna otra casilla.
5. Pulsa **Create repository**.

## 2. Subir los ficheros

1. Descomprime `money-explorer-android.zip` en tu ordenador. En la raiz deben quedar
   directamente `app/`, `database/`, `docs/`, `gradle/`, `.github/`, `build.gradle.kts`,
   `settings.gradle.kts`, `gradle.properties`, `gradlew`, `gradlew.bat` y `README.md`.
2. En la pagina del repositorio recien creado pulsa **uploading an existing file**.
3. Arrastra **el contenido** de la carpeta descomprimida (no la carpeta en si).
4. Espera a que suban todos los ficheros y pulsa **Commit changes**.

> Si la carpeta `.github` no aparece al arrastrar, activa la vista de archivos ocultos en tu
> sistema, o crea los dos workflows a mano con **Add file > Create new file** usando las
> rutas `.github/workflows/android-build.yml` y `.github/workflows/release.yml`.

## 3. Ver la compilacion

1. Ve a la pestana **Actions** del repositorio.
2. Deberia haberse lanzado el workflow **Android Build**.
3. Si no arranca solo: **Android Build > Run workflow > Run workflow**.
4. Cuando termine en verde, abre la ejecucion y descarga el artefacto **app-debug**: dentro
   esta `app-debug.apk`.

La primera ejecucion tarda mas de lo normal porque descarga Gradle, el SDK de Android y los
artefactos de Robolectric.

## 4. Publicar la Release con el APK

1. En tu ordenador no hace falta hacer nada: ve a la pestana **Releases** del repositorio.
2. Pulsa **Create a new release**.
3. En **Choose a tag** escribe `v1.0.0` y elige *Create new tag on publish*.
4. Titulo: `Money Explorer v1.0.0`.
5. Pulsa **Publish release**.

Al publicar la etiqueta se lanza el workflow **Release**, que vuelve a ejecutar las pruebas,
compila el APK, lo renombra a `MoneyExplorer-v1.0.0.apk` y lo adjunta a la Release.

## 5. Instalar el APK en un movil Android

1. Descarga `MoneyExplorer-v1.0.0.apk` desde la Release.
2. Abrelo en el telefono y permite la instalacion de origenes desconocidos si Android lo pide.
3. La aplicacion no pide ningun permiso al instalarse.

## Si algo falla

- Abre la ejecucion roja en **Actions** y mira el paso que ha fallado.
- Los errores mas probables en la primera compilacion son de descarga de dependencias:
  volver a lanzar el workflow (**Re-run all jobs**) suele resolverlos.
- El informe de pruebas se sube siempre como artefacto `informe-pruebas`, incluso si fallan.
