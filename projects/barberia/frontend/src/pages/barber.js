import React, { useCallback, useEffect, useState } from 'react';
import { FaEnvelope, FaPhone, FaPlus, FaSearch, FaStar, FaTimes, FaTrash, FaUserTie, FaEdit } from 'react-icons/fa';
import barberService from '../services/barber';
import useAppNavigation from '../useAppNavigation';
import './management.css';

function Barber() {
    const [barbers, setBarbers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [notification, setNotification] = useState(null);
    const [showForm, setShowForm] = useState(false);
    const [editingBarber, setEditingBarber] = useState(null);
    const [searchTerm, setSearchTerm] = useState('');
    const [formData, setFormData] = useState({
        name: '',
        email: '',
        phone: '',
        specialty: ''
    });
    const [deleteConfirmation, setDeleteConfirmation] = useState(null);
    const navigate = useAppNavigation();

    const normalizeBarber = (barber) => ({
        ...barber,
        email: barber.email || barber.correo || barber.mail || '',
        phone: barber.phone || barber.telefono || barber.phoneNumber || '',
        specialty: barber.specialty || barber.specialidad || ''
    });

    const loadBarbers = useCallback(async () => {
        try {
            setLoading(true);
            const response = await barberService.getAll();
            const rawList = Array.isArray(response.data)
                ? response.data
                : response.data?.barbers ?? [];

            setBarbers(rawList.map(normalizeBarber));
            setError(null);
        } catch (err) {
            const message = err?.response?.data?.message || err?.response?.data || err?.message;
            setError(`No pudimos cargar los barberos. ${message || 'Verificá que el servidor esté activo.'}`);
            console.error('loadBarbers error:', err);
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        loadBarbers();
    }, [loadBarbers]);

    const handleInputChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        const payload = {
            name: formData.name,
            specialty: formData.specialty,
            email: formData.email,
            phone: formData.phone,
            correo: formData.email,
            telefono: formData.phone
        };

        try {
            if (editingBarber) {
                await barberService.update(editingBarber.id, payload);
                setNotification('Barbero actualizado correctamente.');
            } else {
                await barberService.create(payload);
                setNotification('Barbero agregado correctamente.');
            }
            setShowForm(false);
            setEditingBarber(null);
            setFormData({ name: '', email: '', phone: '', specialty: '' });
            await loadBarbers();
        } catch (err) {
            const message = err?.response?.data?.message || err?.response?.data || err?.message;
            setNotification(`No se pudo guardar el barbero: ${message || 'Revisá los datos e intentá de nuevo.'}`);
            console.error('handleSubmit error:', err);
        }
    };

    const handleEdit = (barber) => {
        const normalized = normalizeBarber(barber);
        setEditingBarber(normalized);
        setFormData({
            name: normalized.name || '',
            email: normalized.email || '',
            phone: normalized.phone || '',
            specialty: normalized.specialty || ''
        });
        setShowForm(true);
    };

    const handleDelete = (id, name) => {
        setDeleteConfirmation({ id, name });
    };

    const performDelete = async () => {
        if (!deleteConfirmation) return;

        const { id } = deleteConfirmation;
        try {
            await barberService.delete(id);
            setNotification('Barbero eliminado correctamente.');
            await loadBarbers();
        } catch (err) {
            setNotification(`No se pudo eliminar el barbero: ${err?.response?.data?.message || err?.message || 'Intentá de nuevo.'}`);
            console.error('Error deleting barber:', err);
        } finally {
            setDeleteConfirmation(null);
        }
    };

    const cancelForm = () => {
        setShowForm(false);
        setEditingBarber(null);
        setFormData({ name: '', email: '', phone: '', specialty: '' });
    };

    const search = searchTerm.trim().toLocaleLowerCase();
    const visibleBarbers = barbers.filter(barber => [
        barber.name,
        barber.email,
        barber.phone,
        barber.specialty
    ].some(value => String(value || '').toLocaleLowerCase().includes(search)));
    const specialtyCount = new Set(barbers.map(barber => barber.specialty).filter(Boolean)).size;

    if (loading) {
        return (
            <div className="management-page">
                <div className="management-shell">
                    <div className="management-loading"><span className="management-spinner" />Cargando el equipo...</div>
                </div>
            </div>
        );
    }

    return (
        <div className="management-page">
            <div className="management-shell">
                <header className="management-header">
                    <div className="management-brand-mark"><FaUserTie /></div>
                    <div className="management-heading">
                        <p className="management-eyebrow">EL TALENTO DETRÁS DE CADA CORTE</p>
                        <h1>Nuestros barberos</h1>
                        <p className="management-subtitle">Conocé y organizá a tu equipo de trabajo.</p>
                    </div>
                    <nav className="management-nav" aria-label="Navegación principal">
                        <button className="is-current" aria-current="page">Barberos</button>
                        <button onClick={() => navigate('/clients')}>Clientes</button>
                        <button onClick={() => navigate('/appointments')}>Turnos</button>
                    </nav>
                    <button className="management-add" onClick={() => setShowForm(true)}>
                        <FaPlus /> <span>Agregar barbero</span>
                    </button>
                </header>

                <section className="management-stats" aria-label="Resumen del equipo">
                    <article className="management-stat">
                        <span className="management-stat-icon"><FaUserTie /></span>
                        <div><small>PERSONAS EN EL EQUIPO</small><strong>{barbers.length}</strong></div>
                    </article>
                    <article className="management-stat">
                        <span className="management-stat-icon"><FaStar /></span>
                        <div><small>ESPECIALIDADES</small><strong>{specialtyCount}</strong></div>
                    </article>
                    <div className="management-stats-note">Un buen equipo hace la diferencia.</div>
                </section>

                {notification && <div className="management-alert success" role="status">{notification}</div>}
                {error && <div className="management-alert error" role="alert">{error}</div>}

                <section className="management-content">
                    <div className="management-content-heading">
                        <div>
                            <p className="management-eyebrow">EQUIPO</p>
                            <h2>Personas y especialidades <span>{visibleBarbers.length}</span></h2>
                        </div>
                        <label className="management-search">
                            <FaSearch aria-hidden="true" />
                            <input
                                type="search"
                                placeholder="Buscar por nombre o especialidad..."
                                aria-label="Buscar barberos"
                                value={searchTerm}
                                onChange={event => setSearchTerm(event.target.value)}
                            />
                        </label>
                    </div>

                    {visibleBarbers.length === 0 ? (
                        <div className="management-empty">
                            <span className="management-empty-icon"><FaUserTie /></span>
                            <h3>{barbers.length === 0 ? 'Todavía no hay barberos' : 'No encontramos coincidencias'}</h3>
                            <p>{barbers.length === 0 ? 'Sumá a tu primer barbero para empezar a organizar el equipo.' : 'Probá con otro nombre, email o especialidad.'}</p>
                            {barbers.length === 0 && (
                                <button className="management-empty-action" onClick={() => setShowForm(true)}>
                                    <FaPlus /> Agregar primer barbero
                                </button>
                            )}
                        </div>
                    ) : (
                        <div className="management-grid">
                            {visibleBarbers.map(barber => {
                                const initials = (barber.name || 'B')
                                    .trim()
                                    .split(/\s+/)
                                    .slice(0, 2)
                                    .map(part => part.charAt(0).toUpperCase())
                                    .join('');

                                return (
                                    <article key={barber.id} className="management-card">
                                        <div className="management-card-top">
                                            <div className="management-avatar">{initials}</div>
                                            <span className="management-tag">{barber.specialty || 'Barbero'}</span>
                                        </div>
                                        <h3>{barber.name}</h3>
                                        <div className="management-contact-list">
                                            <p><FaEnvelope /><span>{barber.email || 'Sin email registrado'}</span></p>
                                            <p><FaPhone /><span>{barber.phone || 'Sin teléfono registrado'}</span></p>
                                        </div>
                                        <div className="management-card-footer">
                                            <button className="management-edit" onClick={() => handleEdit(barber)}>
                                                <FaEdit /> Editar perfil
                                            </button>
                                            <button
                                                className="management-icon-button danger"
                                                aria-label={`Eliminar a ${barber.name}`}
                                                onClick={() => handleDelete(barber.id, barber.name)}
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

                {showForm && (
                    <div className="management-modal" role="presentation">
                        <div className="management-modal-content" role="dialog" aria-modal="true" aria-labelledby="barber-form-title">
                            <button className="management-modal-close" onClick={cancelForm} aria-label="Cerrar formulario"><FaTimes /></button>
                            <p className="management-eyebrow">{editingBarber ? 'ACTUALIZAR PERFIL' : 'SUMAR AL EQUIPO'}</p>
                            <h2 id="barber-form-title">{editingBarber ? 'Editar barbero' : 'Nuevo barbero'}</h2>
                            <p className="management-modal-intro">Completá la información del profesional.</p>
                            <form className="management-form" onSubmit={handleSubmit}>
                                <div className="management-field">
                                    <label htmlFor="barber-name">Nombre completo</label>
                                    <input id="barber-name" type="text" name="name" value={formData.name} onChange={handleInputChange} placeholder="Ej. Martín Pérez" required />
                                </div>
                                <div className="management-field-row">
                                    <div className="management-field">
                                        <label htmlFor="barber-email">Email</label>
                                        <input id="barber-email" type="email" name="email" value={formData.email} onChange={handleInputChange} placeholder="nombre@email.com" />
                                    </div>
                                    <div className="management-field">
                                        <label htmlFor="barber-phone">Teléfono</label>
                                        <input id="barber-phone" type="tel" name="phone" value={formData.phone} onChange={handleInputChange} placeholder="11 1234 5678" />
                                    </div>
                                </div>
                                <div className="management-field">
                                    <label htmlFor="barber-specialty">Especialidad</label>
                                    <input id="barber-specialty" type="text" name="specialty" value={formData.specialty} onChange={handleInputChange} placeholder="Ej. Cortes clásicos, barba..." />
                                </div>
                                <div className="management-modal-actions">
                                    <button type="button" className="management-secondary-button" onClick={cancelForm}>Cancelar</button>
                                    <button type="submit" className="management-primary-button">{editingBarber ? 'Guardar cambios' : 'Agregar barbero'}</button>
                                </div>
                            </form>
                        </div>
                    </div>
                )}

                {deleteConfirmation && (
                    <div className="management-modal" role="presentation">
                        <div className="management-modal-content management-confirmation" role="dialog" aria-modal="true" aria-labelledby="barber-delete-title">
                            <span className="management-confirm-icon"><FaTrash /></span>
                            <p className="management-eyebrow">CONFIRMAR ACCIÓN</p>
                            <h2 id="barber-delete-title">¿Eliminar a este barbero?</h2>
                            <p>Vas a eliminar a <strong>{deleteConfirmation.name}</strong> del equipo. Esta acción no se puede deshacer.</p>
                            <div className="management-modal-actions">
                                <button className="management-danger-button" onClick={performDelete}>Sí, eliminar</button>
                                <button className="management-secondary-button" onClick={() => setDeleteConfirmation(null)}>Conservar</button>
                            </div>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
}

export default Barber;
