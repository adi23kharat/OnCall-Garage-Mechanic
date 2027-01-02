import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

const HEALTH_STYLE = {
  HEALTHY: { color: '#10b981', borderColor: '#10b981', label: 'Process Healthy' },
  ATTENTION_NEEDED: { color: '#f59e0b', borderColor: '#f59e0b', label: 'Attention Needed' },
  CRITICAL: { color: '#ef4444', borderColor: '#ef4444', label: 'Critical Issue' },
};

const GARAGE_STATUS_LABEL = {
  WORKING_PROPERLY: { text: 'Working Properly', color: '#10b981' },
  BUSY_ALL_MECHANICS: { text: 'All Mechanics Busy', color: '#f59e0b' },
  NO_MECHANICS: { text: 'No Mechanics', color: '#f59e0b' },
  OFFLINE: { text: 'Offline', color: '#ef4444' },
};

function formatElapsed(isoString) {
  if (!isoString) return '';
  const diffSec = Math.max(0, Math.floor((Date.now() - new Date(isoString).getTime()) / 1000));
  if (diffSec < 60) return `${diffSec}s ago`;
  const mins = Math.floor(diffSec / 60);
  if (mins < 60) return `${mins}m ago`;
  const hrs = Math.floor(mins / 60);
  return `${hrs}h ${mins % 60}m ago`;
}

