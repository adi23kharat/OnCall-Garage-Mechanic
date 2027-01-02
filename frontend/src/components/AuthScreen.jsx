import { useEffect, useRef, useState } from 'react';
import L from 'leaflet';
import { api, authStorage } from '../api/client.js';

const DEFAULT_GARAGE_COORDS = { lat: 18.5215, lon: 73.8465 };

function GarageLocationPickerMap({ lat, lon, onPick }) {
  const containerRef = useRef(null);
  const mapRef = useRef(null);
  const markerRef = useRef(null);
  const onPickRef = useRef(onPick);
  onPickRef.current = onPick;

  useEffect(() => {
    if (!containerRef.current || mapRef.current) return;

    const map = L.map(containerRef.current).setView([lat, lon], 13);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap contributors',
      maxZoom: 19,
    }).addTo(map);

    const marker = L.circleMarker([lat, lon], {
      radius: 9,
      color: '#ffffff',
      weight: 2,
      fillColor: '#2563eb',
      fillOpacity: 1,
    }).addTo(map);

    map.on('click', (e) => {
      onPickRef.current(
        Number(e.latlng.lat.toFixed(6)),
        Number(e.latlng.lng.toFixed(6))
      );
    });

    mapRef.current = map;
    markerRef.current = marker;

    return () => {
      map.remove();
      mapRef.current = null;
      markerRef.current = null;
    };
  }, []);

  useEffect(() => {
    if (!mapRef.current || !markerRef.current) return;
    if (Number.isFinite(lat) && Number.isFinite(lon)) {
      markerRef.current.setLatLng([lat, lon]);
      mapRef.current.panTo([lat, lon], { animate: true });
    }
  }, [lat, lon]);

  return (
    <div
      ref={containerRef}
      style={{
        height: 200,
        width: '100%',
        borderRadius: 10,
        border: '1px solid var(--border)',
        overflow: 'hidden',
      }}
    />
  );
}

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
    garageLatitude: DEFAULT_GARAGE_COORDS.lat,
    garageLongitude: DEFAULT_GARAGE_COORDS.lon,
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
              garageLatitude: Number(regForm.garageLatitude),
              garageLongitude: Number(regForm.garageLongitude),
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

  const useGarageGps = () => {
    if (!navigator.geolocation) {
      setError('Geolocation is not supported by your browser. Click the map instead.');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setRegForm((prev) => ({
          ...prev,
          garageLatitude: Number(pos.coords.latitude.toFixed(6)),
          garageLongitude: Number(pos.coords.longitude.toFixed(6)),
        }));
      },
      () => setError('Location permission denied. Click directly on the map to pick your garage spot.')
    );
  };

  const isGarageRegister = tab === 'REGISTER' && regForm.role === 'GARAGE';

  return (
    <div
      style={{
        minHeight: '100vh',
        display: 'grid',
        placeItems: 'center',
        padding: 20,
      }}
    >
      <div className="card" style={{ width: '100%', maxWidth: isGarageRegister ? 560 : 460 }}>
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
                <div className="form-full">
                  <div className="item-header" style={{ marginBottom: 6 }}>
                    <label style={{ margin: 0 }}>Select Garage Location (click map or use GPS)</label>
                    <button
                      type="button"
                      className="btn btn-secondary"
                      style={{ padding: '4px 10px', fontSize: '0.78rem' }}
                      onClick={useGarageGps}
                    >
                      Use My GPS
                    </button>
                  </div>
                  <GarageLocationPickerMap
                    lat={Number(regForm.garageLatitude) || DEFAULT_GARAGE_COORDS.lat}
                    lon={Number(regForm.garageLongitude) || DEFAULT_GARAGE_COORDS.lon}
                    onPick={(lat, lon) =>
                      setRegForm((prev) => ({ ...prev, garageLatitude: lat, garageLongitude: lon }))
                    }
                  />
                </div>
                <div>
                  <label>Garage Latitude</label>
                  <input
                    type="number"
                    step="any"
                    required
                    value={regForm.garageLatitude}
                    onChange={(e) => setRegForm({ ...regForm, garageLatitude: e.target.value })}
                  />
                </div>
                <div>
                  <label>Garage Longitude</label>
                  <input
                    type="number"
                    step="any"
                    required
                    value={regForm.garageLongitude}
                    onChange={(e) => setRegForm({ ...regForm, garageLongitude: e.target.value })}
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
