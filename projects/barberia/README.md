# Barbería — Gestión de turnos

Aplicación para organizar barberos, clientes y turnos. Este directorio contiene el código fuente del frontend y del backend.

## Estructura

- `frontend/`: aplicación React con gestión de barberos, clientes y agenda de turnos.
- `backend/`: API REST con Java 17 y Spring Boot. La configuración local usa una base H2 en memoria.

El modo demo del frontend usa datos ficticios en `sessionStorage` y funciona sin iniciar el backend.

## Requisitos

- Node.js y npm
- JDK 17

## Ejecutar el backend

Desde la raíz del repositorio:

```powershell
cd projects/barberia/backend
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

## Ejecutar el frontend

En otra terminal, desde la raíz del repositorio:

```powershell
cd projects/barberia/frontend
npm install
npm start
```

La aplicación se abre en `http://localhost:3000`. Para probar el modo demo, visitá `http://localhost:3000/demo/barbers`.

## Demo del portfolio

La versión estática publicada está en `public/barberia` y se puede probar en [GitHub Pages](https://ezequielsaso.github.io/portfolio/barberia/index.html#/demo/barbers). No necesita backend.
