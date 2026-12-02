
import "../Projects.css";
import { useEffect, useState } from "react";

const projects = [
  {
    title: "DataFlow — Plataforma de importación y validación de CSV",
    description:
      "Aplicación full stack para importar archivos CSV, validar registros con Spring Batch, guardar datos aceptados y consultar reportes de errores.",
    technologies: [
      "Java",
      "Spring Boot",
      "Spring Batch",
      "Spring Security",
      "JWT",
      "MySQL",
      "React",
      "Docker",
    ],
    github: "https://github.com/Ezequielsaso/portfolio/tree/main/projects/dataflow",
    images: [
      "/portfolio/dataflow-dashboard.png",
      "/portfolio/dataflow-import-detail.png",
    ],
    status: "Completado",
  },
  {
    title: "Watch Later — Extensión para guardar videos",
    description:
      "Extensión de Chrome para guardar videos y páginas para ver más tarde, organizarlos en una biblioteca personal y encontrarlos con una búsqueda rápida.",
    technologies: ["JavaScript", "HTML", "CSS", "Chrome Extensions", "Manifest V3"],
    github: "https://github.com/Ezequielsaso/watch-later",
    images: ["/portfolio/watch-later-preview.png"],
    status: "Completado",
  },
  {
    title: "Barbería — Gestión de turnos",
    description:
      "Panel para administrar barberos, clientes y turnos, con una demo interactiva que no necesita backend.",
    technologies: ["React", "Java", "Spring Boot", "CSS"],
    github: "https://github.com/Ezequielsaso/portfolio/tree/main/projects/barberia",
    demo: `${import.meta.env.BASE_URL}barberia/index.html#/demo/barbers`,
    images: ["/portfolio/barberia-preview.svg"],
    status: "Completado",
  },
  {
    title: "API de Gestión de Usuarios",
    description:
      "API REST para administrar usuarios mediante operaciones CRUD, con validaciones y manejo de errores.",
    technologies: ["Java", "Spring Boot", "MVC", "REST API"],
    github: "https://github.com/Ezequielsaso/api-usuarios-spring",
    images: [
      "/portfolio/postman.png",
      "/portfolio/postmanError.png",
    ],
    status: "Completado",
  },
  {
    title: "E-commerce — Tienda online",
    description:
      "Aplicación web de comercio electrónico que permite explorar productos y simular una experiencia de compra.",
    technologies: ["React", "Javascript", "CSS", "HTML"],
    github: "https://github.com/Ezequielsaso/Integrador",
    images: ["/portfolio/Ecommerce.png",
      "/portfolio/EcommerceShop.png"

    ],
    status: "Completado",
  },
  {
    title: "Buscador de Pizzas por ID",
    description:
      "Aplicación web que permite buscar pizzas por su ID y visualizar sus datos, incluyendo nombre, precio, ingredientes e imagen. Utiliza localStorage para guardar y recuperar la última pizza consultada.",
    technologies: ["Javascript", "CSS", "HTML"],
    github: "https://github.com/Ezequielsaso/Integrador",
    images: ["/portfolio/pizzaPrueba.png",
      "/portfolio/pizzaError.png"

    ],
    status: "Completado",
  },
  {
    title: "Sistema de Turnos Médicos",
    description:
      "Aplicación para gestionar turnos médicos según especialidades y horarios.",
    technologies: ["Java", "Spring", "MVC"],
    github: null,
    status: "En desarrollo",
  },
];

