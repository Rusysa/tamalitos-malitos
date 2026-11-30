# Tamalitos Malitos — Android

Aplicación Android en Kotlin con Jetpack Compose para clientes, pedidos, abonos, gastos, catálogo e informes. Los datos se guardan en SQLite y la operación del negocio no requiere internet ni una cuenta Google. Compatible con Android 8.1 o posterior.

## Respaldos

- **Local:** exporta o importa un JSON desde **Respaldo**. Conserva al menos una copia en una ubicación privada fuera de la app.
- **Google Drive:** tras configurar OAuth, abre **Respaldo → Autorizar Google Drive y respaldar** y confirma que la copia figura como verificada. Después puedes activar el respaldo automático (aproximadamente cada 12 horas, con red).
- **Restauración:** en **Ver respaldos de Google Drive** puedes elegir una copia por fecha. Confirmar reemplaza los datos locales, no los fusiona; se guarda primero una copia local de seguridad.

Las copias de Drive están en el espacio privado de la app, no en **Mi unidad**. No hay sincronización entre dispositivos ni cifrado adicional de los archivos JSON. Completa la [configuración de Google Cloud y la prueba con una cuenta real](docs/GOOGLE_DRIVE.md) antes de depender de Drive.

## Interfaz adaptable

- Las siete secciones y sus formularios usan Compose con componentes Material3.
- En teléfonos: Inicio, Clientes, Pedidos y Más para Gastos, Informes, Productos y Respaldo.
- Desde 600dp de ancho disponible: navegación lateral desplazable.
- Desde 840dp: directorio/ficha de cliente y lista/detalle de pedido simultáneos.
- Formularios con ancho limitado, desplazamiento, calendario Material y ajuste a teclado y poca altura.
- Selector claro/oscuro/sistema con preferencia persistente, tarjetas con iconos y gráficos de importes, estados y gastos.
- En **Apariencia → Espacio en pantalla**, elige densidad automática, compacta, muy compacta o cómoda en cualquier dispositivo.
- La rotación conserva navegación y borradores. Un inicio de proceso nuevo descarta referencias/borradores de una generación anterior por seguridad.

Los APK, el ZIP de entrega, las credenciales y los ajustes locales de Android Studio no se incluyen en Git. Después de clonar, configurar el SDK local y JDK17 en Android Studio.

## Abrir y compilar

Abrir esta carpeta como proyecto en Android Studio. Usar JDK17, SDK Android35 y aceptar las licencias del SDK. Gradle wrapper incluido; no es necesario instalar Gradle global.

En Windows, seleccionar un JDK17 instalado en **File > Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK** (se puede descargar desde ese selector). Configurar SDK Android35 en SDK Manager y sincronizar el proyecto. Android Studio crea `local.properties` con la ruta del SDK de ese equipo.

Para compilar desde PowerShell, configurar `JAVA_HOME` con la ruta local del JDK17 y ejecutar desde la raíz del proyecto:

    .\gradlew.bat assembleDebug testDebugUnitTest lintDebug --no-daemon --max-workers=1

En Linux, el instalador reproducible de herramientas propias (sin sudo) es:

    bash tools/bootstrap.sh
    source tools/env.sh
    ./gradlew assembleDebug testDebugUnitTest lintDebug --no-daemon --max-workers=1

El instalador descarga JDK17, Gradle8.11.1 y las herramientas oficiales del SDK a ~/.local/share/tamalitos-tools. No modifica el JDK del sistema. local.properties y tools/env.sh son específicos de esta máquina y se ignoran en Git.

El repositorio no fija `org.gradle.java.home`: usa el JDK seleccionado en Android Studio o `JAVA_HOME` al compilar desde la terminal. No publicar rutas absolutas de Java o del SDK en la configuración compartida.

APK de desarrollo generado por Gradle:

    app/build/outputs/apk/debug/app-debug.apk

Para instalar con depuración USB activada:

    adb install -r app/build/outputs/apk/debug/app-debug.apk

El APK generado es de desarrollo. Para distribuir la app, usa una firma de producción y registra su huella por separado en Google Cloud.

## Documentación

- [Instalación](docs/INSTALACION.md) y [manual de uso](docs/MANUAL.md).
- [Respaldos JSON de ejemplo](docs/ejemplos/README.md) para probar la app sin información real.
- [Google Drive](docs/GOOGLE_DRIVE.md): OAuth Android, respaldo y prueba de recuperación.
- [Arquitectura](docs/ARQUITECTURA.md) y [modelo de datos](docs/DATA.md).
- [Alcance](docs/ALCANCE.md), [rediseño](docs/REDISENO.md) y [verificación histórica](docs/VERIFICACION-COMPOSE.md).

## Pruebas

    source tools/env.sh
    ./gradlew testDebugUnitTest --no-daemon --max-workers=1
    ./gradlew connectedDebugAndroidTest --no-daemon --max-workers=1

La segunda orden necesita emulador/dispositivo. Las pruebas instrumentadas crean registros identificados como prueba, de modo que deben ejecutarse solo en dispositivos de pruebas, no con datos del negocio. No prueban Google en vivo sin configuración y cuenta autorizada.

QA de archivos y ventanas, solo contra un emulador desechable encendido con el APK instalado:

    python3 tools/native_saf_roundtrip.py
    python3 tools/compose_window_qa.py

La segunda prueba cambia temporalmente tamaño/densidad, abre el teclado y guarda un cliente sintético mediante `adb input`; restaura la geometría al terminar. No basta una acción semántica de Compose para demostrar que Android no tapa el botón con el teclado.

## Estructura

    app/src/main/java/com/tamalitos/malitos/   UI, reglas, SQLite y Drive
    app/src/test/                            pruebas JVM/Robolectric
    app/src/androidTest/                     pruebas en Android real/emulado
    docs/                                   documentación en español
    tools/                                  preparación y verificación
    Tamalitos_Malitos_Proyecto.docx           documento original intacto
