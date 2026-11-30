# Barber

Panel de gestión para una barbería. Permite organizar barberos, clientes y turnos desde una interfaz adaptable a escritorio y móvil.

## Funcionalidades

- Gestión de barberos y sus especialidades.
- Registro y búsqueda de clientes.
- Agenda de turnos con selección de cliente, barbero, fecha y duración.
- Cancelación y eliminación de turnos.
- Modo demo navegable con datos ficticios.

## Modo demo

Iniciá la aplicación y abrí [http://localhost:3000/demo/barbers](http://localhost:3000/demo/barbers), o usá el botón **Ver demo**. Desde ahí se puede recorrer el equipo, los clientes y la agenda sin iniciar el backend.

Los cambios realizados en modo demo se guardan en `sessionStorage` y solo duran durante esa sesión del navegador. Los datos de muestra son ficticios.

### Actualizar la demo publicada en el portfolio

Desde esta carpeta, en PowerShell, compilá la versión estática y copiala al proyecto de portfolio:

```powershell
$env:PUBLIC_URL = "/portfolio/barberia"
$env:REACT_APP_HASH_ROUTER = "true"
$env:REACT_APP_DEMO_ONLY = "true"
$env:REACT_APP_PORTFOLIO_URL = "/portfolio/#projects"
npm run build
New-Item -ItemType Directory -Force "..\..\..\public\barberia"
Copy-Item -Path ".\build\*" -Destination "..\..\..\public\barberia" -Recurse -Force
```

La versión publicada usa rutas hash para funcionar en GitHub Pages y redirige todas sus pantallas al modo demo.

## Desarrollo

Requiere Node.js y npm. Desde la carpeta `barberia-frontend`:

```bash
npm install
npm start
```

La aplicación de gestión normal se conecta al backend configurado en `src/services/api.js` (por defecto, `http://localhost:8080`). El modo demo no requiere esa conexión.

## Producción

```bash
npm run build
```

El resultado optimizado se genera en la carpeta `build`. Para que las rutas directas como `/demo/barbers` funcionen en producción, el hosting debe redirigir las rutas de la aplicación a `index.html`.
