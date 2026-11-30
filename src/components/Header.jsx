import { useState } from "react";
import { FaGithub, FaLinkedin } from "react-icons/fa";
import { FiMenu, FiX } from "react-icons/fi";

export default function Header() {
  const [menuOpen, setMenuOpen] = useState(false);

  const closeMenu = () => setMenuOpen(false);

  return (
    <header className="site-header">
      <div className="header-container">
        <a
          href="#about"
          className="header-brand"
          aria-label="Cristian Ezequiel Heredia, inicio"
          onClick={closeMenu}
        >
          <span className="header-brand-mark" aria-hidden="true">CEH</span>
          <span className="header-brand-copy">
            <strong>Cristian Ezequiel Heredia</strong>
            <small>Desarrollador backend</small>
          </span>
        </a>

        <button
          type="button"
          className="nav-toggle"
          aria-label={menuOpen ? "Cerrar navegación" : "Abrir navegación"}
          aria-expanded={menuOpen}
          aria-controls="primary-navigation"
          onClick={() => setMenuOpen((isOpen) => !isOpen)}
        >
          {menuOpen ? <FiX aria-hidden="true" /> : <FiMenu aria-hidden="true" />}
        </button>

        <nav
          id="primary-navigation"
          className={`header-nav ${menuOpen ? "is-open" : ""}`}
          aria-label="Navegación principal"
        >
          <a className="nav-link" href="#about" onClick={closeMenu}>Inicio</a>
          <a className="nav-link" href="#projects" onClick={closeMenu}>Proyectos</a>
          <a className="nav-link" href="#contact" onClick={closeMenu}>Contacto</a>
        </nav>

        <div className="header-socials">
        <a
          href="https://www.linkedin.com/in/cristian-ezequiel-heredia-21b032230/"
          target="_blank"
          rel="noopener noreferrer"
          aria-label="LinkedIn de Cristian"
        >
          <FaLinkedin aria-hidden="true" />
        </a>
        <a
          href="https://github.com/Ezequielsaso"
          target="_blank"
          rel="noopener noreferrer"
          aria-label="GitHub de Cristian"
        >
          <FaGithub aria-hidden="true" />
        </a>
        </div>
      </div>
    </header>
  );
}

