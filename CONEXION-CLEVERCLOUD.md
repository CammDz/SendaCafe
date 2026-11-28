# Conexión a Clever Cloud

Usa Java 21 y Maven. El perfil `clevercloud` recibe MYSQL_ADDON_HOST,
MYSQL_ADDON_PORT, MYSQL_ADDON_DB, MYSQL_ADDON_USER y MYSQL_ADDON_PASSWORD.
Actívalo con SPRING_PROFILES_ACTIVE=clevercloud en Run Configurations >
Environment de Spring Tools, o en la terminal donde ejecutarás Maven.

En este computador puedes cargar las variables desde PowerShell:

```powershell
. .\conectar-clevercloud.local.ps1
mvn spring-boot:run
```

La clave local está cifrada con DPAPI: solo puede descifrarla la misma cuenta
de Windows en este computador. Los archivos `*.local.ps1` y `*.local.txt`
están excluidos de Git. Para otro computador usa `iniciar-clevercloud-local.ps1`,
que solicita las credenciales en cada ejecución. La plantilla
`.env.clevercloud.example` es informativa: Spring Boot no carga archivos .env
automáticamente.

Hibernate valida las tablas existentes (`ddl-auto=validate`); la inicialización
SQL y las migraciones están desactivadas en este perfil. El inicializador de
demostración se conserva para los demás perfiles, pero no se ejecuta en
Clever Cloud: así no restablece claves ni roles al arrancar.

Se conservan las cuentas y claves de demostración documentadas en el README.
En Clever Cloud su validez depende de los datos que ya existan. El registro
de clientes y la creación de personal por el administrador siguen disponibles
y guardan cuentas en la base compartida cuando el usuario utiliza esos formularios.

Para ejecutar pruebas aisladas: `mvn test`. Las pruebas existentes usan el perfil
`test` con H2 en memoria. No ejecutes pruebas de escritura con el perfil clevercloud.

La configuración TLS exige cifrado (`sslMode=REQUIRED`), pero no comprueba la
identidad del certificado. Si dispones de la CA del proveedor, configura
`VERIFY_IDENTITY` y su truststore.
