# Respaldos de ejemplo

Cada archivo es un respaldo completo con datos ficticios: 10 clientes, 10 productos (uno inactivo), 10 pedidos, 10 artículos de pedido, de 10 a 12 pagos y 10 gastos. Los nombres y puntos de entrega son inventados; no se incluyen números de teléfono ni domicilios personales. Los datos no se cargan al instalar la app.

| Archivo | Estado del pedido de Mariana Solverde | Saldo pendiente |
| --- | --- | ---: |
| [demo-01-sin-anticipo.json](demo-01-sin-anticipo.json) | Pendiente, sin anticipo | $300 MXN |
| [demo-02-con-anticipo.json](demo-02-con-anticipo.json) | En preparación, con un anticipo de $150 | $150 MXN |
| [demo-03-liquidado.json](demo-03-liquidado.json) | Entregado y pagado | $0 MXN |

## Cómo usarlos

1. Copia cualquiera de los JSON al dispositivo o emulador de pruebas.
2. En la app, abre **Respaldo → Importar respaldo local** y elige el archivo. **Importar reemplaza todos los datos locales; no agrega sólo los ejemplos.** Usa una instalación de pruebas o exporta primero los datos reales fuera de la app.
3. En **Pedidos**, busca «Mariana Solverde» y revisa el saldo. Para los informes por periodo, elige fechas entre el 27 de noviembre y el 5 de diciembre de 2026.

Para probar el historial de Drive en un dispositivo y una cuenta de pruebas, importa `demo-01`, haz una copia y verifica que se completó. Repite con `demo-03`. En **Ver respaldos de Google Drive**, restaura la primera copia y comprueba que el saldo vuelve a $300. Los JSON se importan primero en la app, no se suben manualmente desde Drive.
