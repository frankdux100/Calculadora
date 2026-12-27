# Calculadora para Android

Kotlin, Jetpack Compose, Material 3 y MVVM. Sin anuncios, sin internet y sin permisos.
Funciona desde Android 7.0 (API 24) y apunta a Android 17 (API 37).

![Vista previa simulada, no es una captura de la app](docs/vista-previa-simulada.png)

El proyecto todavía no incluye el APK. Hay dos maneras de generarlo. Elige una.

## Opción A: con Android Studio

1. Descarga la versión más reciente de Android Studio desde https://developer.android.com/studio e instálala.
   Este proyecto necesita Android Studio Rabbit 2 (2026.2.2) o posterior.
2. Descomprime `Calculadora.zip`. No lo abras desde dentro del ZIP.
3. En Android Studio elige **Open** y selecciona la carpeta `Calculadora`, la que contiene `settings.gradle.kts`.
4. Espera a que termine la sincronización (barra inferior). La primera vez descarga bastante y puede tardar varios minutos.
   Si pide instalar un SDK o aceptar una licencia, acepta.
5. En el menú, elige **Build > Generate App Bundles or APKs > Generate APKs**.
   El nombre puede variar un poco según la versión.
6. Al terminar aparece un aviso con el enlace **locate**. El archivo está en
   `app/build/outputs/apk/debug/app-debug.apk`.

## Opción B: sin instalar nada, con GitHub

1. Crea una cuenta gratuita en https://github.com e inicia sesión.
2. Pulsa **+ > New repository**, ponle el nombre `Calculadora` y pulsa **Create repository**.
3. En la página del repositorio vacío pulsa **uploading an existing file**.
4. Descomprime `Calculadora.zip`, abre la carpeta `Calculadora` y arrastra **todo su contenido** a la página.
   Incluye la carpeta `.github`. En Mac está oculta: pulsa `Cmd + Shift + .` para verla.
5. Espera a que suban todos los archivos y pulsa **Commit changes**.
6. Abre la pestaña **Actions**. Verás "Generar APK" en marcha. Espera la marca verde.
7. Entra en esa ejecución, baja hasta **Artifacts** y descarga **Calculadora-APK**.
   Es un ZIP con `Calculadora.apk` dentro.

Si en **Actions** no aparece nada, faltó la carpeta `.github`. Pulsa **Add file > Create new file**, escribe como
nombre `.github/workflows/generar-apk.yml`, pega el contenido de ese archivo del proyecto y guarda.

## Instalar el APK en tu celular

1. Envía el archivo `.apk` al celular por cable USB, Google Drive o correo.
2. Ábrelo desde la app **Archivos** o desde las descargas.
3. Android pedirá permitir la instalación desde esa app. Pulsa **Ajustes** y activa **Permitir de esta fuente**.
4. Vuelve atrás y pulsa **Instalar**. Si Play Protect avisa de que no conoce la app, es normal en una app
   que no viene de Play Store: abre los detalles y elige instalar.
5. Después puedes volver a desactivar el permiso del paso 3.

Si más adelante generas otro APK en un equipo distinto (o con GitHub), Android puede rechazar la actualización porque
la firma de prueba cambia. Desinstala la versión anterior y vuelve a instalar. Esto borra el historial.

## Estructura

| Carpeta | Contenido |
| --- | --- |
| `domain` | Motor de cálculo con BigDecimal, reglas de escritura y formato de números |
| `data` | Historial y ajustes guardados en el teléfono |
| `ui` | ViewModel, pantalla, teclado, historial y medidas adaptables |
| `ui/theme` | Colores de ambos modos, tipografía y animación del tema |
| `app/src/test` | Pruebas unitarias |

Para ejecutar las pruebas: `./gradlew testDebugUnitTest` (en Windows, `gradlew.bat testDebugUnitTest`).

La fuente Nunito se usa con licencia SIL Open Font License (`licencias/Nunito-OFL.txt`).
