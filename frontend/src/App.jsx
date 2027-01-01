import { useEffect, useState } from 'react';
import { api, authStorage } from './api/client.js';
import AuthScreen from './components/AuthScreen.jsx';
import CustomerPortal from './components/CustomerPortal.jsx';
import GaragePortal from './components/GaragePortal.jsx';
import AdminPortal from './components/AdminPortal.jsx';
import LiveMap from './components/LiveMap.jsx';

const DEFAULT_COORDS = { lat: 18.5215, lon: 73.8465 };

export default function App() {
  const [currentUser, setCurrentUser] = useState(null);
  const [checkingAuth, setCheckingAuth] = useState(true);
  const [mode, setMode] = useState('CUSTOMER'); // 'CUSTOMER' | 'GARAGE' | 'ADMIN'
  const [customerLocation, setCustomerLocation] = useState(null);
  const [mapPickedLocation, setMapPickedLocation] = useState(DEFAULT_COORDS);
  const [allGarages, setAllGarages] = useState([]);
  const [nearbyGarages, setNearbyGarages] = useState([]);
  const [selectedGarageId, setSelectedGarageId] = useState(null);
  const [activeRequest, setActiveRequest] = useState(null);
  const [inspectedRequest, setInspectedRequest] = useState(null);
  const [backendStatus, setBackendStatus] = useState('checking');

  const refreshGarages = async (preferGarageId = null) => {
    try {
      const garages = await api.getAllGarages();
      setAllGarages(garages);
      if (preferGarageId) {
        setSelectedGarageId(preferGarageId);
      } else if (!selectedGarageId && garages.length > 0) {
        setSelectedGarageId(garages[0].id);
      }
      setBackendStatus('connected');
    } catch {
      setBackendStatus('offline');
    }
  };

  useEffect(() => {
    const restoreSession = async () => {
      if (authStorage.getToken()) {
        try {
          const user = await api.getMe();
          setCurrentUser(user);
          setMode(user.role === 'ADMIN' ? 'ADMIN' : user.role === 'GARAGE' ? 'GARAGE' : 'CUSTOMER');
          if (user.garageId) {
            setSelectedGarageId(user.garageId);
          }
        } catch {
          authStorage.clearToken();
        }
      }
      setCheckingAuth(false);
    };
    restoreSession();
  }, []);

  useEffect(() => {
    if (currentUser) {
      refreshGarages(currentUser.garageId || null);
    }
  }, [currentUser?.userId]);

  const handleAuthenticated = (authData) => {
    setCurrentUser(authData);
    setMode(authData.role === 'ADMIN' ? 'ADMIN' : authData.role === 'GARAGE' ? 'GARAGE' : 'CUSTOMER');
    if (authData.garageId) {
      setSelectedGarageId(authData.garageId);
    }
  };

  const handleLogout = () => {
    authStorage.clearToken();
    setCurrentUser(null);
    setCustomerLocation(null);
    setActiveRequest(null);
    setInspectedRequest(null);
  };

  if (checkingAuth) {
    return (
      <div style={{ minHeight: '100vh', display: 'grid', placeItems: 'center' }}>
        <p className="muted">Loading OnCall Garage Mechanic...</p>
      </div>
    );
  }

  if (!currentUser) {
    return <AuthScreen onAuthenticated={handleAuthenticated} />;
  }

  const displayedRequest = mode === 'CUSTOMER' ? activeRequest : inspectedRequest;

  const mapCustomerPin =
    mode === 'CUSTOMER'
      ? customerLocation
      : inspectedRequest
        ? { lat: inspectedRequest.customerLatitude, lon: inspectedRequest.customerLongitude }
        : null;

  const mapMechanicPin = displayedRequest?.mechanic
    ? {
        lat: displayedRequest.mechanic.currentLatitude,
        lon: displayedRequest.mechanic.currentLongitude,
      }
    : null;

  const mapGarages =
    mode === 'GARAGE'
      ? allGarages.filter((g) => g.id === selectedGarageId)
      : allGarages;

  const ownGarage = allGarages.find((g) => g.id === selectedGarageId);
  const mapCenter =
    mapCustomerPin ||
    (mode === 'GARAGE' && ownGarage ? { lat: ownGarage.latitude, lon: ownGarage.longitude } : DEFAULT_COORDS);

  const handleMapClick = (coords) => {
    if (mode === 'CUSTOMER') {
      setCustomerLocation(coords);
    } else {
      setMapPickedLocation(coords);
    }
  };

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="brand">
          <div className="brand-badge">OC</div>
          <div>
            <h1>OnCall Garage Mechanic</h1>
            <p>
              Signed in as <strong>{currentUser.fullName}</strong> ({currentUser.role}) • Backend:{' '}
              <strong style={{ color: backendStatus === 'connected' ? '#10b981' : '#ef4444' }}>
                {backendStatus}
              </strong>
            </p>
          </div>
        </div>

        <div style={{ display: 'flex', gap: 10, alignItems: 'center', flexWrap: 'wrap' }}>
          <div className="tab-group">
            {currentUser.role === 'CUSTOMER' && (
              <button
                type="button"
                className={`tab-btn ${mode === 'CUSTOMER' ? 'active' : ''}`}
                onClick={() => setMode('CUSTOMER')}
              >
                Customer Portal
              </button>
            )}
            {currentUser.role === 'GARAGE' && (
              <button
                type="button"
                className={`tab-btn ${mode === 'GARAGE' ? 'active' : ''}`}
                onClick={() => setMode('GARAGE')}
              >
                Garage & Mechanic Portal
              </button>
            )}
            {currentUser.role === 'ADMIN' && (
              <button
                type="button"
                className={`tab-btn ${mode === 'ADMIN' ? 'active' : ''}`}
                onClick={() => setMode('ADMIN')}
              >
                Admin Monitor
              </button>
            )}
          </div>
          <button type="button" className="btn btn-secondary" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </header>

      <main className="workspace">
        {mode === 'CUSTOMER' ? (
          <CustomerPortal
            customerLocation={customerLocation}
            onChangeCustomerLocation={setCustomerLocation}
            allGarages={allGarages}
            nearbyGarages={nearbyGarages}
            selectedGarageId={selectedGarageId}
            onSelectGarageId={setSelectedGarageId}
            onNearbyGaragesLoaded={setNearbyGarages}
            activeRequest={activeRequest}
            onActiveRequestChange={setActiveRequest}
          />
        ) : mode === 'ADMIN' ? (
          <AdminPortal
            onGaragesUpdated={refreshGarages}
            onInspectRequest={setInspectedRequest}
          />
        ) : (
          <GaragePortal
            allGarages={allGarages}
            selectedGarageId={selectedGarageId}
            onSelectGarageId={setSelectedGarageId}
            onInspectRequest={setInspectedRequest}
          />
        )}

        <section className="right-pane">
          <LiveMap
            center={mapCenter}
            customerLocation={mapCustomerPin}
            garages={mapGarages}
            selectedGarageId={selectedGarageId}
            mechanicLocation={mapMechanicPin}
            mechanicName={displayedRequest?.mechanic?.name}
            onMapClick={handleMapClick}
            mapClickHint={
              mode === 'CUSTOMER'
                ? 'Click map to set Customer Breakdown Location'
                : 'Live map of garages, customer & mechanic locations'
            }
          />
        </section>
      </main>
    </div>
  );
}
