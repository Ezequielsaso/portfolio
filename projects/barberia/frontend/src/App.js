import React from 'react';
import { BrowserRouter, HashRouter, Routes, Route, Link, Navigate, useLocation } from 'react-router-dom';
import Barber from './pages/barber';
import Client from './pages/Client';
import Appointments from './pages/Appointments';
import './App.css';

const Router = process.env.REACT_APP_HASH_ROUTER === 'true' ? HashRouter : BrowserRouter;
const demoOnly = process.env.REACT_APP_DEMO_ONLY === 'true';

function AppContent() {
  const { pathname } = useLocation();
  const isDemoMode = pathname.startsWith('/demo/');

  return (
    <div className="App">
      <header className="app-header">
        <div className="header-content">
          <h1>✂ Barber</h1>
          {!isDemoMode && !demoOnly && (
            <Link className="demo-link" to="/demo/barbers">
              <span aria-hidden="true">▶</span> Ver demo
            </Link>
          )}
        </div>
      </header>

      {isDemoMode && (
        <aside className="demo-banner" role="note">
          <p><strong>Modo demo</strong><span>Datos ficticios. Los cambios solo se guardan durante esta sesión.</span></p>
          {demoOnly
            ? <a href={process.env.REACT_APP_PORTFOLIO_URL || '/portfolio/#projects'}>Volver al portfolio</a>
            : <Link to="/">Salir de demo</Link>}
        </aside>
      )}

      <main>
        <Routes>
          {demoOnly ? (
            <>
              <Route path="/" element={<Navigate to="/demo/barbers" replace />} />
              <Route path="/demo/barbers" element={<Barber />} />
              <Route path="/demo/clients" element={<Client />} />
              <Route path="/demo/appointments" element={<Appointments />} />
              <Route path="*" element={<Navigate to="/demo/barbers" replace />} />
            </>
          ) : (
            <>
              <Route path="/" element={<Barber />} />
              <Route path="/clients" element={<Client />} />
              <Route path="/appointments" element={<Appointments />} />
              <Route path="/demo/barbers" element={<Barber />} />
              <Route path="/demo/clients" element={<Client />} />
              <Route path="/demo/appointments" element={<Appointments />} />
            </>
          )}
        </Routes>
      </main>
    </div>
  );
}

function App() {
  return (
    <Router>
      <AppContent />
    </Router>
  );
}

export default App;