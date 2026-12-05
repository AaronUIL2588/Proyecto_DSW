# Proyecto_DSW
# Plataforma de proyectos y freelancers

Proyecto en equipo de la materia **Diseño de Software**. Es una aplicación de escritorio donde los clientes publican proyectos, seleccionan freelancers y revisan entregas. Los freelancers pueden explorar proyectos, postularse y registrar el avance de sus hitos. Los usuarios también pueden realizar aportaciones a proyectos de otras personas.

| Integrantes del equipo | IDs |
| --- | --- |
| Roberto Omar Cornejo Solano | 00000252266 |
| Felix Isaac Sanchez Quintero | 00000244737 |
| Aaron Uriel Inzunza Lira | 00000252588 |

## Estructura del proyecto

| Módulo | Responsabilidad |
| --- | --- |
| `presentancion` | Pantallas de Java Swing para clientes y freelancers. |
| `negocio` | Reglas de registro, publicación, postulación, aportación y revisión de hitos. |
| `datos` | Entidades, repositorios de MongoDB y transacciones por caso de uso. |
| `infraestructura` | Integración con API Market para validar cédulas profesionales y con Mercado Pago para procesar pagos. |

## Preparar MongoDB en Windows

La configuración local usa la base `equipo_dsw` en `localhost:27017`. La aplicación requiere un *replica set* para guardar juntos cambios como aceptar a un freelancer y rechazar las postulaciones restantes. Estos pasos se realizan una vez por servidor.

1. Instala MongoDB Community Server como servicio de Windows y MongoDB Shell (`mongosh`). Si vas a usar una instalación con datos, haz un respaldo antes de modificarla.
2. Abre como administrador el archivo `mongod.cfg` del servicio (Comúnmente encontrado en `C:\Program Files\MongoDB\Server\[version de Mongo]\bin\mongod.cfg`). Conserva el puerto y la carpeta de datos. Habilita la replicación con estas líneas (en caso que no sea posible guardar el archivo, guardálo en otra carpeta disponible, y muevelo a la carpeta donde se encuentra `mongod.cfg`):

   ```yaml
   replication:
     replSetName: rsDSW
   ```

3. En PowerShell como administrador, reinicia el servicio y abre la consola de MongoDB:

   ```powershell
   Restart-Service MongoDB
   mongosh "mongodb://localhost:27017/?directConnection=true"
   ```

4. Dentro de `mongosh`, inicializa el *replica set*:

   ```javascript
   rs.initiate({ _id: "rsDSW", members: [{ _id: 0, host: "localhost:27017" }] })
   ```

   Después de unos segundos, ejecuta `db.hello().isWritablePrimary`. Cuando devuelva `true`, el servidor estará listo. En las siguientes ejecuciones basta con que el servicio MongoDB esté encendido.

Si el equipo usa una base compartida con soporte para transacciones, cada integrante puede conectarse a ella mediante `MONGODB_URI` y `MONGODB_DATABASE` y omitir la configuración local.

## Ejecutar en NetBeans

1. Selecciona **JDK 23** y abre la carpeta `proyecto_DSW` que contiene el `pom.xml` padre y los cuatro módulos.
2. Ejecuta **Limpiar y construir** sobre el proyecto padre. Desde una terminal con Maven también puedes usar `mvn clean install` en esa carpeta.
3. Ejecuta `presentancion.FrmInicioSesion` desde el módulo `presentancion`. Para probar el flujo básico, crea una cuenta de cliente y publica un proyecto desde **Mis Proyectos**.

## Servicios externos

| Variable de entorno | Cuándo se utiliza |
| --- | --- |
| `API_MARKET_TOKEN` | Al solicitar la verificación de una cédula profesional. |
| `MERCADO_PAGO_TOKEN` | Al generar y comprobar un pago para una aportación. |

Configura las credenciales en el entorno desde el que abres NetBeans. El registro de una cuenta de cliente se puede probar sin usar estas integraciones.
