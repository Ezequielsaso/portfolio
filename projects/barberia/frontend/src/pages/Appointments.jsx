import React from 'react';
import './Appointments.css';
import { useState, useEffect } from 'react';
import appointmentService from '../services/Appointments';
import barberService from '../services/barber';
import clientService from '../services/client';
import { FaPhone, FaCalendarAlt, FaClock, FaSearch, FaTrash, FaTimes, FaUserTie } from 'react-icons/fa';
import useAppNavigation from '../useAppNavigation';

function AppointmentManager() {
  const navigate = useAppNavigation();
  const [appointments, setAppointments] = useState([]);
  const [barbers, setBarbers] = useState([]);
  const [clients, setClients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [notification, setNotification] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [formData, setFormData] = useState({
    clientId: '',
    phone: '',
    name: '',
    lastName: '',
    barberId: '',
    date: '',
    time: '',
    durationMinutes: ''
  });
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [deleteConfirmation, setDeleteConfirmation] = useState(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        const [appointmentsRes, barbersRes, clientsRes] = await Promise.all([
          appointmentService.getAll(),
          barberService.getAll(),
          clientService.getAll()
        ]);
        setAppointments(appointmentsRes.data);
        setBarbers(Array.isArray(barbersRes.data) ? barbersRes.data : []);
        setClients(Array.isArray(clientsRes.data) ? clientsRes.data : []);
        setError(null);
      } catch (error) {
        setError('No pudimos cargar los datos. Verificá que el servidor esté activo.');
        console.error('Error fetching data:', error);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;

    if (name === 'clientId') {
      const selectedClient = clients.find(c => c.id === parseInt(value));
      if (selectedClient) {
        setFormData(prev => ({
          ...prev,
          clientId: value,
          phone: selectedClient.phone,
          name: selectedClient.name,
          lastName: selectedClient.lastName
        }));
      } else {
        setFormData(prev => ({ ...prev, clientId: '', phone: '', name: '', lastName: '' }));
      }
    } else {
      setFormData(prev => ({ ...prev, [name]: value }));
    }
  };

  const handleAddAppointment = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);

    const selectedDate = new Date(`${formData.date}T${formData.time}`);
    const now = new Date();
    if (selectedDate < now) {
      setError('No se pueden agendar turnos en el pasado.');
      setIsSubmitting(false);
      return;
    }

    if (!formData.phone || !formData.name || !formData.lastName || !formData.barberId || !formData.durationMinutes) {
      setError('Completá todos los campos para agendar el turno.');
      setIsSubmitting(false);
      return;
    }

    try {
      const dateTimeString = `${formData.date}T${formData.time}:00`;

      const appointmentData = {
        phone: formData.phone,
        name: formData.name,
        lastName: formData.lastName,
        barberId: parseInt(formData.barberId),
        dateTime: dateTimeString,
        durationMinutes: parseInt(formData.durationMinutes)
      };

      await appointmentService.create(appointmentData);
      setNotification('¡Listo! El turno quedó agendado.');
      const response = await appointmentService.getAll();
      setAppointments(response.data);
      setFormData({ clientId: '', phone: '', name: '', lastName: '', barberId: '', date: '', time: '', durationMinutes: '' });
      setError(null);
    } catch (error) {
      let errorMessage = 'Ocurrió un error inesperado.';

      if (error?.response?.status === 500) {
        errorMessage = 'Error del servidor. Revisá los datos del turno.';
      } else if (error?.response?.status === 400) {
        errorMessage = 'Los datos no son válidos. ' + (error?.response?.data?.message || 'Revisalos e intentá de nuevo.');
      } else if (error?.response?.data?.message) {
        errorMessage = error.response.data.message;
      } else if (error?.message) {
        errorMessage = error.message;
      }

      setError(`No se pudo crear el turno: ${errorMessage}`);
      console.error('Error creating appointment:', error);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleCancelAppointment = async (id) => {
    try {
      await appointmentService.cancel(id);
      setNotification('El turno se canceló correctamente.');
      const response = await appointmentService.getAll();
      setAppointments(response.data);
    } catch (error) {
      let errorMessage = 'Ocurrió un error inesperado.';

      if (error?.response?.status === 404) {
        errorMessage = 'No encontramos ese turno.';
      } else if (error?.response?.data?.message) {
        errorMessage = error.response.data.message;
      } else if (error?.message) {
        errorMessage = error.message;
      }

      setError(`No se pudo cancelar el turno: ${errorMessage}`);
      console.error('Cancel error:', error);
    }
  };

  const handleDeleteAppointment = async (id) => {
    try {
      await appointmentService.delete(id);
      setNotification('El turno se eliminó correctamente.');
      const response = await appointmentService.getAll();
      setAppointments(response.data);
      setDeleteConfirmation(null);
    } catch (error) {
      let errorMessage = 'Ocurrió un error inesperado.';

      if (error?.response?.status === 500) {
        errorMessage = 'Error del servidor.';
      } else if (error?.response?.status === 404) {
        errorMessage = 'No encontramos ese turno.';
      } else if (error?.response?.data?.message) {
        errorMessage = error.response.data.message;
      } else if (error?.message) {
        errorMessage = error.message;
      }

      setError(`No se pudo eliminar el turno: ${errorMessage}`);
      console.error('Error deleting appointment:', error);
    }
  };

  const resetForm = () => setFormData({
    clientId: '',
    phone: '',
    name: '',
    lastName: '',
    barberId: '',
    date: '',
    time: '',
    durationMinutes: ''
  });

  const today = new Date();
  const activeAppointments = appointments.filter(appointment => appointment.status !== 'CANCELLED');
  const todayAppointments = activeAppointments.filter(
    appointment => new Date(appointment.dateTime).toDateString() === today.toDateString()
  );
  const cancelledAppointments = appointments.filter(appointment => appointment.status === 'CANCELLED');
  const visibleAppointments = appointments.filter(appointment => {
    const search = searchTerm.trim().toLocaleLowerCase();
    return !search || [
      appointment.clientFullName,
      appointment.clientPhone,
      appointment.barberName,
      appointment.status
    ].some(value => String(value || '').toLocaleLowerCase().includes(search));
  });

  return (
    <div className="appointments-page">
      <div className="appointments-container">
        <header className="appointments-header">
          <div className="brand-mark" aria-hidden="true">B.</div>
          <div className="header-copy">
            <p className="eyebrow">BARBERÍA · GESTIÓN</p>
            <h1>Tu agenda, bajo control.</h1>
            <p className="header-subtitle">Organizá cada corte. Atendé cada detalle.</p>
          </div>
          <nav className="nav-buttons" aria-label="Navegación principal">
            <button className="btn-nav" onClick={() => navigate('/')}>Barberos</button>
            <button className="btn-nav" onClick={() => navigate('/clients')}>Clientes</button>
            <button className="btn-nav active" aria-current="page">Turnos</button>
          </nav>
          <div className="header-date">
            <span>HOY</span>
            <strong>{today.toLocaleDateString('es-AR', { day: '2-digit', month: 'short' })}</strong>
          </div>
        </header>

        <section className="stats-grid" aria-label="Resumen de turnos">
          <article className="stat-card">
            <span className="stat-icon"><FaCalendarAlt /></span>
            <div><p>Turnos activos</p><strong>{activeAppointments.length}</strong></div>
            <span className="stat-note">en agenda</span>
          </article>
          <article className="stat-card">
            <span className="stat-icon"><FaClock /></span>
            <div><p>Para hoy</p><strong>{todayAppointments.length}</strong></div>
            <span className="stat-note">reservas</span>
          </article>
          <article className="stat-card">
            <span className="stat-icon muted"><FaTimes /></span>
            <div><p>Cancelados</p><strong>{cancelledAppointments.length}</strong></div>
            <span className="stat-note">histórico</span>
          </article>
        </section>

        {loading && <div className="notification loading">Cargando tu agenda...</div>}
        {error && <div className="notification error" role="alert">{error}</div>}
        {notification && <div className="notification success" role="status">{notification}</div>}

        <div className="appointments-layout">
          <section className="appointment-form-card">
            <div className="section-heading">
              <div>
                <p className="eyebrow">NUEVA RESERVA</p>
                <h2>Agendar un turno</h2>
              </div>
              <span className="heading-mark"><FaCalendarAlt /></span>
            </div>
            <p className="section-description">Completá los datos para sumar una visita a la agenda.</p>

            <form className="appointment-form-simple" onSubmit={handleAddAppointment}>
              <div className="form-fields">
                <div className="field-group">
                  <label htmlFor="clientId">Cliente</label>
                  <select id="clientId" name="clientId" value={formData.clientId} onChange={handleChange} required>
                    <option value="">Seleccioná un cliente</option>
                    {clients.map(client => (
                      <option key={client.id} value={client.id}>
                        {client.name} {client.lastName} · {client.phone}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="field-group">
                  <label htmlFor="barberId">Barbero</label>
                  <select id="barberId" name="barberId" value={formData.barberId} onChange={handleChange} required>
                    <option value="">¿Quién realiza el servicio?</option>
                    {barbers.map(barber => (
                      <option key={barber.id} value={barber.id}>{barber.name}</option>
                    ))}
                  </select>
                </div>

                <div className="field-row">
                  <div className="field-group">
                    <label htmlFor="date">Fecha</label>
                    <input id="date" type="date" name="date" value={formData.date} onChange={handleChange} required />
                  </div>
                  <div className="field-group">
                    <label htmlFor="time">Horario</label>
                    <input id="time" type="time" name="time" value={formData.time} onChange={handleChange} required />
                  </div>
                </div>

                <div className="field-group">
                  <label htmlFor="durationMinutes">Duración del servicio</label>
                  <select id="durationMinutes" name="durationMinutes" value={formData.durationMinutes} onChange={handleChange} required>
                    <option value="">Seleccioná la duración</option>
                    <option value="15">15 minutos</option>
                    <option value="30">30 minutos</option>
                    <option value="45">45 minutos</option>
                    <option value="60">1 hora</option>
                    <option value="75">1 hora 15 min</option>
                    <option value="90">1 hora 30 min</option>
                    <option value="120">2 horas</option>
                  </select>
                </div>
              </div>

              <div className="form-buttons">
                <button className="button-secondary" type="button" onClick={resetForm}>Limpiar</button>
                <button className="button-primary" type="submit" disabled={isSubmitting}>
                  {isSubmitting ? 'Agendando...' : 'Confirmar turno'}
                  <span aria-hidden="true">→</span>
                </button>
              </div>
            </form>

            <div className="form-footnote"><FaPhone /> Los datos del cliente se completan automáticamente.</div>
          </section>

          <section className="appointments-list">
            <div className="section-heading list-heading">
              <div>
                <p className="eyebrow">VISTA GENERAL</p>
                <h2>Turnos agendados <span className="count-badge">{visibleAppointments.length}</span></h2>
              </div>
            </div>

            <label className="search-field">
              <FaSearch aria-hidden="true" />
              <input
                type="search"
                placeholder="Buscar cliente, barbero o teléfono..."
                value={searchTerm}
                onChange={event => setSearchTerm(event.target.value)}
                aria-label="Buscar turnos"
              />
            </label>

            {visibleAppointments.length === 0 ? (
              <div className="no-data">
                <span className="empty-icon"><FaCalendarAlt /></span>
                <h3>{appointments.length === 0 ? 'Todavía no hay turnos' : 'No encontramos coincidencias'}</h3>
                <p>{appointments.length === 0 ? 'Cuando agendes una reserva, va a aparecer acá.' : 'Probá con otro nombre, teléfono o barbero.'}</p>
              </div>
            ) : (
              <div className="appointments-grid">
                {visibleAppointments.map(appointment => {
                  const appointmentDate = new Date(appointment.dateTime);
                  const isCancelled = appointment.status === 'CANCELLED';
                  const statusLabel = isCancelled
                    ? 'Cancelado'
                    : appointment.status === 'SCHEDULED'
                      ? 'Agendado'
                      : appointment.status || 'Activo';

                  return (
                    <article key={appointment.id} className={`appointment-card${isCancelled ? ' is-cancelled' : ''}`}>
                      <div className="card-header">
                        <div className="client-avatar" aria-hidden="true">
                          {(appointment.clientFullName || 'C').charAt(0).toUpperCase()}
                        </div>
                        <div className="client-heading">
                          <h3>{appointment.clientFullName}</h3>
                        </div>
                        <span className={`status-badge${isCancelled ? ' status-cancelled' : ''}`}>
                          <i aria-hidden="true" />{statusLabel}
                        </span>
                      </div>
                      <div className="barber-assignment">
                        <span className="barber-assignment-icon"><FaUserTie /></span>
                        <div className="barber-assignment-copy">
                          <small>BARBERO ASIGNADO</small>
                          <strong>{appointment.barberName || 'Barbero sin asignar'}</strong>
                        </div>
                      </div>
                      <div className="card-details">
                        <div className="detail-item">
                          <span className="detail-icon"><FaCalendarAlt /></span>
                          <div><small>FECHA Y HORA</small><strong>{appointmentDate.toLocaleDateString('es-AR', { day: '2-digit', month: 'short', year: 'numeric' })} · {appointmentDate.toLocaleTimeString('es-AR', { hour: '2-digit', minute: '2-digit' })}</strong></div>
                        </div>
                        <div className="detail-item">
                          <span className="detail-icon"><FaClock /></span>
                          <div><small>DURACIÓN</small><strong>{appointment.durationMinutes} min</strong></div>
                        </div>
                        <div className="detail-item">
                          <span className="detail-icon"><FaPhone /></span>
                          <div><small>CONTACTO</small><strong>{appointment.clientPhone}</strong></div>
                        </div>
                      </div>
                      <div className="card-actions">
                        {!isCancelled && (
                          <button className="btn-cancel" onClick={() => handleCancelAppointment(appointment.id)}>
                            <FaTimes /> Cancelar turno
                          </button>
                        )}
                        <button
                          className="btn-delete"
                          aria-label={`Eliminar turno de ${appointment.clientFullName}`}
                          onClick={() => setDeleteConfirmation({
                            id: appointment.id,
                            clientName: appointment.clientFullName,
                            dateTime: appointmentDate.toLocaleString('es-AR')
                          })}
                        >
                          <FaTrash />
                        </button>
                      </div>
                    </article>
                  );
                })}
              </div>
            )}
          </section>
        </div>

        {deleteConfirmation && (
          <div className="modal" role="presentation">
            <div className="modal-content" role="dialog" aria-modal="true" aria-labelledby="delete-title">
              <span className="modal-icon"><FaTrash /></span>
              <p className="eyebrow">CONFIRMAR ACCIÓN</p>
              <h2 id="delete-title">¿Eliminar este turno?</h2>
              <p>Esta acción no se puede deshacer. Vas a borrar la reserva de:</p>
              <p className="delete-summary"><strong>{deleteConfirmation.clientName}</strong><br />{deleteConfirmation.dateTime}</p>
              <div className="form-actions">
                <button className="btn-delete" onClick={() => handleDeleteAppointment(deleteConfirmation.id)}><FaTrash /> Eliminar turno</button>
                <button className="btn-cancel" onClick={() => setDeleteConfirmation(null)}><FaTimes /> Volver</button>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

function Appointments() {
  return <AppointmentManager />;
}

export default Appointments;
