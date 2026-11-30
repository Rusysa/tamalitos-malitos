# Instalación en tu teléfono

## APK

Compila `assembleDebug` para generar `app/build/outputs/apk/debug/app-debug.apk`. Android mínimo: 8.1. Copia el APK al teléfono, ábrelo y permite temporalmente instalar desde la aplicación que lo abrió (Archivos, por ejemplo). No hace falta acceso a contactos, ubicación, cámara ni almacenamiento general: los archivos de respaldo se eligen con el selector de Android.

Esta versión no está publicada en Play Store. Está firmada con el certificado de desarrollo de esta máquina. Para distribuir públicamente se requiere preparar la firma de producción; no reutilizar el certificado debug como firma definitiva.

## Con Android Studio

Abrir la carpeta clonada como proyecto. Seleccionar JDK17 en la configuración de Gradle y SDK Android35. Android Studio genera `local.properties` con la ruta del SDK de cada computadora; ese archivo se ignora en Git. Las bibliotecas Kotlin/Android están fijadas para que la compilación sea reproducible.

En Windows:

1. En **File > Settings > Build, Execution, Deployment > Build Tools > Gradle**, seleccionar un JDK17 en **Gradle JDK**, o descargarlo desde ese selector.
2. Instalar SDK Android35 desde SDK Manager y sincronizar el proyecto con Gradle.
3. Elegir un emulador o teléfono de pruebas y pulsar **Run**.

Para compilar desde PowerShell, configurar `JAVA_HOME` con la ruta local del JDK17 y ejecutar:

    .\gradlew.bat assembleDebug --no-daemon --max-workers=1

Si aparece una ruta Linux en un error de `org.gradle.java.home`, actualizar el repositorio con `git pull`. Si persiste, revisar también `%USERPROFILE%\.gradle\gradle.properties` y quitar o corregir cualquier `org.gradle.java.home` que apunte a otra máquina. La configuración compartida no debe fijar rutas locales de Java.

En Linux, preparar las herramientas con `bash tools/bootstrap.sh` si es necesario. Después, desde la raíz del proyecto:

    source tools/env.sh
    ./gradlew assembleDebug --no-daemon --max-workers=1
    adb install -r app/build/outputs/apk/debug/app-debug.apk

## Google Drive: datos públicos de esta compilación

Paquete Android:

    com.tamalitos.malitos

Obtén la huella SHA-1 de tu compilación con `.\gradlew.bat signingReport` en Windows o `./gradlew signingReport` en Linux/macOS. Si recibiste un APK ya firmado, verifica ese archivo con `apksigner verify --print-certs <ruta-al-apk>`; la huella debug de otra computadora puede ser distinta.

Registra el paquete y la huella del APK instalado como cliente OAuth Android y sigue la [guía de Google Drive](GOOGLE_DRIVE.md). No se solicita ni incrusta contraseña de Google, token de acceso ni client secret.

## Antes de usar con información real

1. Practicar con un cliente y un pedido de prueba. Confirmar precio, fecha, punto de entrega y anticipo.
2. Exportar un respaldo local a una ubicación privada fuera de la app.
3. Verificar los saldos y registrar un abono de prueba.
4. Probar la restauración con datos de prueba; restaura todos los datos, no fusiona dispositivos.
5. Configurar Drive y completar su prueba real de ida y vuelta antes de confiar en el respaldo automático.
6. Proteger el teléfono y la cuenta Google con bloqueo y autenticación segura.

No desinstalar la app ni borrar sus datos sin una exportación externa: los archivos privados y la base SQLite se eliminan con esas acciones. Los archivos JSON exportados no tienen cifrado adicional de la aplicación.
