import { useEffect, useState } from 'react'
import axios from 'axios'
import './App.css'

const api = axios.create({ baseURL: 'http://localhost:8080/api' })
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('dataflow_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

function App() {
  const [auth, setAuth] = useState(() => {
    const saved = localStorage.getItem('dataflow_auth')
    return saved ? JSON.parse(saved) : null
  })
  const [view, setView] = useState('dashboard')
  const [jobs, setJobs] = useState([])
  const [dashboard, setDashboard] = useState(null)
  const [detail, setDetail] = useState(null)
  const [users, setUsers] = useState([])
  const [notice, setNotice] = useState('')
  const [uploading, setUploading] = useState(false)

  useEffect(() => {
    if (auth) loadData()
  }, [auth])

  useEffect(() => {
    if (!auth) return
    const timer = setInterval(loadData, 5000)
    return () => clearInterval(timer)
  }, [auth, view])

  useEffect(() => {
    if (!auth || view !== 'detail' || !detail?.job?.id) return
    const refreshDetail = async () => {
      try {
        const { data } = await api.get(`/imports/${detail.job.id}`)
        setDetail(data)
      } catch (error) {
        setNotice(error.response?.data?.message || 'No se pudo actualizar el detalle')
      }
    }
    const timer = setInterval(refreshDetail, 2000)
    return () => clearInterval(timer)
  }, [auth, view, detail?.job?.id])

  async function loadData() {
    try {
      const [history, stats] = await Promise.all([
        api.get('/imports'),
        api.get('/imports/dashboard'),
      ])
      setJobs(history.data)
      setDashboard(stats.data)
      if (auth.role === 'ADMIN') {
        try { setUsers((await api.get('/admin/users')).data) } catch {}
      }
    } catch (error) {
      if (error.response?.status === 401) logout()
    }
  }

  function logout() {
    localStorage.removeItem('dataflow_token')
    localStorage.removeItem('dataflow_auth')
    setAuth(null)
  }

  async function openDetail(id) {
    const { data } = await api.get(`/imports/${id}`)
    setDetail(data)
    setView('detail')
    return data
  }

  async function upload(file) {
    if (!file) return
    setUploading(true)
    setNotice('')
    const form = new FormData()
    form.append('file', file)
    try {
      const { data: uploaded } = await api.post('/imports', form)
      await loadData()
      const result = await openDetail(uploaded.id)
      setNotice(result.job.status === 'COMPLETED'
        ? 'Importación terminada. Abajo están los registros aceptados y los motivos de rechazo.'
        : 'Archivo recibido. El estado de procesamiento se actualiza automáticamente.')
    } catch (error) {
      setNotice(error.response?.data?.message || 'No se pudo cargar el archivo')
    } finally {
      setUploading(false)
    }
  }

  async function downloadErrors(id) {
    try {
      const { data } = await api.get(`/imports/${id}/errors/report`, {
        responseType: 'blob',
      })
      const url = URL.createObjectURL(data)
      const link = document.createElement('a')
      link.href = url
      link.download = `import-errors-${id}.csv`
      document.body.appendChild(link)
      link.click()
      link.remove()
      window.setTimeout(() => URL.revokeObjectURL(url), 1000)
    } catch {
      setNotice('No se pudo descargar el reporte de errores. Verificá tu sesión e intentá nuevamente.')
    }
  }

  if (!auth) return <AuthScreen onAuthenticated={(value) => setAuth(value)} />

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand"><span className="brand-mark">D</span><b>DataFlow</b></div>
        <nav>
          <button className={view === 'dashboard' ? 'active' : ''} onClick={() => setView('dashboard')}><span>▦</span>Dashboard</button>
          <button className={view === 'upload' ? 'active' : ''} onClick={() => setView('upload')}><span>⇧</span>Cargar CSV</button>
          <button className={view === 'history' ? 'active' : ''} onClick={() => setView('history')}><span>◷</span>Importaciones</button>
          {auth.role === 'ADMIN' && <button className={view === 'users' ? 'active' : ''} onClick={() => setView('users')}><span>◎</span>Usuarios</button>}
        </nav>
        <button className="logout" onClick={logout}>↪ Cerrar sesión</button>
      </aside>

      <main>
        <header className="topbar">
          <div><p className="eyebrow">Espacio de trabajo</p><h1>{view === 'dashboard' ? 'Dashboard' : view === 'upload' ? 'Nueva importación' : view === 'history' ? 'Historial' : view === 'users' ? 'Gestión de usuarios' : 'Detalle del procesamiento'}</h1></div>
          <div className="profile"><div className="avatar">{auth.name?.charAt(0).toUpperCase()}</div><div><b>{auth.name}</b><small>{auth.role}</small></div></div>
        </header>

        {notice && <div className="notice">{notice}</div>}

        {view === 'dashboard' && <Dashboard data={dashboard} jobs={jobs} openDetail={openDetail} />}
        {view === 'upload' && <UploadArea uploading={uploading} upload={upload} />}
        {view === 'history' && <History jobs={jobs} openDetail={openDetail} />}
        {view === 'users' && <Users users={users} reload={loadData} />}
        {view === 'detail' && detail && <Detail data={detail} back={() => setView('history')} onDownloadErrors={() => downloadErrors(detail.job.id)} />}
      </main>
    </div>
  )
}

