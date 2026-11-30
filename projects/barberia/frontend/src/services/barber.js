import API from './api';
import { demoStore } from './demoStore';

const barberService = {
    getAll: () => demoStore.isDemoMode() ? demoStore.getAll('barbers') : API.get('/barbers'),
    getById: (id) => demoStore.isDemoMode() ? demoStore.getById('barbers', id) : API.get(`/barbers/${id}`),
    create: (barber) => demoStore.isDemoMode() ? demoStore.create('barbers', barber) : API.post('/barbers', barber),
    update: (id, barber) => demoStore.isDemoMode() ? demoStore.update('barbers', id, barber) : API.put(`/barbers/${id}`, barber),
    delete: (id) => demoStore.isDemoMode() ? demoStore.remove('barbers', id) : API.delete(`/barbers/${id}`)
};

export default barberService;