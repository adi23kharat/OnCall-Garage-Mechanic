import { useEffect, useRef, useState } from 'react';
import { api } from '../api/client.js';

export default function GaragePortal({
  allGarages,
  selectedGarageId,
  onSelectGarageId,
  onInspectRequest,
}) {
  const [requests, setRequests] = useState([]);
  const [mechanics, setMechanics] = useState([]);
  const [selectedMechanicByReq, setSelectedMechanicByReq] = useState({});
  const [etaByReq, setEtaByReq] = useState({});
  const [newMechanic, setNewMechanic] = useState({ name: '', phone: '', supportsBike: true, supportsCar: true });
  const [error, setError] = useState('');
  const [simulatingReqId, setSimulatingReqId] = useState(null);
  const simTimerRef = useRef(null);

  const loadGarageDashboard = async (garageId) => {
    if (!garageId) return;
    try {
      const [reqs, mechs] = await Promise.all([
        api.getGarageRequests(garageId),
        api.getGarageMechanics(garageId),
      ]);
      setRequests(reqs);
      setMechanics(mechs);
      if (reqs.length > 0) {
        onInspectRequest(reqs[0]);
      }
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    if (!selectedGarageId && allGarages.length > 0) {
      onSelectGarageId(allGarages[0].id);
      return;
    }
    loadGarageDashboard(selectedGarageId);
    const interval = setInterval(() => loadGarageDashboard(selectedGarageId), 3000);
    return () => clearInterval(interval);
  }, [selectedGarageId, allGarages.length]);

  useEffect(() => {
    return () => {
      if (simTimerRef.current) clearInterval(simTimerRef.current);
    };
  }, []);

  const handleAccept = async (req) => {
    setError('');
    const mechanicId = Number(selectedMechanicByReq[req.id] || mechanics[0]?.id);
    if (!mechanicId) {
      setError('Add at least one mechanic to this garage before accepting.');
      return;
    }
    try {
      const eta = etaByReq[req.id] ? Number(etaByReq[req.id]) : null;
      const updated = await api.acceptServiceRequest(req.id, mechanicId, eta);
      onInspectRequest(updated);
      await loadGarageDashboard(selectedGarageId);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleStatusChange = async (reqId, status) => {
    setError('');
    try {
      const updated = await api.updateServiceRequestStatus(reqId, status);
      onInspectRequest(updated);
      await loadGarageDashboard(selectedGarageId);
    } catch (err) {
      setError(err.message);
    }
  };

  // Moves the assigned mechanic step-by-step toward the customer's breakdown location
  const simulateDriveToCustomer = async (req) => {
    if (!req.mechanic) return;
    if (simTimerRef.current) clearInterval(simTimerRef.current);

    setSimulatingReqId(req.id);
    if (req.status === 'ACCEPTED') {
      await api.updateServiceRequestStatus(req.id, 'ON_THE_WAY');
    }

    let currentLat = req.mechanic.currentLatitude;
    let currentLon = req.mechanic.currentLongitude;
    const targetLat = req.customerLatitude;
    const targetLon = req.customerLongitude;
    let step = 0;
    const totalSteps = 8;

    simTimerRef.current = setInterval(async () => {
      step += 1;
      const ratio = step / totalSteps;
      const nextLat = Number((currentLat + (targetLat - currentLat) * ratio).toFixed(6));
      const nextLon = Number((currentLon + (targetLon - currentLon) * ratio).toFixed(6));

      try {
        await api.updateMechanicLocation(req.mechanic.id, nextLat, nextLon);
        const fresh = await api.getServiceRequest(req.id);
        onInspectRequest(fresh);
        await loadGarageDashboard(selectedGarageId);

        if (step >= totalSteps) {
          clearInterval(simTimerRef.current);
          simTimerRef.current = null;
          setSimulatingReqId(null);
          await api.updateServiceRequestStatus(req.id, 'ARRIVED');
          const arrived = await api.getServiceRequest(req.id);
          onInspectRequest(arrived);
          await loadGarageDashboard(selectedGarageId);
        }
      } catch {
        clearInterval(simTimerRef.current);
        simTimerRef.current = null;
        setSimulatingReqId(null);
      }
    }, 1200);
  };

  const handleAddMechanic = async (e) => {
    e.preventDefault();
    if (!selectedGarageId) return;
    setError('');
    try {
      await api.addMechanic(selectedGarageId, newMechanic);
      setNewMechanic({ name: '', phone: '', supportsBike: true, supportsCar: true });
      await loadGarageDashboard(selectedGarageId);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDeleteMechanic = async (mechanic) => {
    if (!window.confirm(`Remove mechanic "${mechanic.name}" from the system?`)) {
      return;
    }
    setError('');
    try {
      await api.deleteMechanic(mechanic.id);
      await loadGarageDashboard(selectedGarageId);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="left-pane">
      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <h2>Incoming Customer Service Requests ({requests.length})</h2>
        {requests.length === 0 ? (
          <p className="muted">No requests yet for this garage.</p>
        ) : (
          <div className="list-stack">
            {requests.map((req) => (
              <div
                key={req.id}
                className="item-card"
                onClick={() => onInspectRequest(req)}
                style={{ cursor: 'pointer' }}
              >
                <div className="item-header">
                  <strong>
                    #{req.id} • {req.customerName} ({req.vehicleType})
                  </strong>
                  <span className={`badge badge-${req.status}`}>{req.status}</span>
                </div>

                <div className="muted" style={{ marginBottom: 6 }}>
                  <div>
                    <strong>Phone:</strong> {req.customerPhone} • <strong>Vehicle:</strong> {req.vehicleNumber}
                  </div>
                  <div>
                    <strong>Issue:</strong> {req.issueDescription}
                  </div>
                  <div>
                    <strong>Customer Location:</strong> {req.customerLatitude}, {req.customerLongitude} (
                    {req.garage.distanceFromCustomerKm} km away)
                  </div>
                  {req.customerAddressNote && (
                    <div>
                      <strong>Note:</strong> {req.customerAddressNote}
                    </div>
                  )}
                </div>

                {req.status === 'PENDING' && (
                  <div className="form-grid" style={{ marginTop: 8 }}>
                    <div>
                      <label>Assign Mechanic</label>
                      <select
                        value={selectedMechanicByReq[req.id] || mechanics[0]?.id || ''}
                        onChange={(e) =>
                          setSelectedMechanicByReq({ ...selectedMechanicByReq, [req.id]: e.target.value })
                        }
                      >
                        {mechanics.map((m) => (
                          <option key={m.id} value={m.id}>
                            {m.name} ({m.available ? 'Available' : 'Busy'})
                          </option>
                        ))}
                      </select>
                    </div>
                    <div>
                      <label>ETA (minutes)</label>
                      <input
                        type="number"
                        min="1"
                        placeholder="Auto"
                        value={etaByReq[req.id] || ''}
                        onChange={(e) => setEtaByReq({ ...etaByReq, [req.id]: e.target.value })}
                      />
                    </div>
                    <div className="form-full btn-row">
                      <button type="button" className="btn btn-primary" onClick={() => handleAccept(req)}>
                        Accept & Dispatch Mechanic
                      </button>
                    </div>
                  </div>
                )}

                {req.mechanic && req.status !== 'COMPLETED' && req.status !== 'CANCELLED' && (
                  <div className="btn-row">
                    <button
                      type="button"
                      className="btn btn-success"
                      disabled={simulatingReqId === req.id}
                      onClick={() => simulateDriveToCustomer(req)}
                    >
                      {simulatingReqId === req.id ? 'Driving to Customer...' : 'Simulate Live Drive to Customer'}
                    </button>
                    {req.status === 'ACCEPTED' && (
                      <button
                        type="button"
                        className="btn btn-warning"
                        onClick={() => handleStatusChange(req.id, 'ON_THE_WAY')}
                      >
                        Mark On The Way
                      </button>
                    )}
                    {req.status === 'ON_THE_WAY' && (
                      <button
                        type="button"
                        className="btn btn-warning"
                        onClick={() => handleStatusChange(req.id, 'ARRIVED')}
                      >
                        Mark Arrived
                      </button>
                    )}
                    <button
                      type="button"
                      className="btn btn-secondary"
                      onClick={() => handleStatusChange(req.id, 'COMPLETED')}
                    >
                      Complete Job
                    </button>
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </div>

      <div className="card">
        <h3>Garage Mechanics ({mechanics.length})</h3>
        <div className="list-stack" style={{ marginBottom: 10 }}>
          {mechanics.map((m) => (
            <div key={m.id} className="item-card">
              <div className="item-header">
                <strong>{m.name}</strong>
                <div style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
                  <span className="badge">{m.available ? 'Available' : 'On Job'}</span>
                  <button
                    type="button"
                    className="btn btn-danger"
                    style={{ padding: '4px 10px', fontSize: '0.78rem' }}
                    onClick={() => handleDeleteMechanic(m)}
                  >
                    Delete
                  </button>
                </div>
              </div>
              <div className="muted">
                {m.phone} • GPS: {m.currentLatitude}, {m.currentLongitude}
              </div>
            </div>
          ))}
        </div>

        <form onSubmit={handleAddMechanic} className="form-grid">
          <div>
            <label>Mechanic Name</label>
            <input
              required
              value={newMechanic.name}
              onChange={(e) => setNewMechanic({ ...newMechanic, name: e.target.value })}
            />
          </div>
          <div>
            <label>Phone</label>
            <input
              required
              value={newMechanic.phone}
              onChange={(e) => setNewMechanic({ ...newMechanic, phone: e.target.value })}
            />
          </div>
          <div className="form-full btn-row">
            <button type="submit" className="btn btn-secondary">
              + Add Mechanic to Garage
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
