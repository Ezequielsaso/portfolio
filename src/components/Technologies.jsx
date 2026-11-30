
import "../Technologies.css";

import {
  FaJava,
  FaLeaf,
  FaDatabase,
  FaLayerGroup,
  FaCode,
  FaSyncAlt,
  FaExchangeAlt,
  FaCheckCircle,
  FaExclamationTriangle,
  FaGitAlt,
  FaTools,
} from "react-icons/fa";
import { SiPostman } from "react-icons/si";

const technologies = [
  {
    name: "Java",
    description: "Desarrollo de aplicaciones backend.",
    icon: FaJava,
  },
  {
    name: "Spring Boot",
    description: "Desarrollo de aplicaciones y APIs con Java.",
    icon: FaLeaf,
  },
  {
    name: "JPA",
    description: "Persistencia y mapeo de datos.",
    icon: FaDatabase,
  },
  {
    name: "MVC",
    description: "Organización del código por responsabilidades.",
    icon: FaLayerGroup,
  },
  {
    name: "REST",
    description: "Creación de endpoints para comunicar aplicaciones.",
    icon: FaCode,
  },
  {
    name: "CRUD",
    description: "Crear, consultar, actualizar y eliminar datos.",
    icon: FaSyncAlt,
  },
  {
    name: "DTOs",
    description: "Transferencia de datos entre capas.",
    icon: FaExchangeAlt,
  },
  {
    name: "Validaciones",
    description: "Control de los datos recibidos.",
    icon: FaCheckCircle,
  },
  {
    name: "Manejo de errores",
    description: "Gestión de excepciones y respuestas.",
    icon: FaExclamationTriangle,
  },
  {
    name: "Git y GitHub",
    description: "Control de versiones y repositorios.",
    icon: FaGitAlt,
  },
  {
    name: "Maven",
    description: "Gestión de dependencias de Java.",
    icon: FaTools,
  },
  {
    name: "Postman",
    description: "Prueba de endpoints y respuestas de APIs.",
    icon: SiPostman,
  },
];

export default function Technologies() {
  return (
    <section id="technologies" className="technologies-section">
      <div className="technologies-container">
        <p className="technologies-eyebrow">02 / TECNOLOGÍAS</p>

        <h2 className="technologies-title">
          Herramientas para construir <span>soluciones útiles.</span>
        </h2>

        <p className="technologies-description">
          Tecnologías y conceptos que aplico en mis proyectos personales de desarrollo.
        </p>
      </div>

      <div className="technology-grid">
        {technologies.map((technology) => {
          const Icon = technology.icon;

          return (
            <article className="technology-item" key={technology.name}>
              <div className="technology-icon" aria-hidden="true">
                <Icon />
              </div>

              <div className="technology-content">
                <h3>{technology.name}</h3>
                <p>{technology.description}</p>
              </div>
            </article>
          );
        })}
      </div>
    </section>
  );
}
