import API from './api';
import { demoStore } from './demoStore';

const appointmentService = {
    getAll: () => demoStore.isDemoMode() ? demoStore.getAll('appointments') : API.get('/appointments'),
    getById: (id) => demoStore.isDemoMode() ? demoStore.getById('appointments', id) : API.get(`/appointments/${id}`),
    create: (appointment) => demoStore.isDemoMode() ? demoStore.createAppointment(appointment) : API.post('/appointments', appointment),
    cancel: (id) => demoStore.isDemoMode() ? demoStore.cancelAppointment(id) : API.put(`/appointments/${id}/cancel`),
    delete: (id) => demoStore.isDemoMode() ? demoStore.remove('appointments', id) : API.delete(`/appointments/${id}`)
};

export default appointmentService;