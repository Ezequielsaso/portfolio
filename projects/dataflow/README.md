# DataFlow — Plataforma de importación y validación de CSV

DataFlow ayuda a procesar archivos CSV de forma controlada: el usuario carga un archivo, el backend valida y procesa sus filas con Spring Batch, guarda los registros aceptados y registra los rechazados con el motivo correspondiente. Desde la aplicación se pueden consultar el historial y los resultados de cada importación, y descargar un reporte de errores.

## Capturas

![Dashboard de DataFlow](../../public/dataflow-dashboard.png)

![Detalle de importación de DataFlow](../../public/dataflow-import-detail.png)

## Funcionalidades

- Registro e inicio de sesión con JWT y roles de usuario.
- Carga de CSV con validación de tamaño, estructura y columnas obligatorias.
- Procesamiento por lotes, validación de registros y detección de duplicados.
- Persistencia de registros aceptados y motivos de rechazo.
- Historial, detalle y métricas de las importaciones.
- Descarga autenticada de reportes de errores en CSV.

## Tecnologías

- **Backend:** Java 17, Spring Boot 4, Spring Batch 6, Spring Security, Spring Data JPA, Hibernate, JWT, Maven y OpenAPI.
- **Frontend:** React, JavaScript, Axios, HTML y CSS.
- **Datos y ejecución:** MySQL, H2 para desarrollo y pruebas, Docker y Docker Compose.

## Ejecución local

### Requisitos

- Java 17 o superior y Maven.
- Node.js y npm.
- Docker Desktop solo si se quiere iniciar el entorno MySQL con Docker Compose.

Para desarrollo local no hace falta configurar MySQL: el perfil `development` utiliza H2.

### 1. Configurar JWT

El backend requiere `JWT_SECRET`, codificada en Base64 a partir de exactamente 48 bytes aleatorios para HS384. Generala en PowerShell antes de iniciar el backend; no guardes la clave en archivos versionados:

```powershell
$keyBytes = New-Object byte[] 48
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($keyBytes)
$env:JWT_SECRET = [Convert]::ToBase64String($keyBytes)
$rng.Dispose()
[Array]::Clear($keyBytes, 0, $keyBytes.Length)
Remove-Variable keyBytes
```

### 2. Iniciar el backend

Desde la raíz de DataFlow:

```powershell
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=development
```

El perfil `development` usa H2 persistente y habilita H2 Console solo en localhost. La consola no está habilitada en los perfiles `mysql` ni `production`.

### 3. Iniciar el frontend

En otra terminal, desde la raíz de DataFlow:

```powershell
cd frontend
npm install
npm run dev
```

La aplicación queda disponible en `http://localhost:5173`. Swagger/OpenAPI está en `http://localhost:8080/swagger-ui.html`.

### Pruebas y compilación

```powershell
cd backend
mvn clean test
cd ..\frontend
npm run build
```

## Docker Compose y MySQL local

Docker Desktop es necesario para iniciar los contenedores:

```powershell
docker compose up --build
```

Compose requiere un `.env` local en la raíz, excluido por `.gitignore`. Debe contener valores propios para:

| Variable | Uso |
|---|---|
| `MYSQL_DATABASE` | Base de datos inicial del contenedor MySQL; debe coincidir con la base de `DB_URL`. |
| `DB_URL` | URL JDBC base con host `mysql` y puerto `3306`, sin parámetros de conexión adicionales. |
| `DB_USERNAME` / `DB_PASSWORD` | Credenciales del usuario de aplicación, separadas de root. |
| `MYSQL_ROOT_PASSWORD` | Credencial root para inicializar el contenedor. |
| `JWT_SECRET` | Clave JWT Base64 de 48 bytes aleatorios, como se describe arriba. |

El perfil local `mysql` exige transporte cifrado (`sslMode=REQUIRED`), pero no verifica la identidad del servidor y no está pensado para producción. MySQL solo publica su puerto en `127.0.0.1`. Si ya existe el volumen `mysql_data`, cambiar las variables del `.env` no cambia las credenciales almacenadas; no borres un volumen que contenga datos que quieras conservar.

## Configuración de producción

Activa los perfiles `mysql,production` y entrega `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `JWT_SECRET` mediante el gestor de secretos de la plataforma. La URL debe ser base, sin parámetros de consulta; producción configura `sslMode=VERIFY_IDENTITY`.

También se requieren `DB_CA_TRUSTSTORE` (URL `file:` a un truststore PKCS12 provisionado externamente) y `DB_CA_TRUSTSTORE_PASSWORD`. El truststore debe contener la CA válida y el hostname de `DB_URL` debe coincidir con el certificado. El repositorio no incluye certificados y la aplicación no tiene fallback a una conexión sin TLS. No actives el perfil `development` en producción.

## Servicios locales

- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- H2 Console (solo desarrollo local): `http://localhost:8080/h2-console/`
