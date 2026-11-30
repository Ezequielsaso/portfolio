const STORAGE_KEY = 'barberia-portfolio-demo';

function dateTimeInDays(daysFromNow, hour, minute) {
    const date = new Date();
    date.setDate(date.getDate() + daysFromNow);
    date.setHours(hour, minute, 0, 0);

    const pad = value => String(value).padStart(2, '0');
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(hour)}:${pad(minute)}:00`;
}

function createInitialData() {
    return {
        barbers: [
            { id: 1, name: 'Bruno Vidal', specialty: 'Cortes clásicos', email: 'bruno@barberia.test', phone: '000 000 0101' },
            { id: 2, name: 'Luca Benítez', specialty: 'Barba y perfilado', email: 'luca@barberia.test', phone: '000 000 0102' }
        ],
        clients: [
            { id: 1, name: 'Mateo', lastName: 'Sosa', phone: '000 000 0201' },
            { id: 2, name: 'Camila', lastName: 'Ferreyra', phone: '000 000 0202' },
            { id: 3, name: 'Nicolás', lastName: 'Acosta', phone: '000 000 0203' }
        ],
        appointments: [
            {
                id: 1,
                clientFullName: 'Mateo Sosa',
                clientPhone: '000 000 0201',
                barberName: 'Bruno Vidal',
                dateTime: dateTimeInDays(1, 10, 30),
                durationMinutes: 45,
                status: 'SCHEDULED'
            },
            {
                id: 2,
                clientFullName: 'Camila Ferreyra',
                clientPhone: '000 000 0202',
                barberName: 'Luca Benítez',
                dateTime: dateTimeInDays(1, 12, 0),
                durationMinutes: 30,
                status: 'SCHEDULED'
            },
            {
                id: 3,
                clientFullName: 'Nicolás Acosta',
                clientPhone: '000 000 0203',
                barberName: 'Bruno Vidal',
                dateTime: dateTimeInDays(2, 17, 0),
                durationMinutes: 60,
                status: 'CANCELLED'
            }
        ]
    };
}

function clone(value) {
    return JSON.parse(JSON.stringify(value));
}

function getData() {
    const storedData = window.sessionStorage.getItem(STORAGE_KEY);
    if (storedData) {
        return JSON.parse(storedData);
    }

    const initialData = createInitialData();
    window.sessionStorage.setItem(STORAGE_KEY, JSON.stringify(initialData));
    return initialData;
}

function saveData(data) {
    window.sessionStorage.setItem(STORAGE_KEY, JSON.stringify(data));
}

function nextId(records) {
    return records.reduce((highest, record) => Math.max(highest, Number(record.id) || 0), 0) + 1;
}

function findRecord(records, id, type) {
    const record = records.find(item => Number(item.id) === Number(id));
    if (!record) {
        throw new Error(`${type} no encontrado en la demo.`);
    }
    return record;
}

async function getAll(collection) {
    return { data: clone(getData()[collection]) };
}

async function getById(collection, id) {
    const data = getData();
    return { data: clone(findRecord(data[collection], id, 'Registro')) };
}

async function create(collection, values) {
    const data = getData();
    const record = { ...values, id: nextId(data[collection]) };
    data[collection].push(record);
    saveData(data);
    return { data: clone(record) };
}

async function update(collection, id, values) {
    const data = getData();
    const record = findRecord(data[collection], id, 'Registro');
    Object.assign(record, values);
    saveData(data);
    return { data: clone(record) };
}

async function remove(collection, id) {
    const data = getData();
    findRecord(data[collection], id, 'Registro');
    data[collection] = data[collection].filter(record => Number(record.id) !== Number(id));
    saveData(data);
    return { data: null };
}

async function createAppointment(values) {
    const data = getData();
    const barber = data.barbers.find(item => Number(item.id) === Number(values.barberId));
    const record = {
        id: nextId(data.appointments),
        clientFullName: `${values.name} ${values.lastName}`.trim(),
        clientPhone: values.phone,
        barberName: barber ? barber.name : '',
        dateTime: values.dateTime,
        durationMinutes: Number(values.durationMinutes),
        status: 'SCHEDULED'
    };
    data.appointments.push(record);
    saveData(data);
    return { data: clone(record) };
}

async function cancelAppointment(id) {
    const data = getData();
    const appointment = findRecord(data.appointments, id, 'Turno');
    appointment.status = 'CANCELLED';
    saveData(data);
    return { data: clone(appointment) };
}

export const demoStore = {
    isDemoMode: () => window.location.pathname.startsWith('/demo/')
        || window.location.hash.startsWith('#/demo/'),
    getAll,
    getById,
    create,
    update,
    remove,
    createAppointment,
    cancelAppointment
};