export default function AdminPortal({ onGaragesUpdated, onInspectRequest }) {
  const [overview, setOverview] = useState(null);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [selectedRequestId, setSelectedRequestId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busyGarageId, setBusyGarageId] = useState(null);
  const [busyMechanicId, setBusyMechanicId] = useState(null);
  const [error, setError] = useState('');

  const loadOverview = async () => {
    try {
      const data = await api.getAdminOverview();
      setOverview(data);
      setError('');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadOverview();
    const interval = setInterval(loadOverview, 4000);
    return () => clearInterval(interval);
  }, []);

  const handleToggleGarage = async (garage) => {
    setError('');
    setBusyGarageId(garage.id);
    try {
      await api.setGarageAvailability(garage.id, !garage.available);
      await loadOverview();
      if (onGaragesUpdated) {
        await onGaragesUpdated();
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setBusyGarageId(null);
    }
  };

  const handleDeleteMechanic = async (mechanic) => {
    if (!window.confirm(`Delete mechanic "${mechanic.name}" (${mechanic.garageName}) from the system?`)) {
      return;
    }
    setError('');
    setBusyMechanicId(mechanic.id);
    try {
      await api.deleteMechanic(mechanic.id);
      await loadOverview();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusyMechanicId(null);
    }
  };

  const handleSelectRequest = (req) => {
    setSelectedRequestId(req.id);
    if (onInspectRequest) {
      onInspectRequest(req);
    }
  };

  if (loading && !overview) {
    return (
      <div className="left-pane">
        <div className="card">
          <p className="muted">Loading Admin Process & Garage Monitor...</p>
        </div>
      </div>
    );
  }

  const healthMeta = HEALTH_STYLE[overview?.processHealth] || HEALTH_STYLE.HEALTHY;

  const filteredRequests = (overview?.recentRequests || []).filter((req) => {
    if (statusFilter === 'ALL') return true;
    if (statusFilter === 'ACTIVE') {
      return ['ACCEPTED', 'ON_THE_WAY', 'ARRIVED'].includes(req.status);
    }
    return req.status === statusFilter;
  });

  return (
    <div className="left-pane">
      {error && <div className="alert alert-error">{error}</div>}

      {overview && (
        <>
          <div className="card" style={{ borderColor: healthMeta.borderColor }}>
            <div className="item-header">
              <h2 style={{ margin: 0 }}>Admin Process Monitor</h2>
              <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                <span className="badge" style={{ color: healthMeta.color, borderColor: healthMeta.borderColor }}>
                  {healthMeta.label}
                </span>
                <button type="button" className="btn btn-secondary" onClick={loadOverview}>
                  Refresh
                </button>
              </div>
            </div>
            <p className="muted" style={{ margin: '6px 0 12px' }}>
              {overview.healthSummary}
            </p>

            <div className="form-grid" style={{ gridTemplateColumns: 'repeat(3, 1fr)' }}>
              <div className="item-card">
                <div className="muted">Pending</div>
                <strong style={{ fontSize: '1.15rem' }}>{overview.pendingRequests}</strong>
              </div>
              <div className="item-card">
                <div className="muted">Active Jobs</div>
                <strong style={{ fontSize: '1.15rem', color: '#3b82f6' }}>{overview.activeRequests}</strong>
              </div>
              <div className="item-card">
                <div className="muted">Completed</div>
                <strong style={{ fontSize: '1.15rem', color: '#10b981' }}>{overview.completedRequests}</strong>
              </div>
              <div className="item-card">
                <div className="muted">Stale (&gt;15m)</div>
                <strong
                  style={{
                    fontSize: '1.15rem',
                    color: overview.stalePendingRequests > 0 ? '#ef4444' : '#10b981',
                  }}
                >
                  {overview.stalePendingRequests}
                </strong>
              </div>
              <div className="item-card">
                <div className="muted">Garages Online</div>
                <strong style={{ fontSize: '1.15rem' }}>
                  {overview.availableGarages}/{overview.totalGarages}
                </strong>
              </div>
              <div className="item-card">
                <div className="muted">Mechanics Free</div>
                <strong style={{ fontSize: '1.15rem' }}>
                  {overview.availableMechanics}/{overview.totalMechanics}
                </strong>
              </div>
            </div>
          </div>

          <div className="card">
            <h2>Garage Operational Health ({overview.garages.length})</h2>
            <div className="list-stack">
              {overview.garages.map((g) => {
                const statusMeta = GARAGE_STATUS_LABEL[g.healthStatus] || {
                  text: g.healthStatus,
                  color: '#94a3b8',
                };
                return (
                  <div key={g.id} className="item-card">
                    <div className="item-header">
                      <div>
                        <strong>{g.name}</strong>
                        <div className="muted">
                          {g.ownerName} • {g.phone}
                        </div>
                      </div>
                      <span className="badge" style={{ color: statusMeta.color, borderColor: statusMeta.color }}>
                        {statusMeta.text}
                      </span>
                    </div>
                    <div className="muted" style={{ marginBottom: 8 }}>
                      Mechanics Free: <strong>{g.availableMechanics}/{g.totalMechanics}</strong> • Pending:{' '}
                      <strong>{g.pendingJobs}</strong> • Active: <strong>{g.activeJobs}</strong> • Done:{' '}
                      <strong>{g.completedJobs}</strong>
                    </div>
                    <button
                      type="button"
                      className={`btn ${g.available ? 'btn-warning' : 'btn-success'}`}
                      disabled={busyGarageId === g.id}
                      onClick={() => handleToggleGarage(g)}
                    >
                      {busyGarageId === g.id
                        ? 'Updating...'
                        : g.available
                          ? 'Mark Garage Offline'
                          : 'Bring Garage Online'}
                    </button>
                  </div>
                );
              })}
            </div>
          </div>

          <div className="card">
            <h2>Mechanics Monitor ({overview.mechanics?.length || 0})</h2>
            {!overview.mechanics || overview.mechanics.length === 0 ? (
              <p className="muted">No mechanics registered.</p>
            ) : (
              <div className="list-stack">
                {overview.mechanics.map((m) => (
                  <div key={m.id} className="item-card">
                    <div className="item-header">
                      <div>
                        <strong>{m.name}</strong>
                        <div className="muted">
                          {m.garageName} • {m.phone}
                        </div>
                      </div>
                      <div style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
                        <span className="badge">{m.available ? 'Available' : 'On Job'}</span>
                        <button
                          type="button"
                          className="btn btn-danger"
                          style={{ padding: '5px 10px', fontSize: '0.78rem' }}
                          disabled={busyMechanicId === m.id}
                          onClick={() => handleDeleteMechanic(m)}
                        >
                          {busyMechanicId === m.id ? 'Removing...' : 'Delete'}
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="card">
            <div className="item-header" style={{ marginBottom: 10 }}>
              <h2 style={{ margin: 0 }}>Service Process Queue ({filteredRequests.length})</h2>
              <select
                value={statusFilter}
                onChange={(e) => setStatusFilter(e.target.value)}
                style={{ width: 'auto', padding: '6px 10px' }}
              >
                <option value="ALL">All Statuses</option>
                <option value="PENDING">Pending</option>
                <option value="ACTIVE">Active (Accepted / En Route)</option>
                <option value="COMPLETED">Completed</option>
                <option value="CANCELLED">Cancelled</option>
              </select>
            </div>

            {filteredRequests.length === 0 ? (
              <p className="muted">No service requests match this filter.</p>
            ) : (
              <div className="list-stack">
                {filteredRequests.map((req) => (
                  <div
                    key={req.id}
                    className={`item-card ${selectedRequestId === req.id ? 'selected' : ''}`}
                    style={{ cursor: 'pointer' }}
                    onClick={() => handleSelectRequest(req)}
                  >
                    <div className="item-header">
                      <strong>
                        #{req.id} • {req.vehicleType} ({req.vehicleNumber})
                      </strong>
                      <span className="badge">{req.status}</span>
                    </div>
                    <div className="muted">
                      Customer: {req.customerName} ({req.customerPhone}) • {formatElapsed(req.createdAt)}
                    </div>
                    <div className="muted">
                      Garage: <strong>{req.garage?.name}</strong>
                      {req.mechanic ? ` • Mechanic: ${req.mechanic.name}` : ' • Unassigned'}
                    </div>
                    <div className="muted" style={{ marginTop: 4 }}>
                      Issue: {req.issueDescription}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
}
