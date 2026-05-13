import React, { createContext, useContext, useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  BrowserRouter,
  Routes,
  Route,
  NavLink,
  Navigate,
  useNavigate,
  useLocation
} from 'react-router-dom';
import axios from 'axios';
import {
  PieChart,
  Pie,
  Cell,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer
} from 'recharts';
import './style.css';

const API = 'http://localhost:8080/api';

const api = axios.create({ baseURL: API });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

function readStoredUser() {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null');
  } catch {
    return null;
  }
}

const AuthContext = createContext(null);

function useAuth() {
  return useContext(AuthContext);
}

function AuthProvider({ children }) {
  const [user, setUser] = useState(readStoredUser());

  const login = (authData) => {
    localStorage.setItem('token', authData.token);
    localStorage.setItem('user', JSON.stringify(authData));
    setUser(authData);
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

function ProtectedRoute({ children }) {
  const { user } = useAuth();
  const location = useLocation();

  if (!user) {
    return <Navigate to="/" replace state={{ from: location.pathname }} />;
  }

  return children;
}

function useData(path, defaultValue = []) {
  const [data, setData] = useState(defaultValue);
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      const response = await api.get(path);
      setData(response.data ?? defaultValue);
    } catch (err) {
      console.error(`API failed: ${path}`, err);
      setError(err?.response?.data?.message || err?.message || 'Request failed');
      setData(defaultValue);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [path]);

  return [data, load, setData, error];
}

function Login() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [form, setForm] = useState({ email: 'admin@zt.com', password: 'admin123' });
  const [err, setErr] = useState('');

  async function submit(e) {
    e.preventDefault();
    setErr('');

    try {
      const { data } = await api.post('/auth/login', form);
      login(data);
      navigate('/dashboard', { replace: true });
    } catch {
      setErr('Invalid login or blocked user');
    }
  }

  return (
    <div className="auth">
      <form onSubmit={submit} className="card authcard">
        <h1>SecureGate Login</h1>
        <p>Demo: admin@zt.com/admin123, analyst@zt.com/analyst123, user@zt.com/user123</p>

        <input
          placeholder="Email"
          value={form.email}
          onChange={(e) => setForm({ ...form, email: e.target.value })}
        />

        <input
          placeholder="Password"
          type="password"
          value={form.password}
          onChange={(e) => setForm({ ...form, password: e.target.value })}
        />

        <button type="submit">Login</button>
        {err && <b className="danger">{err}</b>}
      </form>
    </div>
  );
}

function Layout({ children }) {
  const navigate = useNavigate();
  const { user, logout } = useAuth();

  const links = [
    ['/dashboard', 'Dashboard'],
    ['/access', 'Request Access'],
    ['/devices', 'Devices'],
    ['/users', 'Users'],
    ['/resources', 'Resources'],
    ['/alerts', 'Alerts'],
    ['/audit', 'Audit Logs']
  ];

  function handleLogout() {
    logout();
    navigate('/', { replace: true });
  }

  return (
    <div className="app">
      <aside>
        <h2>SecureGate</h2>
        <p>
          {user?.fullName}
          <br />
          <small>{user?.roles?.join(', ')}</small>
        </p>

        {links.map(([to, label]) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) => (isActive ? 'active-link' : '')}
          >
            {label}
          </NavLink>
        ))}

        <button type="button" onClick={handleLogout}>Logout</button>
      </aside>

      <main key={useLocation().pathname}>{children}</main>
    </div>
  );
}

function Dashboard() {
  const [stats, setStats] = useState({});
  const [alerts] = useData('/alerts');

  useEffect(() => {
    api.get('/dashboard/stats')
      .then((r) => setStats(r.data))
      .catch((err) => console.error('Dashboard stats failed', err));
  }, []);

  const pie = [
    { name: 'Allowed', value: stats.allowed || 0 },
    { name: 'Denied', value: stats.denied || 0 },
    { name: 'Step-up', value: stats.stepUp || 0 }
  ];

  const bar = [
    { name: 'High Risk', value: stats.highRisk || 0 },
    { name: 'Open Alerts', value: stats.openAlerts || 0 },
    { name: 'Requests', value: stats.totalRequests || 0 }
  ];

  return (
    <Layout>
      <h1>Cybersecurity Monitoring Dashboard</h1>

      <div className="grid cards">
        {Object.entries(stats).map(([k, v]) => (
          <div className="card stat" key={k}>
            <span>{k}</span>
            <b>{String(v)}</b>
          </div>
        ))}
      </div>

      <div className="grid two">
        <div className="card">
          <h3>Access Decisions</h3>
          <ResponsiveContainer height={260}>
            <PieChart>
              <Pie data={pie} dataKey="value" nameKey="name" label>
                {pie.map((_, i) => <Cell key={i} />)}
              </Pie>
              <Tooltip />
            </PieChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h3>Security Snapshot</h3>
          <ResponsiveContainer height={260}>
            <BarChart data={bar}>
              <XAxis dataKey="name" />
              <YAxis />
              <Tooltip />
              <Bar dataKey="value" />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      <h2>Recent Alerts</h2>
      <Table data={Array.isArray(alerts) ? alerts.slice(0, 5) : []} cols={['id', 'title', 'severity', 'status', 'createdAt']} />
    </Layout>
  );
}

