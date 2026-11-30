# Arquitectura y mantenimiento

Tamalitos Malitos es una app Android de un solo módulo (`app`), sin servidor propio. La base SQLite del teléfono es la fuente de datos. Sólo el respaldo de Drive usa internet.

| Componente | Responsabilidad |
| --- | --- |
| `MainActivity`, `TamalitosApp`, `Ui*.kt` | Pantallas Compose/Material 3, navegación adaptable, formularios y selector de documentos de Android. |
| `BusinessViewModel`, `UiSession` | Estado de la interfaz y borradores; las consultas y escrituras se ejecutan fuera del hilo de interfaz. |
| `BusinessStore`, `BusinessMutationCoordinator` | SQLite, transacciones y generación de datos. Una restauración invalida editores y operaciones ligados a la generación anterior. |
| `Models`, `BusinessRules` | Entidades, validaciones y cálculos monetarios en centavos de MXN. |
| `DriveController`, `DriveApi`, `DriveHttpsTransport`, `DriveSnapshot` | Autorización, historial, verificación de archivos y transferencias a Drive. Los tokens no se persisten en la app. |
| `DriveBackupWorker`, `DriveRuntime`, `DriveState` | Programación con WorkManager y estado de conexión/última copia verificada. |

## Flujos de respaldo

- **Exportación local:** se obtiene una instantánea SQLite y se escribe al destino elegido. Se relee el archivo antes de declarar éxito.
- **Subida a Drive:** se exporta SQLite antes de iniciar la transferencia. Se sube a `appDataFolder` y se comprueba el archivo remoto exacto. Sólo después se marca verificado y se aplica la retención.
- **Restauración de Drive:** la lista usa sólo metadatos. Al elegir una entrada, se verifica y descarga ese ID con la misma autorización; el usuario confirma por separado. No se fusionan bases.
- **Restauración local o de Drive:** antes de reemplazar, se escribe y comprueba una copia de seguridad local. La validación y la transacción SQLite evitan reemplazos parciales. Las copias internas se pierden al desinstalar; expórtalas si necesitas conservarlas.

El esquema y el formato de intercambio se describen en [DATA.md](DATA.md). Un cambio incompatible necesita una migración explícita y pruebas con respaldos de versiones anteriores.

## Verificación

- `testDebugUnitTest`: reglas, transacciones, JSON, protocolo Drive simulado y semántica Compose con Robolectric.
- `lintDebug`: revisión estática de Android.
- `connectedDebugAndroidTest`: pruebas en dispositivo/emulador desechable; no ejecutar sobre datos reales.
- [Prueba real de Drive](GOOGLE_DRIVE.md#4-prueba-real-obligatoria-antes-de-uso): configurar OAuth para la firma exacta de la app, comprobar autorización, subida, restauración de una versión anterior y programación. Las pruebas con respuestas simuladas no sustituyen este paso.
