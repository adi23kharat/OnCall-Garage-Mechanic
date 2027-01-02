const API_BASE = import.meta.env.VITE_API_URL || '/api';
const TOKEN_KEY = 'oncall_token';

export const authStorage = {
  getToken: () => localStorage.getItem(TOKEN_KEY),
  setToken: (token) => localStorage.setItem(TOKEN_KEY, token),
  clearToken: () => localStorage.removeItem(TOKEN_KEY),
};

async function requestJson(url, options = {}) {
  const token = authStorage.getToken();
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...(options.headers || {}),
  };

  const response = await fetch(`${API_BASE}${url}`, {
    ...options,
    headers,
  });

  const data = await response.json().catch(() => null);
  if (!response.ok) {
    const details = data?.details
      ? Object.entries(data.details)
          .map(([field, msg]) => `${field}: ${msg}`)
          .join(', ')
      : '';
    throw new Error(details || data?.message || `Request failed (${response.status})`);
  }
  return data;
}

export const api = {
  getStatus: () => requestJson('/status'),

  register: (payload) =>
    requestJson('/auth/register', { method: 'POST', body: JSON.stringify(payload) }),

  login: (payload) =>
    requestJson('/auth/login', { method: 'POST', body: JSON.stringify(payload) }),

  getMe: () => requestJson('/auth/me'),

  getAllGarages: () => requestJson('/garages'),

  getNearbyGarages: (lat, lon, vehicleType, radiusKm = 25) => {
    const params = new URLSearchParams({
      lat: String(lat),
      lon: String(lon),
      radiusKm: String(radiusKm),
    });
    if (vehicleType) params.set('vehicleType', vehicleType);
    return requestJson(`/garages/nearby?${params.toString()}`);
  },

  createGarage: (payload) =>
    requestJson('/garages', { method: 'POST', body: JSON.stringify(payload) }),

  updateGarageLocation: (garageId, latitude, longitude) =>
    requestJson(`/garages/${garageId}/location`, {
      method: 'PATCH',
      body: JSON.stringify({ latitude, longitude }),
    }),

  getGarageMechanics: (garageId) => requestJson(`/garages/${garageId}/mechanics`),

  addMechanic: (garageId, payload) =>
    requestJson(`/garages/${garageId}/mechanics`, {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  getGarageRequests: (garageId) => requestJson(`/garages/${garageId}/requests`),

  updateMechanicLocation: (mechanicId, latitude, longitude) =>
    requestJson(`/mechanics/${mechanicId}/location`, {
      method: 'PATCH',
      body: JSON.stringify({ latitude, longitude }),
    }),

  deleteMechanic: (mechanicId) =>
    requestJson(`/mechanics/${mechanicId}`, {
      method: 'DELETE',
    }),

  createServiceRequest: (payload) =>
    requestJson('/requests', { method: 'POST', body: JSON.stringify(payload) }),

  getServiceRequest: (requestId) => requestJson(`/requests/${requestId}`),

  acceptServiceRequest: (requestId, mechanicId, estimatedArrivalMinutes) =>
    requestJson(`/requests/${requestId}/accept`, {
      method: 'POST',
      body: JSON.stringify({ mechanicId, estimatedArrivalMinutes }),
    }),

  updateServiceRequestStatus: (requestId, status) =>
    requestJson(`/requests/${requestId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    }),

  getAdminOverview: () => requestJson('/admin/overview'),

  setGarageAvailability: (garageId, available) =>
    requestJson(`/admin/garages/${garageId}/availability`, {
      method: 'PATCH',
      body: JSON.stringify({ available }),
    }),

  setMechanicAvailability: (mechanicId, available) =>
    requestJson(`/admin/mechanics/${mechanicId}/availability`, {
      method: 'PATCH',
      body: JSON.stringify({ available }),
    }),
};