function Users() {
  const [data, load] = useData('/users');

  return (
    <Layout>
      <h1>User Management</h1>
      <Table
        data={Array.isArray(data) ? data : []}
        cols={['id', 'fullName', 'email', 'status', 'failedLoginAttempts']}
        actions={(u) => (
          <>
            <button type="button" onClick={() => api.put(`/users/${u.id}/block`).then(load)}>Block</button>
            <button type="button" onClick={() => api.put(`/users/${u.id}/unblock`).then(load)}>Unblock</button>
          </>
        )}
      />
    </Layout>
  );
}

function Devices() {
  const { user } = useAuth();
  const [data, load] = useData('/devices');
  const [form, setForm] = useState({
    deviceName: 'My Laptop',
    operatingSystem: 'Windows',
    browser: 'Chrome',
    ipAddress: '127.0.0.1',
    ownerId: user?.userId || 1
  });

  async function add(e) {
    e.preventDefault();
    await api.post('/devices/register', form);
    load();
  }

  return (
    <Layout>
      <h1>Device Management</h1>
      <Form
        onSubmit={add}
        form={form}
        setForm={setForm}
        fields={['deviceName', 'operatingSystem', 'browser', 'ipAddress', 'ownerId']}
      />
      <Table
        data={Array.isArray(data) ? data : []}
        cols={['id', 'deviceName', 'operatingSystem', 'browser', 'ipAddress', 'trustStatus']}
        actions={(d) => (
          <>
            <button type="button" onClick={() => api.put(`/devices/${d.id}/trust`).then(load)}>Trust</button>
            <button type="button" onClick={() => api.put(`/devices/${d.id}/block`).then(load)}>Block</button>
          </>
        )}
      />
    </Layout>
  );
}

function Resources() {
  const [data, load] = useData('/resources');
  const [form, setForm] = useState({
    name: 'Cloud Logs',
    type: 'CLOUD_SERVICE',
    sensitivity: 'HIGH',
    allowedRoles: ['ADMIN', 'ANALYST'],
    active: true
  });

  async function add(e) {
    e.preventDefault();
    await api.post('/resources', form);
    load();
  }

  return (
    <Layout>
      <h1>Resource Management</h1>

      <form className="card form" onSubmit={add}>
        <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />

        <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}>
          {['FILE', 'API', 'DATABASE', 'APP', 'CLOUD_SERVICE'].map((x) => <option key={x}>{x}</option>)}
        </select>

        <select value={form.sensitivity} onChange={(e) => setForm({ ...form, sensitivity: e.target.value })}>
          {['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'].map((x) => <option key={x}>{x}</option>)}
        </select>

        <input
          placeholder="Roles comma separated"
          value={form.allowedRoles.join(',')}
          onChange={(e) => setForm({ ...form, allowedRoles: e.target.value.split(',').map((x) => x.trim()) })}
        />

        <button type="submit">Add Resource</button>
      </form>

      <Table data={Array.isArray(data) ? data : []} cols={['id', 'name', 'type', 'sensitivity', 'active']} />
    </Layout>
  );
}

function Access() {
  const [resources] = useData('/resources');
  const [devices] = useData('/devices');
  const [requests, loadReq] = useData('/access/all');
  const [result, setResult] = useState(null);
  const [otp, setOtp] = useState('');
  const [form, setForm] = useState({ resourceId: '', deviceId: '', ipAddress: '127.0.0.1' });

  async function requestAccess(e) {
    e.preventDefault();
    const { data } = await api.post('/access/request', {
      resourceId: Number(form.resourceId),
      deviceId: Number(form.deviceId),
      ipAddress: form.ipAddress
    });
    setResult(data);
    loadReq();
  }

  async function verify() {
    const { data } = await api.post('/access/verify-otp', {
      accessRequestId: result.id,
      otpCode: otp
    });
    setResult(data);
    loadReq();
  }

  return (
    <Layout>
      <h1>Zero Trust Access Request</h1>

      <form className="card form" onSubmit={requestAccess}>
        <select required value={form.resourceId} onChange={(e) => setForm({ ...form, resourceId: e.target.value })}>
          <option value="">Select Resource</option>
          {(Array.isArray(resources) ? resources : []).map((r) => (
            <option key={r.id} value={r.id}>{r.name} - {r.sensitivity}</option>
          ))}
        </select>

        <select required value={form.deviceId} onChange={(e) => setForm({ ...form, deviceId: e.target.value })}>
          <option value="">Select Device</option>
          {(Array.isArray(devices) ? devices : []).map((d) => (
            <option key={d.id} value={d.id}>{d.deviceName} - {d.trustStatus}</option>
          ))}
        </select>

        <input value={form.ipAddress} onChange={(e) => setForm({ ...form, ipAddress: e.target.value })} />

        <button type="submit">Request Access</button>
      </form>

      {result && (
        <div className="card">
          <h2>Decision: {result.decision}</h2>
          <p>Risk: {result.riskScore} / {result.riskLevel}</p>
          <p>{result.reason}</p>

          {result.decision === 'STEP_UP_AUTH' && (
            <>
              <p className="hint">Demo OTP from backend response: <b>{result.otpCode}</b></p>
              <input placeholder="Enter OTP" value={otp} onChange={(e) => setOtp(e.target.value)} />
              <button type="button" onClick={verify}>Verify OTP</button>
            </>
          )}
        </div>
      )}

      <h2>All Access Requests</h2>
      <Table data={Array.isArray(requests) ? requests : []} cols={['id', 'riskScore', 'riskLevel', 'decision', 'status', 'reason', 'requestedAt']} />
    </Layout>
  );
}

