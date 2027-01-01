import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

const STATUS_STEPS = ['PENDING', 'ACCEPTED', 'ON_THE_WAY', 'ARRIVED', 'COMPLETED'];

export default function CustomerPortal({
  customerLocation,
  onChangeCustomerLocation,
  allGarages = [],
  nearbyGarages,
  selectedGarageId,
  onSelectGarageId,
  onNearbyGaragesLoaded,
  activeRequest,
  onActiveRequestChange,
}) {
  const [form, setForm] = useState({
    customerName: '',
    customerPhone: '',
    vehicleType: 'BIKE',
    vehicleNumber: '',
    issueDescription: '',
    customerAddressNote: '',
  });
  const [radiusKm, setRadiusKm] = useState(25);
  const [loadingGarages, setLoadingGarages] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const searchNearby = async (lat = customerLocation?.lat, lon = customerLocation?.lon, vType = form.vehicleType) => {
    if (lat == null || lon == null) {
      onNearbyGaragesLoaded([]);
      return;
    }
    setError('');
    setLoadingGarages(true);
    try {
      const list = await api.getNearbyGarages(lat, lon, vType, radiusKm);
      onNearbyGaragesLoaded(list);
      if (list.length > 0 && !list.some((g) => g.id === selectedGarageId)) {
        onSelectGarageId(list[0].id);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoadingGarages(false);
    }
  };

  useEffect(() => {
    if (customerLocation) {
      searchNearby();
    } else {
      onNearbyGaragesLoaded([]);
    }
  }, [customerLocation?.lat, customerLocation?.lon, form.vehicleType]);

  // Poll active request every 2 seconds so customer sees Mechanic's live location & status updates
  useEffect(() => {
    if (!activeRequest?.id) return;
    if (activeRequest.status === 'COMPLETED' || activeRequest.status === 'CANCELLED') return;

    const timer = setInterval(async () => {
      try {
        const fresh = await api.getServiceRequest(activeRequest.id);
        onActiveRequestChange(fresh);
      } catch {
        // Ignore transient polling hiccups
      }
    }, 2000);

    return () => clearInterval(timer);
  }, [activeRequest?.id, activeRequest?.status]);

  const useBrowserGps = () => {
    if (!navigator.geolocation) {
      setError('Geolocation is not supported by your browser. Click the map instead.');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        onChangeCustomerLocation({
          lat: Number(pos.coords.latitude.toFixed(6)),
          lon: Number(pos.coords.longitude.toFixed(6)),
        });
      },
      () => setError('Location permission denied. Click directly on the map to set your breakdown spot.')
    );
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!customerLocation) {
      setError('Please click on the map or use GPS to set your breakdown location first.');
      return;
    }
    setError('');
    setSubmitting(true);
    try {
      const created = await api.createServiceRequest({
        ...form,
        customerLatitude: customerLocation.lat,
        customerLongitude: customerLocation.lon,
        garageId: selectedGarageId || null,
      });
      onActiveRequestChange(created);
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  const distanceByGarageId = new Map(nearbyGarages.map((g) => [g.id, g.distanceKm]));
  const displayedGarages = allGarages
    .map((g) => ({
      ...g,
      distanceKm: distanceByGarageId.has(g.id) ? distanceByGarageId.get(g.id) : null,
    }))
    .sort((a, b) => {
      if (a.distanceKm != null && b.distanceKm != null) return a.distanceKm - b.distanceKm;
      if (a.distanceKm != null) return -1;
      if (b.distanceKm != null) return 1;
      return a.id - b.id;
    });

  const handleCancel = async () => {
    if (!activeRequest) return;
    try {
      const updated = await api.updateServiceRequestStatus(activeRequest.id, 'CANCELLED');
      onActiveRequestChange(updated);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="left-pane">
      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <h2>1. Breakdown Location & Vehicle</h2>
        <p className="muted" style={{ marginTop: 0 }}>
          Click anywhere on the map or use GPS to mark where your vehicle stopped.
        </p>

        <div className="btn-row" style={{ marginBottom: 10 }}>
          <button type="button" className="btn btn-secondary" onClick={useBrowserGps}>
            Use My GPS
          </button>
          <span className="coords-pill" style={{ alignSelf: 'center' }}>
            {customerLocation
              ? `${customerLocation.lat}, ${customerLocation.lon}`
              : 'Not selected yet (click map or Use My GPS)'}
          </span>
        </div>

        <form onSubmit={handleSubmit} className="form-grid">
          <div>
            <label>Your Name</label>
            <input
              required
              placeholder="Enter your name"
              value={form.customerName}
              onChange={(e) => setForm({ ...form, customerName: e.target.value })}
            />
          </div>
          <div>
            <label>Phone Number</label>
            <input
              required
              placeholder="Enter phone number"
              value={form.customerPhone}
              onChange={(e) => setForm({ ...form, customerPhone: e.target.value })}
            />
          </div>
          <div>
            <label>Vehicle Type</label>
            <select
              value={form.vehicleType}
              onChange={(e) => setForm({ ...form, vehicleType: e.target.value })}
            >
              <option value="BIKE">Bike / Scooter</option>
              <option value="CAR">Car / SUV</option>
            </select>
          </div>
          <div>
            <label>Vehicle Number</label>
            <input
              required
              placeholder="e.g. MH12XY4321"
              value={form.vehicleNumber}
              onChange={(e) => setForm({ ...form, vehicleNumber: e.target.value })}
            />
          </div>
          <div className="form-full">
            <label>What happened?</label>
            <textarea
              rows={2}
              required
              placeholder="Describe the breakdown issue"
              value={form.issueDescription}
              onChange={(e) => setForm({ ...form, issueDescription: e.target.value })}
            />
          </div>
          <div className="form-full">
            <label>Landmark / Road Note</label>
            <input
              placeholder="Optional landmark or road note"
              value={form.customerAddressNote}
              onChange={(e) => setForm({ ...form, customerAddressNote: e.target.value })}
            />
          </div>
          <div className="form-full btn-row">
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Sending Request...' : 'Request Selected Garage'}
            </button>
          </div>
        </form>
      </div>

      <div className="card">
        <div className="item-header">
          <h2 style={{ margin: 0 }}>2. All Garages ({displayedGarages.length})</h2>
          <div style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
            <select
              style={{ width: 95, padding: '5px 8px' }}
              value={radiusKm}
              onChange={(e) => setRadiusKm(Number(e.target.value))}
            >
              <option value={5}>5 km</option>
              <option value={15}>15 km</option>
              <option value={25}>25 km</option>
              <option value={100}>100 km</option>
            </select>
            <button
              type="button"
              className="btn btn-secondary"
              style={{ padding: '6px 10px' }}
              onClick={() => searchNearby()}
              disabled={loadingGarages}
            >
              Refresh
            </button>
          </div>
        </div>

        {displayedGarages.length === 0 ? (
          <p className="muted">No garages registered in the database yet.</p>
        ) : (
          <div className="list-stack">
            {displayedGarages.map((g) => (
              <div
                key={g.id}
                className={`item-card ${selectedGarageId === g.id ? 'selected' : ''}`}
                style={{ cursor: 'pointer' }}
                onClick={() => onSelectGarageId(g.id)}
              >
                <div className="item-header">
                  <strong>{g.name}</strong>
                  <span className="badge">
                    {g.distanceKm != null ? `${g.distanceKm} km away` : g.available ? 'Online' : 'Offline'}
                  </span>
                </div>
                <div className="muted">
                  {g.address} • {g.phone} • Rating {g.rating}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {activeRequest && (
        <div className="card">
          <div className="item-header">
            <h2 style={{ margin: 0 }}>3. Live Service Tracking (#{activeRequest.id})</h2>
            <span className={`badge badge-${activeRequest.status}`}>{activeRequest.status}</span>
          </div>

          <div className="timeline">
            {STATUS_STEPS.map((step) => {
              const currentIdx = STATUS_STEPS.indexOf(activeRequest.status);
              const stepIdx = STATUS_STEPS.indexOf(step);
              return (
                <span key={step} className={`step-chip ${currentIdx >= stepIdx ? 'done' : ''}`}>
                  {step}
                </span>
              );
            })}
          </div>

          <p className="muted" style={{ margin: '6px 0' }}>
            <strong>Garage:</strong> {activeRequest.garage.name} ({activeRequest.garage.phone})
          </p>

          {activeRequest.mechanic ? (
            <div className="alert alert-info" style={{ marginTop: 8 }}>
              <div>
                <strong>Assigned Mechanic:</strong> {activeRequest.mechanic.name} ({activeRequest.mechanic.phone})
              </div>
              <div>
                <strong>Mechanic Live GPS:</strong> {activeRequest.mechanic.currentLatitude},{' '}
                {activeRequest.mechanic.currentLongitude}
              </div>
              <div>
                <strong>Distance from you:</strong> {activeRequest.mechanicDistanceKm} km
                {activeRequest.estimatedArrivalMinutes
                  ? ` • ETA ~${activeRequest.estimatedArrivalMinutes} min`
                  : ''}
              </div>
            </div>
          ) : (
            <p className="muted">Waiting for garage to accept and assign a mechanic...</p>
          )}

          {activeRequest.status !== 'COMPLETED' && activeRequest.status !== 'CANCELLED' && (
            <div className="btn-row">
              <button type="button" className="btn btn-danger" onClick={handleCancel}>
                Cancel Request
              </button>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
