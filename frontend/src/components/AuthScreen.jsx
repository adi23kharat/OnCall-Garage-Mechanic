import { useState } from 'react';
import { api, authStorage } from '../api/client.js';

export default function AuthScreen({ onAuthenticated }) {
  const [tab, setTab] = useState('LOGIN'); // 'LOGIN' | 'REGISTER'
  const [loginForm, setLoginForm] = useState({ email: '', password: '' });
  const [regForm, setRegForm] = useState({
    fullName: '',
    email: '',
    phone: '',
    password: '',
    role: 'CUSTOMER',
    garageName: '',
    garageAddress: '',
    supportsBike: true,
    supportsCar: true,
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await api.login(loginForm);
      authStorage.setToken(res.token);
      onAuthenticated(res);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const payload = {
        fullName: regForm.fullName,
        email: regForm.email,
        phone: regForm.phone,
        password: regForm.password,
        role: regForm.role,
        ...(regForm.role === 'GARAGE'
          ? {
              garageName: regForm.garageName,
              garageAddress: regForm.garageAddress,
              garageLatitude: 18.5215,
              garageLongitude: 73.8465,
              supportsBike: regForm.supportsBike,
              supportsCar: regForm.supportsCar,
            }
          : {}),
      };
      const res = await api.register(payload);
      authStorage.setToken(res.token);
      onAuthenticated(res);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const fillDemo = (email) => {
    setTab('LOGIN');
    setError('');
    setLoginForm({ email, password: 'password123' });
  };

  return (
    <div
      style={{
        minHeight: '100vh',
        display: 'grid',
        placeItems: 'center',
        padding: 20,
      }}
    >
      <div className="card" style={{ width: '100%', maxWidth: 460 }}>
        <div className="brand" style={{ marginBottom: 16 }}>
          <div className="brand-badge">OC</div>
          <div>
            <h1>OnCall Garage Mechanic</h1>
            <p>Login or create an account to continue</p>
          </div>
        </div>

        <div className="tab-group" style={{ marginBottom: 16 }}>
          <button
            type="button"
            className={`tab-btn ${tab === 'LOGIN' ? 'active' : ''}`}
            style={{ flex: 1 }}
            onClick={() => {
              setTab('LOGIN');
              setError('');
            }}
          >
            Login
          </button>
          <button
            type="button"
            className={`tab-btn ${tab === 'REGISTER' ? 'active' : ''}`}
            style={{ flex: 1 }}
            onClick={() => {
              setTab('REGISTER');
              setError('');
            }}
          >
            Register
          </button>
        </div>

        {error && (
          <div className="alert alert-error" style={{ marginBottom: 12 }}>
            {error}
          </div>
        )}

        {tab === 'LOGIN' ? (
          <form onSubmit={handleLogin} className="list-stack">
            <div>
              <label>Email</label>
              <input
                type="email"
                required
                placeholder="you@example.com"
                value={loginForm.email}
                onChange={(e) => setLoginForm({ ...loginForm, email: e.target.value })}
              />
            </div>
            <div>
              <label>Password</label>
              <input
                type="password"
                required
                placeholder="Minimum 6 characters"
                value={loginForm.password}
                onChange={(e) => setLoginForm({ ...loginForm, password: e.target.value })}
              />
            </div>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? 'Signing in...' : 'Login'}
            </button>

            <div className="item-card" style={{ marginTop: 8 }}>
              <div className="muted" style={{ marginBottom: 8 }}>
                <strong>Quick Demo Accounts</strong> (password: <code>password123</code>)
              </div>
              <div className="btn-row" style={{ marginTop: 0 }}>
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => fillDemo('customer@oncall.com')}
                >
                  Fill Customer Demo
                </button>
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => fillDemo('garage@oncall.com')}
                >
                  Fill Garage Demo
                </button>
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => fillDemo('admin@oncall.com')}
                >
                  Fill Admin Demo
                </button>
              </div>
            </div>
          </form>
        ) : (
          <form onSubmit={handleRegister} className="form-grid">
            <div className="form-full">
              <label>Full Name</label>
              <input
                required
                placeholder="Your full name"
                value={regForm.fullName}
                onChange={(e) => setRegForm({ ...regForm, fullName: e.target.value })}
              />
            </div>
            <div>
              <label>Email</label>
              <input
                type="email"
                required
                placeholder="you@example.com"
                value={regForm.email}
                onChange={(e) => setRegForm({ ...regForm, email: e.target.value })}
              />
            </div>
            <div>
              <label>Phone</label>
              <input
                required
                placeholder="9876543210"
                value={regForm.phone}
                onChange={(e) => setRegForm({ ...regForm, phone: e.target.value })}
              />
            </div>
            <div>
              <label>Password</label>
              <input
                type="password"
                minLength={6}
                required
                placeholder="Min 6 chars"
                value={regForm.password}
                onChange={(e) => setRegForm({ ...regForm, password: e.target.value })}
              />
            </div>
            <div>
              <label>Account Role</label>
              <select
                value={regForm.role}
                onChange={(e) => setRegForm({ ...regForm, role: e.target.value })}
              >
                <option value="CUSTOMER">Customer (Need Mechanic)</option>
                <option value="GARAGE">Garage / Mechanic</option>
              </select>
            </div>

            {regForm.role === 'GARAGE' && (
              <>
                <div className="form-full">
                  <label>Garage Name</label>
                  <input
                    required
                    placeholder="e.g. City Rescue Garage"
                    value={regForm.garageName}
                    onChange={(e) => setRegForm({ ...regForm, garageName: e.target.value })}
                  />
                </div>
                <div className="form-full">
                  <label>Garage Address</label>
                  <input
                    required
                    placeholder="e.g. Main Highway Road"
                    value={regForm.garageAddress}
                    onChange={(e) => setRegForm({ ...regForm, garageAddress: e.target.value })}
                  />
                </div>
              </>
            )}

            <div className="form-full btn-row">
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
                {loading ? 'Creating Account...' : 'Create Account'}
              </button>
            </div>
          </form>
        )}
      </div>
    </div>
  );
}