function Alerts() {
  const [data, load] = useData('/alerts');

  async function updateStatus(id, status) {
    await api.put(`/alerts/${id}/status`, { status });
    load();
  }

  return (
    <Layout>
      <h1>Alert Management</h1>
      <Table
        data={Array.isArray(data) ? data : []}
        cols={['id', 'title', 'severity', 'status', 'message', 'createdAt']}
        actions={(a) => (
          <>
            <button type="button" onClick={() => updateStatus(a.id, 'INVESTIGATING')}>Investigate</button>
            <button type="button" onClick={() => updateStatus(a.id, 'RESOLVED')}>Resolve</button>
          </>
        )}
      />
    </Layout>
  );
}

function Audit() {
  const [data] = useData('/audit-logs');

  function exportCsv() {
    const rowsData = Array.isArray(data) ? data : [];
    if (rowsData.length === 0) return;

    const headers = Object.keys(rowsData[0]);
    const rows = [
      headers,
      ...rowsData.map((row) => headers.map((h) => JSON.stringify(row[h] ?? '')))
    ].map((r) => r.join(',')).join('\n');

    const a = document.createElement('a');
    a.href = URL.createObjectURL(new Blob([rows], { type: 'text/csv' }));
    a.download = 'audit-logs.csv';
    a.click();
  }

  return (
    <Layout>
      <h1>Audit Logs</h1>
      <button type="button" onClick={exportCsv}>Export CSV</button>
      <Table data={Array.isArray(data) ? data : []} cols={['id', 'actorEmail', 'action', 'resourceName', 'ipAddress', 'riskScore', 'decision', 'details', 'createdAt']} />
    </Layout>
  );
}

function Form({ form, setForm, fields, onSubmit }) {
  return (
    <form className="card form" onSubmit={onSubmit}>
      {fields.map((f) => (
        <input
          key={f}
          placeholder={f}
          value={form[f] ?? ''}
          onChange={(e) => setForm({ ...form, [f]: e.target.value })}
        />
      ))}
      <button type="submit">Submit</button>
    </form>
  );
}

function Table({ data, cols, actions }) {
  const rows = Array.isArray(data) ? data : [];

  return (
    <div className="tablewrap">
      <table>
        <thead>
          <tr>
            {cols.map((c) => <th key={c}>{c}</th>)}
            {actions && <th>Actions</th>}
          </tr>
        </thead>
        <tbody>
          {rows.length === 0 && (
            <tr>
              <td colSpan={cols.length + (actions ? 1 : 0)}>No data available</td>
            </tr>
          )}

          {rows.map((row, i) => (
            <tr key={row.id || i}>
              {cols.map((c) => (
                <td key={c}>
                  {typeof row[c] === 'object'
                    ? JSON.stringify(row[c])
                    : String(row[c] ?? '')}
                </td>
              ))}
              {actions && <td>{actions(row)}</td>}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function AppRoutes() {
  const { user } = useAuth();

  return (
    <Routes>
      <Route path="/" element={user ? <Navigate to="/dashboard" replace /> : <Login />} />

      <Route path="/dashboard" element={<ProtectedRoute><Dashboard /></ProtectedRoute>} />
      <Route path="/users" element={<ProtectedRoute><Users /></ProtectedRoute>} />
      <Route path="/devices" element={<ProtectedRoute><Devices /></ProtectedRoute>} />
      <Route path="/resources" element={<ProtectedRoute><Resources /></ProtectedRoute>} />
      <Route path="/access" element={<ProtectedRoute><Access /></ProtectedRoute>} />
      <Route path="/alerts" element={<ProtectedRoute><Alerts /></ProtectedRoute>} />
      <Route path="/audit" element={<ProtectedRoute><Audit /></ProtectedRoute>} />

      <Route path="*" element={<Navigate to={user ? '/dashboard' : '/'} replace />} />
    </Routes>
  );
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}

createRoot(document.getElementById('root')).render(<App />);