export default function Projects() {
  const [imagenAbierta, setImagenAbierta] = useState(null);
  const [indices, setIndices] = useState({});

  const cambiarImagen = (titulo, total, direccion) => {
    setIndices((prev) => ({
      ...prev,
      [titulo]: ((prev[titulo] || 0) + direccion + total) % total,
    }));
  };

  useEffect(() => {
    const cerrarConEscape = (e) => {
      if (e.key === "Escape") {
        setImagenAbierta(null);
      }

      if (imagenAbierta && e.key === "ArrowRight") {
        e.preventDefault();
        cambiarImagen(imagenAbierta.titulo, imagenAbierta.images.length, 1);
      }

      if (imagenAbierta && e.key === "ArrowLeft") {
        e.preventDefault();
        cambiarImagen(imagenAbierta.titulo, imagenAbierta.images.length, -1);
      }
    };

    window.addEventListener("keydown", cerrarConEscape);
    return () => window.removeEventListener("keydown", cerrarConEscape);
  }, [imagenAbierta]);

  return (
    <section id="projects" className="proyectos">
      <div className="section-heading projects-heading">
        <p className="section-eyebrow">03 / PROYECTOS</p>
        <h2 className="section-title">Trabajo seleccionado</h2>
        <p className="section-description">
          Proyectos personales donde transformo ideas en soluciones funcionales.
        </p>
      </div>

      <div className="proyectos-grid">
        {projects.map((project) => {
          const imagenes = project.images || (project.image ? [project.image] : []);
          const indice = indices[project.title] || 0;
          const imagenActual = imagenes[indice];

          return (
            <article
              className={`card ${project.demo ? "card-featured" : ""}`}
              key={project.title}
            >
              {imagenActual && (
                <div className="project-preview">
                  <div className="preview-bar">
                    <span></span>
                    <span></span>
                    <span></span>
                  </div>

                  <img
                    src={imagenActual}
                    alt={`Vista previa de ${project.title}`}
                    className="project-image"
                    onClick={() =>
                      setImagenAbierta({
                        titulo: project.title,
                        images: imagenes,
                        indice,
                      })
                    }
                  />

                  {imagenes.length > 1 && (
                    <>
                      <button
                        className="preview-flecha preview-anterior"
                        aria-label="Imagen anterior"
                        onClick={(e) => {
                          e.stopPropagation();
                          cambiarImagen(project.title, imagenes.length, -1);
                        }}
                      >
                        &#10094;
                      </button>

                      <button
                        className="preview-flecha preview-siguiente"
                        aria-label="Imagen siguiente"
                        onClick={(e) => {
                          e.stopPropagation();
                          cambiarImagen(project.title, imagenes.length, 1);
                        }}
                      >
                        &#10095;
                      </button>

                      <span className="preview-contador">
                        {indice + 1}/{imagenes.length}
                      </span>
                    </>
                  )}
                </div>
              )}

              <div className="proyecto-contenido">
                <span
                  className={
                    project.status === "Completado"
                      ? "proyecto-estado completado"
                      : "proyecto-estado desarrollo"
                  }
                >
                  {project.status}
                </span>

                <h3>{project.title}</h3>
                <p>{project.description}</p>

                <div className="tecnologias">
                  {project.technologies.map((technology) => (
                    <span className="tecnologia" key={technology}>
                      {technology}
                    </span>
                  ))}
                </div>
              </div>

              <div className="proyecto-enlaces">
                {project.github && (
                  <a
                    href={project.github}
                    target="_blank"
                    rel="noopener noreferrer"
                  >
                    Ver código en GitHub ↗
                  </a>
                )}
                {project.demo && (
                  <a className="proyecto-demo-enlace" href={project.demo}>
                    Probar demo ↗
                  </a>
                )}
                {!project.github && !project.demo && (
                  <span className="proyecto-sin-enlace">
                    Repositorio próximamente
                  </span>
                )}
              </div>
            </article>
          );
        })}
      </div>

      {imagenAbierta && (
        <div
          className="lightbox"
          onClick={() => setImagenAbierta(null)}
        >
          <button
            className="lightbox-cerrar"
            onClick={() => setImagenAbierta(null)}
            aria-label="Cerrar imagen"
          >
            &times;
          </button>

          {imagenAbierta.images.length > 1 && (
            <button
              className="lightbox-flecha lightbox-anterior"
              aria-label="Imagen anterior"
              onClick={(e) => {
                e.stopPropagation();
                cambiarImagen(imagenAbierta.titulo, imagenAbierta.images.length, -1);
                setImagenAbierta((prev) => ({
                  ...prev,
                  indice: (prev.indice - 1 + prev.images.length) % prev.images.length,
                }));
              }}
            >
              &#10094;
            </button>
          )}

          <img
            key={imagenAbierta.images[indices[imagenAbierta.titulo] || imagenAbierta.indice]}
            src={imagenAbierta.images[indices[imagenAbierta.titulo] ?? imagenAbierta.indice]}
            alt={`Vista ampliada de ${imagenAbierta.titulo}`}
            className="lightbox-imagen"
            onClick={(e) => e.stopPropagation()}
          />

          {imagenAbierta.images.length > 1 && (
            <button
              className="lightbox-flecha lightbox-siguiente"
              aria-label="Imagen siguiente"
              onClick={(e) => {
                e.stopPropagation();
                cambiarImagen(imagenAbierta.titulo, imagenAbierta.images.length, 1);
                setImagenAbierta((prev) => ({
                  ...prev,
                  indice: (prev.indice + 1) % prev.images.length,
                }));
              }}
            >
              &#10095;
            </button>
          )}
        </div>
      )}
    </section>
  );
}
