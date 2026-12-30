<p align="center">
  <img src="https://raw.githubusercontent.com/YungFozter/App_Sant/master/app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" alt="App Sant" width="112">
</p>

<h1 align="center">App Sant · Detalle Sant</h1>

<p align="center">
  <strong>Documenta cada servicio técnico, de la recepción a la entrega.</strong><br>
  Aplicación Android para registrar equipos, fallas, reparaciones, clientes y firmas, y generar un informe PDF para compartir.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 10 o superior">
  <img src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose y Material 3">
  <img src="https://img.shields.io/badge/Almacenamiento-Local-546E7A?style=for-the-badge&logo=android&logoColor=white" alt="Almacenamiento local">
</p>

<p align="center">
  <a href="#qué-es-detalle-sant">Acerca del proyecto</a> ·
  <a href="#flujo-de-trabajo">Flujo de trabajo</a> ·
  <a href="#funcionalidades">Funcionalidades</a> ·
  <a href="#ejecución">Instalación</a>
</p>

---

## ¿Qué es Detalle Sant?

Detalle Sant es una aplicación Android para organizar servicios de reparación o mantenimiento de equipos electrónicos. Ayuda a documentar quién entrega el equipo, su identificación y estado reportado, el trabajo realizado, las fechas acordadas y el importe. El detalle se puede guardar en el historial y convertirse en un PDF que se comparte desde el dispositivo.

La aplicación está desarrollada con Kotlin y Jetpack Compose, y está pensada para operar localmente en un teléfono. Su interfaz usa una plantilla visual de servicio con la identidad incluida en el proyecto.

## Flujo de trabajo

```mermaid
flowchart LR
    A[Iniciar sesión en el dispositivo] --> B[Seleccionar o registrar cliente]
    B --> C[Crear detalle del servicio]
    C --> D[Agregar equipos, fallas, reparaciones e importes]
    D --> E[Anotar recepción y fecha de entrega]
    E --> F[Agregar notas y firmas si corresponde]
    F --> G[Guardar en el historial]
    G --> H[Generar PDF]
    H --> I[Compartir el documento]
    G --> J[Editar o marcar como finalizado]
```

## Funcionalidades

- **Registro de servicios:** agrega uno o varios equipos a un mismo detalle.
- **Ficha técnica por equipo:** registra equipo, marca, modelo, falla reportada, reparación e importe.
- **Datos del cliente:** guarda nombre, NIT y teléfono en un directorio reutilizable.
- **Fechas y notas:** incorpora fecha de recepción, fecha de entrega y observaciones al documento.
- **Firmas:** crea y guarda firmas dibujadas para el remitente y el cliente/destinatario; pueden añadirse al PDF.
- **Historial:** consulta los detalles pendientes y finalizados, abre registros, los edita o elimina.
- **PDF para compartir:** genera un documento paginado con datos del servicio, cliente, equipos, totales, notas y firmas seleccionadas. El archivo se guarda en Descargas y se puede compartir con otras aplicaciones.
- **Respaldo y restauración:** exporta clientes, detalles e imágenes de firmas en un archivo `.santbackup`, o importa una copia en el dispositivo.
- **Perfil local:** administra los datos del usuario y opciones disponibles desde la pantalla de perfil.

## Privacidad y almacenamiento

La versión actual guarda clientes, detalles y firmas en archivos privados de la aplicación en el dispositivo. El perfil se almacena localmente mediante DataStore. No se observa una base de datos remota ni sincronización en la nube; cambiar de teléfono o desinstalar la aplicación puede dejar los datos atrás. Exporta respaldos periódicamente y guárdalos en un lugar seguro.

La pantalla de registro almacena la contraseña en preferencias locales sin un servicio remoto de autenticación. No reutilices contraseñas importantes en esta versión y evita guardar información sensible hasta que exista un mecanismo de autenticación y protección adecuado.

## Tecnologías

- **Plataforma:** Android nativo.
- **Lenguaje:** Kotlin 2.2.
- **Interfaz:** Jetpack Compose y Material 3.
- **Navegación:** Navigation Compose.
- **Preferencias:** DataStore Preferences.
- **Serialización y archivos de datos:** Gson y archivos JSON privados.
- **Documentos:** `PdfDocument` de Android y `FileProvider` para compartir PDF.
- **Build:** Android Gradle Plugin 8.13.2 y Gradle Wrapper 9.1.

## Requisitos

- Android Studio con soporte para Kotlin y Jetpack Compose.
- JDK 17 y Android SDK 36 para compilar.
- Android 10 (API 29) o superior para instalar y ejecutar la app.

## Ejecución

1. Clona el repositorio:

   ```bash
   git clone https://github.com/YungFozter/App_Sant.git
   ```

2. Abre la carpeta `App_Sant` en Android Studio y espera a que Gradle sincronice el proyecto.
3. Selecciona un dispositivo o emulador Android 10 o superior.
4. Ejecuta la configuración `app` desde Android Studio.

También puedes compilar el APK de depuración desde la terminal:

```bash
# Linux / macOS
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/`.

## Estructura del proyecto

```text
.
├── app/src/main/java/com/example/detalle_sant/
│   ├── data/                 # Modelos, repositorios y transferencia de datos
│   ├── ui/                   # Pantallas Compose de clientes, servicios e historial
│   ├── util/                 # Generación y formato de documentos PDF
│   └── MainActivity.kt       # Entrada y navegación de la aplicación
├── app/src/main/res/         # Iconos, plantilla y recursos Android
├── app/src/test/             # Pruebas unitarias
├── app/src/androidTest/      # Pruebas instrumentadas
├── gradle/                   # Versiones y configuración del Wrapper
├── app/build.gradle.kts      # Configuración del módulo Android
└── settings.gradle.kts       # Configuración del proyecto
```

---

<p align="center">
  Proyecto Android desarrollado con Kotlin y Jetpack Compose · <a href="https://github.com/YungFozter/App_Sant">Explorar el código fuente</a>
</p>
