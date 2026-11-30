import React, { useCallback, useEffect, useState } from 'react';
import { FaPhone, FaPlus, FaSearch, FaUser, FaUsers, FaTimes, FaTrash, FaEdit } from 'react-icons/fa';
import clientService from '../services/client';
import useAppNavigation from '../useAppNavigation';
import './management.css';

function Client() {
    const [clients, setClients] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [notification, setNotification] = useState(null);
    const [showForm, setShowForm] = useState(false);
    const [editingClient, setEditingClient] = useState(null);
    const [searchTerm, setSearchTerm] = useState('');
    const [formData, setFormData] = useState({
        name: '',
        lastName: '',
        phone: ''
    });
    const [deleteConfirmation, setDeleteConfirmation] = useState(null);
    const navigate = useAppNavigation();

    const loadClients = useCallback(async () => {
        try {
            setLoading(true);
            const response = await clientService.getAll();
            setClients(Array.isArray(response.data) ? response.data : []);
            setError(null);
        } catch (err) {
            setError('No pudimos cargar los clientes. Verificá que el servidor esté activo.');
            console.error('Error loading clients:', err);
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        loadClients();
    }, [loadClients]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            if (editingClient) {
                await clientService.update(editingClient.id, formData);
                setNotification('Cliente actualizado correctamente.');
            } else {
                await clientService.create(formData);
                setNotification('Cliente agregado correctamente.');
            }
            await loadClients();
            resetForm();
        } catch (err) {
            let errorMessage = 'Ocurrió un error inesperado.';

            if (err?.response?.status === 500) {
                errorMessage = 'Error del servidor. Verificá que esté correctamente configurado.';
            } else if (err?.response?.status === 400) {
                errorMessage = 'Los datos no son válidos. Revisalos e intentá de nuevo.';
            } else if (err?.response?.status === 404) {
                errorMessage = 'No encontramos el servicio solicitado.';
            } else if (typeof err?.response?.data === 'string') {
                errorMessage = err.response.data;
            } else if (err?.response?.data?.message) {
                errorMessage = err.response.data.message;
            } else if (err?.response?.data?.error) {
                errorMessage = err.response.data.error;
            } else if (err?.message) {
                errorMessage = err.message;
            }

            setError(`No se pudo guardar el cliente: ${errorMessage}`);
            console.error('Error saving client:', err);
        }
    };

    const handleEdit = (client) => {
        setEditingClient(client);
        setFormData({ name: client.name, lastName: client.lastName, phone: client.phone });
        setShowForm(true);
    };

    const handleDelete = async (id) => {
        try {
            await clientService.delete(id);
            setNotification('Cliente eliminado correctamente.');
            await loadClients();
            setDeleteConfirmation(null);
        } catch (err) {
            setError(`No se pudo eliminar el cliente: ${err?.response?.data?.message || err?.message || 'Intentá de nuevo.'}`);
            console.error('Error deleting client:', err);
        }
    };

    const resetForm = () => {
        setFormData({ name: '', lastName: '', phone: '' });
        setEditingClient(null);
        setShowForm(false);
    };

    const search = searchTerm.trim().toLocaleLowerCase();
    const visibleClients = clients.filter(client => [
        client.name,
        client.lastName,
        client.phone
    ].some(value => String(value || '').toLocaleLowerCase().includes(search)));

    if (loading) {
        return (
            <div className="management-page">
                <div className="management-shell">
                    <div className="management-loading"><span className="management-spinner" />Cargando clientes...</div>
                </div>
            </div>
        );
    }

    return (
        <div className="management-page">
            <div className="management-shell">
                <header className="management-header">
                    <div className="management-brand-mark"><FaUsers /></div>
                    <div className="management-heading">
                        <p className="management-eyebrow">ELLOS HACEN GRANDE TU BARBERÍA</p>
                        <h1>Clientes</h1>
                        <p className="management-subtitle">Un espacio para conocer y cuidar a quienes te eligen.</p>
                    </div>
                    <nav className="management-nav" aria-label="Navegación principal">
                        <button onClick={() => navigate('/')}>Barberos</button>
                        <button className="is-current" aria-current="page">Clientes</button>
                        <button onClick={() => navigate('/appointments')}>Turnos</button>
                    </nav>
                    <button className="management-add" onClick={() => setShowForm(true)}>
                        <FaPlus /> <span>Agregar cliente</span>
                    </button>
                </header>

                <section className="management-stats" aria-label="Resumen de clientes">
                    <article className="management-stat">
                        <span className="management-stat-icon"><FaUsers /></span>
                        <div><small>CLIENTES REGISTRADOS</small><strong>{clients.length}</strong></div>
                    </article>
                    <article className="management-stat">
                        <span className="management-stat-icon"><FaPhone /></span>
                        <div><small>CON TELÉFONO</small><strong>{clients.filter(client => client.phone).length}</strong></div>
                    </article>
                    <div className="management-stats-note">Cada visita empieza con una buena atención.</div>
                </section>

                {notification && <div className="management-alert success" role="status">{notification}</div>}
                {error && <div className="management-alert error" role="alert">{error}</div>}

                <section className="management-content">
                    <div className="management-content-heading">
                        <div>
                            <p className="management-eyebrow">COMUNIDAD</p>
                            <h2>Tu comunidad <span>{visibleClients.length}</span></h2>
                        </div>
                        <label className="management-search">
                            <FaSearch aria-hidden="true" />
                            <input
                                type="search"
                                placeholder="Buscar por nombre o teléfono..."
                                aria-label="Buscar clientes"
                                value={searchTerm}
                                onChange={event => setSearchTerm(event.target.value)}
                            />
                        </label>
                    </div>

                    {visibleClients.length === 0 ? (
                        <div className="management-empty">
                            <span className="management-empty-icon"><FaUser /></span>
                            <h3>{clients.length === 0 ? 'Todavía no hay clientes' : 'No encontramos coincidencias'}</h3>
                            <p>{clients.length === 0 ? 'Agregá clientes para tener su información siempre a mano.' : 'Probá con otro nombre, apellido o teléfono.'}</p>
                            {clients.length === 0 && (
                                <button className="management-empty-action" onClick={() => setShowForm(true)}>
                                    <FaPlus /> Agregar primer cliente
                                </button>
                            )}
                        </div>
                    ) : (
                        <div className="management-grid">
                            {visibleClients.map(client => {
                                const initials = `${client.name || ''} ${client.lastName || ''}`
                                    .trim()
                                    .split(/\s+/)
                                    .slice(0, 2)
                                    .map(part => part.charAt(0).toUpperCase())
                                    .join('') || 'C';

                                return (
                                    <article key={client.id} className="management-card">
                                        <div className="management-card-top">
                                            <div className="management-avatar client-avatar">{initials}</div>
                                            <span className="management-tag">Cliente</span>
                                        </div>
                                        <h3>{client.name} {client.lastName}</h3>
                                        <div className="management-contact-list">
                                            <p><FaPhone /><span>{client.phone || 'Sin teléfono registrado'}</span></p>
                                        </div>
                                        <div className="management-card-footer">
                                            <button className="management-edit" onClick={() => handleEdit(client)}>
                                                <FaEdit /> Editar perfil
                                            </button>
                                            <button
                                                className="management-icon-button danger"
                                                aria-label={`Eliminar a ${client.name} ${client.lastName}`}
                                                onClick={() => setDeleteConfirmation({ id: client.id, name: `${client.name} ${client.lastName}` })}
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
                        <div className="management-modal-content" role="dialog" aria-modal="true" aria-labelledby="client-form-title">
                            <button className="management-modal-close" onClick={resetForm} aria-label="Cerrar formulario"><FaTimes /></button>
                            <p className="management-eyebrow">{editingClient ? 'ACTUALIZAR CONTACTO' : 'SUMAR A LA COMUNIDAD'}</p>
                            <h2 id="client-form-title">{editingClient ? 'Editar cliente' : 'Nuevo cliente'}</h2>
                            <p className="management-modal-intro">Guardá sus datos para tenerlos a mano al agendar.</p>
                            <form className="management-form" onSubmit={handleSubmit}>
                                <div className="management-field-row">
                                    <div className="management-field">
                                        <label htmlFor="client-name">Nombre</label>
                                        <input id="client-name" type="text" value={formData.name} onChange={(e) => setFormData({ ...formData, name: e.target.value })} placeholder="Ej. Juan" required />
                                    </div>
                                    <div className="management-field">
                                        <label htmlFor="client-lastname">Apellido</label>
                                        <input id="client-lastname" type="text" value={formData.lastName} onChange={(e) => setFormData({ ...formData, lastName: e.target.value })} placeholder="Ej. Gómez" required />
                                    </div>
                                </div>
                                <div className="management-field">
                                    <label htmlFor="client-phone">Teléfono</label>
                                    <input id="client-phone" type="tel" value={formData.phone} onChange={(e) => setFormData({ ...formData, phone: e.target.value })} placeholder="11 1234 5678" required />
                                </div>
                                <div className="management-modal-actions">
                                    <button type="button" className="management-secondary-button" onClick={resetForm}>Cancelar</button>
                                    <button type="submit" className="management-primary-button">{editingClient ? 'Guardar cambios' : 'Agregar cliente'}</button>
                                </div>
                            </form>
                        </div>
                    </div>
                )}

                {deleteConfirmation && (
                    <div className="management-modal" role="presentation">
                        <div className="management-modal-content management-confirmation" role="dialog" aria-modal="true" aria-labelledby="client-delete-title">
                            <span className="management-confirm-icon"><FaTrash /></span>
                            <p className="management-eyebrow">CONFIRMAR ACCIÓN</p>
                            <h2 id="client-delete-title">¿Eliminar a este cliente?</h2>
                            <p>Vas a eliminar a <strong>{deleteConfirmation.name}</strong> de tus contactos. Esta acción no se puede deshacer.</p>
                            <div className="management-modal-actions">
                                <button className="management-danger-button" onClick={() => handleDelete(deleteConfirmation.id)}>Sí, eliminar</button>
                                <button className="management-secondary-button" onClick={() => setDeleteConfirmation(null)}>Conservar</button>
                            </div>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
}

export default Client;
