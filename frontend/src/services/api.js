const API_BASE = '/api';

export const authStorage = {
  getToken: () => localStorage.getItem('bloodlink_token'),
  setToken: (token) => localStorage.setItem('bloodlink_token', token),
  clearToken: () => localStorage.removeItem('bloodlink_token'),
};

async function request(endpoint, options = {}) {
  const token = authStorage.getToken();
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {}),
  };

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE}${endpoint}`, {
    ...options,
    headers,
  });

  const contentType = response.headers.get('content-type') || '';
  const isJson = contentType.includes('application/json');
  const data = isJson ? await response.json() : null;

  if (!response.ok) {
    let errorMessage = 'Request failed';
    if (data && data.message) {
      errorMessage = data.message;
    } else if (data && data.errors) {
      errorMessage = Object.values(data.errors).join(', ');
    } else if (response.statusText) {
      errorMessage = `${response.status}: ${response.statusText}`;
    }
    const error = new Error(errorMessage);
    error.status = response.status;
    error.data = data;
    throw error;
  }

  return data;
}

export const api = {
  // Health probe
  getHealth: () => request('/health'),

  // Auth endpoints
  register: (payload) => request('/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload),
  }),

  login: (payload) => request('/auth/login', {
    method: 'POST',
    body: JSON.stringify(payload),
  }),

  logout: () => request('/auth/logout', {
    method: 'POST',
  }),

  getMe: () => request('/auth/me'),

  // Donor Profile endpoints
  getDonorProfile: async () => {
    try {
      return await request('/donor-profile/me');
    } catch (err) {
      if (err.status === 404) {
        return null; // No profile exists yet
      }
      throw err;
    }
  },

  createDonorProfile: (payload) => request('/donor-profile', {
    method: 'POST',
    body: JSON.stringify(payload),
  }),

  updateDonorProfile: (payload) => request('/donor-profile', {
    method: 'PUT',
    body: JSON.stringify(payload),
  }),

  updateAvailability: (payload) => request('/donor-profile/availability', {
    method: 'PATCH',
    body: JSON.stringify(payload),
  }),
};
