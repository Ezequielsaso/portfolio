
# Portfolio personal

Sitio de portfolio creado con React y Vite. La sección **Proyectos** incluye una demo interactiva del sistema de gestión para barberías y un enlace al código fuente.

## Desarrollo

```bash
npm install
npm run dev
```

## Demo de barbería

El botón **Probar demo** abre una versión incluida dentro del sitio en `/portfolio/barberia/index.html#/demo/barbers`. Permite recorrer barberos, clientes y turnos con datos ficticios; no requiere backend. Las modificaciones de prueba se guardan en la sesión actual del navegador.

El código fuente del proyecto (frontend React y backend Spring Boot) está en [`projects/barberia`](./projects/barberia). La demo se genera desde su frontend y se copia como paquete estático a `public/barberia`; los pasos están en el README del frontend.

## DataFlow

**DataFlow — Plataforma de importación y validación de CSV** procesa archivos CSV, valida filas con Spring Batch, persiste registros aceptados y permite descargar reportes de errores. Utiliza Java, Spring Boot, Spring Security, JWT, MySQL, React y Docker.

El código fuente completo está en [`projects/dataflow`](./projects/dataflow). Las capturas muestran el dashboard y el detalle de una importación de demostración con datos ficticios.

![Dashboard de DataFlow](./public/dataflow-dashboard.png)

![Detalle de importación de DataFlow](./public/dataflow-import-detail.png)

## Publicar en GitHub Pages

```bash
npm run deploy
```

El sitio usa `/portfolio/` como base. El hosting debe servir el contenido generado en `dist`.
