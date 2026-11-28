# SendaCafé — Sprint 3 (Entrega académica)

Aplicación web para gestionar pedidos de cafetería. Está construida con **Java 21, Spring Boot 3.5.x, Spring Security, Spring Data JPA, Thymeleaf y MySQL (H2 solo para pruebas)**.

Esta entrega parte del Sprint 2 y completa el alcance acordado para el Sprint 3: cancelación controlada, auditoría de tiempos y CR-001 (10% por servicio a la mesa). También incorpora las mejoras de acceso, gestión de cuentas y APIs solicitadas por el equipo.

## 1. Requisitos

- JDK 21.
- Apache Maven 3.6.3 o superior.
- Eclipse / Spring Tool Suite / IntelliJ IDEA / NetBeans con soporte Maven.
- Conexión a Internet para descargar dependencias y usar QR Server API.

## 2. Importar y ejecutar en Eclipse

1. Descomprime el ZIP.
2. En Eclipse abre `File → Import → Maven → Existing Maven Projects`.
3. En `Root Directory` selecciona la carpeta que contiene directamente `pom.xml`.
4. Marca el proyecto encontrado y pulsa `Finish`.
5. Clic derecho sobre el proyecto → `Maven → Update Project`.
6. Ejecuta `SendaCafeApplication.java` con `Run As → Spring Boot App`.
7. Abre `http://localhost:8080`.

Por terminal, desde la carpeta que contiene `pom.xml`:

```bash
mvn spring-boot:run
```

Para ejecutar las pruebas:

```bash
mvn test
```

## 3. Base de datos

### MySQL Clever Cloud (predeterminada)

La aplicación utiliza la base MySQL existente de Clever Cloud. H2 se incluye únicamente en las pruebas con el perfil test y no se empaqueta en la aplicación. Consulta CONEXION-CLEVERCLOUD.md.

### Clever Cloud MySQL

1. Utiliza las credenciales de la base MySQL existente del equipo.
2. Para ejecutar localmente desde Eclipse, abre `Run → Run Configurations → Spring Boot App → Environment` y agrega:

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `clevercloud` |
| `MYSQL_ADDON_HOST` | Host del add-on |
| `MYSQL_ADDON_PORT` | Puerto del add-on (normalmente 3306) |
| `MYSQL_ADDON_DB` | Nombre de base de datos |
| `MYSQL_ADDON_USER` | Usuario |
| `MYSQL_ADDON_PASSWORD` | Contraseña |

3. Pulsa `Apply` y ejecuta la aplicación.

En Windows también puedes ejecutar `iniciar-clevercloud-local.bat`; el script solicita los valores y la contraseña sin guardarlos en el proyecto.

El perfil clevercloud usa ddl-auto=validate. No modifica tablas ni carga datos de demostración al arrancar.

No guardes contraseñas reales en el ZIP, repositorio Git ni capturas públicas.

## 4. Usuarios de demostración

Se conservan las credenciales de las cinco cuentas académicas (su acceso en Clever Cloud depende de las cuentas ya existentes):

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `SendaCafe2026!` |
| Cliente | `cliente` | `SendaCafe2026!` |
| Cajero | `cajero` | `SendaCafe2026!` |
| Barista | `barista` | `SendaCafe2026!` |
| Mesero | `mesero` | `SendaCafe2026!` |

La pantalla de login muestra una tarjeta con estos usuarios de demostración. En Clever Cloud el inicializador está desactivado para conservar las contraseñas y roles existentes. Las contraseñas se almacenan con BCrypt.

Estas cuentas son solo para desarrollo/sustentación, no para producción.

## 5. Funcionalidades por rol

### Visitante / Cliente
- Login con enlace para regresar a la landing pública.
- Registro en `/registro`; el registro público siempre crea el rol `CLIENTE`.
- Menú digital, elección de cantidades y mesa.
- Creación de pedidos con 10% de servicio calculado en servidor.
- Seguimiento del pedido y cancelación mientras esté en `RECIBIDO_SIN_PAGAR` o `PAGADO`.
- No puede cancelar pedidos ajenos ni cancelar desde `EN_PREPARACION` en adelante.

### Administrador
- Gestiona catálogo y áreas de preparación.
- Consulta usuarios y activa/desactiva cuentas.
- Crea cuentas de `CAJERO`, `BARISTA` y `MESERO`; el formulario no permite crear administradores.
- Supervisa pedidos, roles y trabajadores asignados.
- Consulta auditoría de marcas de tiempo, duración de preparación, cancelaciones y recargo por servicio.
- Genera códigos QR de acceso al menú por mesa.

### Cajero
- Consulta pedidos sin pagar.
- Confirma el pago manualmente con efectivo, tarjeta o transferencia.
- El pedido pagado pasa a la cola del Barista.

### Barista
- Consulta pedidos pagados.
- Inicia preparación y marca el pedido como listo.
- Gestiona artículos asignados a Barra o Cocina; Cocina es un área, no un sexto rol.

### Mesero
- Consulta pedidos listos.
- Confirma la entrega en la mesa.

## 6. Reglas de negocio Sprint 3

### RN-02 — Cancelaciones
Un Cliente puede cancelar únicamente sus propios pedidos antes de iniciar la preparación: `RECIBIDO_SIN_PAGAR` o `PAGADO`. El servidor aplica bloqueo transaccional y vuelve a verificar la propiedad y el estado. La cancelación queda como `CANCELADO` y registra fecha y motivo.

Si se cancela un pedido ya pagado, la aplicación registra la cancelación pero **no ejecuta un reembolso bancario automático**. El ajuste del dinero se gestiona manualmente fuera de esta versión.

### RN-03 — Auditoría
Se utilizan las marcas `paidAt`, `preparationStartedAt`, `readyAt` y `deliveredAt`. El tiempo de preparación se calcula como `readyAt - preparationStartedAt`. El reporte administrativo muestra duraciones por pedido y promedio solo cuando existen ambas marcas.

### CR-001 — Servicio a la mesa
Para pedidos nuevos:

```text
subtotal = suma de líneas
servicio = subtotal × 0.10
total = subtotal + servicio
```

Se redondea a dos decimales (HALF_UP). El backend calcula estos valores; no acepta el total enviado por el navegador.

## 7. APIs

### API externa QR Server (goQR.me)

La opción `Panel → Códigos QR por mesa` consume `https://api.qrserver.com/v1/create-qr-code/` para generar una imagen PNG del QR. No necesita API key. El QR abre `/cliente/menu?mesa=...` y preselecciona la mesa.

Para escanear el QR desde un celular, usa un dominio público o una dirección IP local accesible desde el celular. `localhost` solo apunta al mismo dispositivo que escanea.

### API REST propia

Endpoint:

```http
GET /api/v1/pedidos/{id}/estado
```

Requiere iniciar sesión. Un Cliente solo puede consultar pedidos propios; los roles internos autenticados pueden consultar el estado operativo. Responde JSON con estado, mesa, subtotal, servicio, total y marcas de tiempo principales.

## 8. Documentación incluida

- `docs/spec_sprint3.md`: especificación SDD v3.0 propuesta.
- `docs/pruebas_sprint3.md`: escenarios de aceptación del Sprint 3.
- `docs/api-qr-server.md`: integración de la API QR Server y límites de uso.
- `docs/modelo_datos.md`: modelo y ampliaciones de datos.
- `docs/base_datos_clever_cloud.md`: configuración de la base remota.
- Documentos de Sprint 1 y Sprint 2 conservados en `docs/`.

La especificación v3.0 queda pendiente de aprobación formal del Product Owner/docente, igual que los criterios que cambian alcance.