function AuthScreen({ onAuthenticated }) {
  const [mode, setMode] = useState('login')
  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function submit(event) {
    event.preventDefault()
    setLoading(true); setError('')
    try {
      const path = mode === 'login' ? '/auth/login' : '/auth/register'
      const body = mode === 'login' ? { email: form.email, password: form.password } : form
      const { data } = await api.post(path, body)
      localStorage.setItem('dataflow_token', data.token)
      localStorage.setItem('dataflow_auth', JSON.stringify(data))
      onAuthenticated(data)
    } catch (err) {
      setError(err.response?.data?.message || 'No se pudo completar la operación')
    } finally { setLoading(false) }
  }

  return (
    <div className="auth-page">
      <div className="auth-brand"><span className="brand-mark">D</span><b>DataFlow</b></div>
      <form className="auth-card" onSubmit={submit}>
        <p className="eyebrow">Plataforma de datos</p>
        <h1>{mode === 'login' ? 'Bienvenido de nuevo' : 'Crear una cuenta'}</h1>
        <p className="muted">{mode === 'login' ? 'Ingresá para administrar tus importaciones.' : 'Registrate para comenzar a procesar archivos.'}</p>
        {mode === 'register' && <label>Nombre<input required value={form.name} onChange={(e) => setForm({...form, name: e.target.value})} /></label>}
        <label>Email<input type="email" required value={form.email} onChange={(e) => setForm({...form, email: e.target.value})} /></label>
        <label>Contraseña<input type="password" required minLength={6} value={form.password} onChange={(e) => setForm({...form, password: e.target.value})} /></label>
        {error && <div className="form-error">{error}</div>}
        <button className="primary" disabled={loading}>{loading ? 'Procesando...' : mode === 'login' ? 'Iniciar sesión' : 'Crear cuenta'}</button>
        <button type="button" className="text-button" onClick={() => setMode(mode === 'login' ? 'register' : 'login')}>
          {mode === 'login' ? '¿No tenés cuenta? Registrate' : '¿Ya tenés cuenta? Ingresá'}
        </button>
      </form>
    </div>
  )
}

function Dashboard({ data, jobs, openDetail }) {
  const cards = [
    ['Importaciones', data?.totalImports || 0, '◷', 'blue'],
    ['Registros exitosos', data?.totalSuccessful || 0, '✓', 'green'],
    ['Registros rechazados', data?.totalRejected || 0, '!', 'orange'],
    ['En proceso', data?.processing || 0, '↻', 'purple'],
  ]
  return (
    <>
      <section className="stats">{cards.map(([label, value, icon, tone]) => <article className="stat-card" key={label}><div className={`stat-icon ${tone}`}>{icon}</div><div><p>{label}</p><strong>{value}</strong></div></article>)}</section>
      <section className="panel">
        <div className="panel-head"><div><p className="eyebrow">Actividad reciente</p><h2>Últimas importaciones</h2></div></div>
        <JobsTable jobs={jobs.slice(0, 5)} openDetail={openDetail} />
      </section>
    </>
  )
}

