import API from './api';
import { demoStore } from './demoStore';

const clientService = {
  getAll: () => demoStore.isDemoMode() ? demoStore.getAll('clients') : API.get('/clients'),
  getById: (id) => demoStore.isDemoMode() ? demoStore.getById('clients', id) : API.get(`/clients/${id}`),
  create: (client) => demoStore.isDemoMode() ? demoStore.create('clients', client) : API.post('/clients', client),
  update: (id, client) => demoStore.isDemoMode() ? demoStore.update('clients', id, client) : API.put(`/clients/${id}`, client),
  delete: (id) => demoStore.isDemoMode() ? demoStore.remove('clients', id) : API.delete(`/clients/${id}`)
};

export default clientService;