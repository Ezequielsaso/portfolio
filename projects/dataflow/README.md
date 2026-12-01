# DataFlow

Plataforma full stack para importar, validar y procesar archivos CSV con Spring Batch.

## Capturas

![Dashboard](../../public/dataflow-dashboard.png)

![Detalle de importación](../../public/dataflow-import-detail.png)

## Funcionalidades

- Registro e inicio de sesión con JWT y roles de usuario.
- Carga de CSV con validación de estructura, tamaño y columnas requeridas.
- Procesamiento por lotes, validación de filas y detección de duplicados.
- Persistencia de registros aceptados y motivos de rechazo.
- Historial, detalle y métricas de importación.
- Descarga autenticada del reporte de errores en CSV.

## Tecnologías

- **Backend:** Java 17, Spring Boot 4, Spring Batch 6, Spring Security, Spring Data JPA, Hibernate, JWT, Maven y OpenAPI.
- **Frontend:** React, JavaScript, Axios, HTML y CSS.
- **Datos y ejecución:** MySQL para despliegues, H2 para desarrollo local y pruebas, Docker Compose.

## Ejecución local

El backend requiere `JWT_SECRET`: debe ser Base64 de exactamente 48 bytes aleatorios (HS384). No guardes el secreto en archivos versionados.

En PowerShell, genera una clave para la sesión actual antes de iniciar el backend o Docker Compose:
```powershell
$keyBytes = New-Object byte[] 48
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($keyBytes)
$env:JWT_SECRET = [Convert]::ToBase64String($keyBytes)
$rng.Dispose()
[Array]::Clear($keyBytes, 0, $keyBytes.Length)
Remove-Variable keyBytes
```

### Backend
```powershell
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=development
```

El perfil `development` usa H2 persistente y habilita H2 Console solo en localhost: `http://localhost:8080/h2-console/`. `web-allow-others` permanece desactivado. Swagger: `http://localhost:8080/swagger-ui.html`.

### Frontend
```powershell
cd frontend
npm install
npm run dev
```

Aplicación: `http://localhost:5173`.

### Pruebas y compilación

```powershell
cd backend
mvn clean test
cd ..\frontend
npm run build
```

### Migrar metadatos de Spring Batch 5 a 6

Las bases H2 persistentes o MySQL usadas con Batch 5 deben migrarse antes de lanzar Jobs con Batch 6. Batch 6 renombró `BATCH_JOB_SEQ` a `BATCH_JOB_INSTANCE_SEQ`; `spring.batch.jdbc.initialize-schema=always` crea objetos que faltan, pero no sincroniza esa secuencia con los IDs ya guardados. Si se omite la migración, el Job puede fallar al crear `BATCH_JOB_INSTANCE`, antes de procesar el CSV.

Para H2, con la aplicación detenida:

1. Consultá `BASE_VALUE` de `BATCH_JOB_SEQ` y `MAX(JOB_INSTANCE_ID)` de `BATCH_JOB_INSTANCE`.
2. Elegí como siguiente ID seguro el mayor entre el valor de la secuencia vieja y `MAX(JOB_INSTANCE_ID) + 1`.
3. Ejecutá, reemplazando `N` por ese valor:

```sql
CREATE SEQUENCE IF NOT EXISTS BATCH_JOB_INSTANCE_SEQ;
ALTER SEQUENCE BATCH_JOB_INSTANCE_SEQ RESTART WITH N;
DROP SEQUENCE IF EXISTS BATCH_JOB_SEQ;
```

Para MySQL, ejecutá la migración antes del primer arranque con Batch 6, cuando la tabla nueva aún no exista:

```sql
RENAME TABLE BATCH_JOB_SEQ TO BATCH_JOB_INSTANCE_SEQ;
```

## Docker
Docker Compose requiere Docker Desktop:
```powershell
docker compose up --build
```
Antes, crea un `.env` local en la raíz (está excluido por `.gitignore`) con valores propios para estas variables:

- `MYSQL_DATABASE`: base creada por el contenedor; debe coincidir con la base incluida en `DB_URL`.
- `DB_URL`: URL JDBC base, por ejemplo con host `mysql` y puerto `3306`; no incluyas parámetros de TLS en la URL.
- `DB_USERNAME` y `DB_PASSWORD`: credenciales del usuario de aplicación.
- `MYSQL_ROOT_PASSWORD`: credencial root distinta, usada solo para inicializar MySQL.
- `JWT_SECRET`: Base64 de exactamente 48 bytes aleatorios, como se indicó arriba.

Compose falla si falta cualquiera de las variables obligatorias. El perfil local `mysql` exige conexión cifrada (`sslMode=REQUIRED`) y el servidor requiere transporte seguro. Como no hay CA/certificados proporcionados en el proyecto, este perfil **no verifica la identidad del servidor** y no debe usarse como configuración de producción.

Si ya existe el volumen `mysql_data`, las variables de inicialización no cambian las credenciales guardadas en ese volumen. Usa en `.env` los valores que ya corresponden a esa base, o rota las credenciales de MySQL de forma explícita antes de cambiarlas; no elimines el volumen para resolver un error de autenticación si contiene datos que debas conservar.

### Producción

Activa ambos perfiles `mysql,production` y proporciona `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` mediante el gestor de secretos de la plataforma. `DB_URL` debe ser una URL JDBC base, sin parámetros de consulta; el perfil agrega `sslMode=VERIFY_IDENTITY`. El hostname de la URL debe coincidir con el certificado del servidor.

También son obligatorias `DB_CA_TRUSTSTORE` (URL `file:` a un truststore PKCS12 provisionado externamente) y `DB_CA_TRUSTSTORE_PASSWORD`. El truststore debe contener la CA válida que emitió el certificado del servidor. No se incluyen ni generan certificados en el repositorio. La configuración de producción rechazará la conexión si falta el truststore o si no se puede validar la cadena/identidad; no tiene fallback a una conexión sin TLS.

El Docker Compose de este repositorio es para desarrollo local: restringe el puerto MySQL a loopback. Para producción, usa la configuración de perfiles/secretos de la plataforma y no expongas el puerto de MySQL públicamente.

La consola H2 no forma parte del perfil `mysql` ni de `production`. El perfil de desarrollo activa una cadena de seguridad aislada solo para `/h2-console`; el resto de rutas mantiene autenticación JWT. En `mysql` y `production`, la cadena general deniega `/h2-console` y el inicio falla si `spring.h2.console.enabled` se fuerza externamente a `true`. En producción activa `mysql,production`; no actives `development`.

Servicios:
- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- MySQL: `localhost:3306`
