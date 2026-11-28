# Despliegue gratuito preparado

Destino propuesto: Render, Web Service con runtime Docker y plan Free.

- Dockerfile compila y prueba con Java 21, y ejecuta el JAR como usuario sin privilegios.
- render.yaml declara el servicio gratuito y solicita las variables MYSQL_ADDON_* como secretos.
- El puerto se obtiene de PORT y mantiene 8080 como alternativa local.
- Se interpretan los encabezados del proxy HTTPS del hosting.
- La comprobación de disponibilidad usa /login.
- La imagen solo incorpora el ejecutable: no contiene los archivos privados locales.
- El perfil clevercloud conserva ddl-auto=validate y no carga datos de demostración al arrancar.

Los valores de conexión se cargan en las variables privadas del servicio, nunca
en el repositorio ni en render.yaml. Se reutiliza la base de datos existente.

Render Free suspende servicios tras 15 minutos sin tráfico. La siguiente visita
puede tardar aproximadamente un minuto en arrancar. El plan tiene límites de
uso y no garantiza disponibilidad continua. Documentación:
https://render.com/docs/free

Para completar la publicación falta conectar la cuenta Render y proporcionar
el código mediante un repositorio o una imagen admitida por el proveedor.
No se ha creado todavía un servicio remoto ni una URL pública.

SendaCafe_Hosting.zip, en la carpeta outputs superior, contiene el código y la
configuración sin archivos locales privados ni directorios generados.
