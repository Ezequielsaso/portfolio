import axios from 'axios';

const API = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 10000,
});

API.interceptors.request.use(request => {
    console.log('📤 Request:', request.method, request.url);
    return request;
});

API.interceptors.response.use(
    response => {
        console.log('📥 Response:', response.status, response.config.url);
        return response;
    },
    error => {
        console.error('❌ Error:', error.response?.status, error.response?.data || error.message);
        return Promise.reject(error);
    }
);

export default API;