function UploadArea({ uploading, upload }) {
  const [drag, setDrag] = useState(false)
  return (
    <section className="panel upload-panel">
      <div className="panel-head"><div><p className="eyebrow">Archivos CSV</p><h2>Subir datos</h2></div></div>
      <div className={`dropzone ${drag ? 'dragging' : ''}`} onDragOver={(e) => {e.preventDefault(); setDrag(true)}} onDragLeave={() => setDrag(false)} onDrop={(e) => {e.preventDefault(); setDrag(false); upload(e.dataTransfer.files[0])}}>
        <div className="upload-icon">⇧</div><h3>{uploading ? 'Procesando archivo...' : 'Arrastrá el archivo CSV acá'}</h3>
        <p>Máximo 10 MB · columnas obligatorias: <b>name</b> y <b>email</b></p>
        <label className="primary file-button">Seleccionar archivo<input type="file" accept=".csv,text/csv" onChange={(e) => upload(e.target.files[0])} disabled={uploading} /></label>
      </div>
    </section>
  )
}

function History({ jobs, openDetail }) {
  return <section className="panel"><div className="panel-head"><div><p className="eyebrow">Todos los archivos</p><h2>Historial de importaciones</h2></div></div><JobsTable jobs={jobs} openDetail={openDetail} /></section>
}

function JobsTable({ jobs, openDetail }) {
  if (!jobs.length) return <div className="empty"><b>No hay importaciones</b><p>Subí tu primer archivo CSV para comenzar.</p></div>
  return <div className="table-wrap"><table><thead><tr><th>Archivo</th><th>Estado</th><th>Total</th><th>Exitosos</th><th>Rechazados</th><th>Fecha</th><th></th></tr></thead><tbody>{jobs.map((job) => <tr key={job.id}><td><b>{job.fileName}</b></td><td><span className={`status ${job.status.toLowerCase()}`}>{job.status}</span></td><td>{job.totalRecords}</td><td>{job.successfulRecords}</td><td>{job.rejectedRecords}</td><td>{new Date(job.createdAt).toLocaleString()}</td><td><button className="icon-button" onClick={() => openDetail(job.id)}>→</button></td></tr>)}</tbody></table></div>
}

function Detail({ data, back, onDownloadErrors }) {
  const { job, records, errors } = data
  return (
    <>
      <button className="back" onClick={back}>← Volver al historial</button>
      <section className="detail-summary">
        <article><p>Archivo</p><b>{job.fileName}</b></article><article><p>Estado</p><span className={`status ${job.status.toLowerCase()}`}>{job.status}</span></article><article><p>Procesados</p><b>{job.processedRecords} / {job.totalRecords}</b></article><article><p>Exitosos</p><b className="green-text">{job.successfulRecords}</b></article><article><p>Rechazados</p><b className="orange-text">{job.rejectedRecords}</b></article>
      </section>
      <section className="panel"><div className="panel-head"><h2>Registros importados</h2></div><div className="table-wrap"><table><thead><tr><th>Nombre</th><th>Email</th><th>Teléfono</th><th>Edad</th></tr></thead><tbody>{records.map((record) => <tr key={record.id}><td>{record.name}</td><td>{record.email}</td><td>{record.phone || '-'}</td><td>{record.age ?? '-'}</td></tr>)}</tbody></table>{!records.length && <div className="empty">Sin registros válidos</div>}</div></section>
      <section className="panel"><div className="panel-head"><div><h2>Registros rechazados</h2></div><button type="button" className="secondary" onClick={onDownloadErrors}>Descargar errores</button></div><div className="table-wrap"><table><thead><tr><th>Fila</th><th>Motivo</th><th>Registro original</th></tr></thead><tbody>{errors.map((error) => <tr key={error.id}><td>{error.rowNumber}</td><td>{error.reason}</td><td>{error.rawRecord}</td></tr>)}</tbody></table>{!errors.length && <div className="empty">Sin errores</div>}</div></section>
    </>
  )
}

function Users({ users, reload }) {
  async function changeRole(id, role) {
    await api.patch(`/admin/users/${id}/role`, { role })
    reload()
  }
  async function remove(id) {
    if (confirm('¿Eliminar este usuario?')) { await api.delete(`/admin/users/${id}`); reload() }
  }
  return <section className="panel"><div className="panel-head"><h2>Usuarios</h2></div><div className="table-wrap"><table><thead><tr><th>Nombre</th><th>Email</th><th>Rol</th><th>Acciones</th></tr></thead><tbody>{users.map((user) => <tr key={user.id}><td>{user.name}</td><td>{user.email}</td><td><select value={user.role} onChange={(e) => changeRole(user.id, e.target.value)}><option>USER</option><option>ADMIN</option></select></td><td><button className="delete" onClick={() => remove(user.id)}>Eliminar</button></td></tr>)}</tbody></table></div></section>
}

export default App
