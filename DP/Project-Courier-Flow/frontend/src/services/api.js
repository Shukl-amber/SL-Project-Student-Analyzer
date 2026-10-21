const API_BASE_URL = '/api';

export const getStoredUser = () => {
  try {
    const raw = localStorage.getItem('courierflow_user');
    return raw ? JSON.parse(raw) : null;
  } catch (e) {
    return null;
  }
};

export const setStoredUser = (user) => {
  if (user) {
    localStorage.setItem('courierflow_user', JSON.stringify(user));
  } else {
    localStorage.removeItem('courierflow_user');
  }
};

export async function request(endpoint, options = {}) {
  const user = getStoredUser();
  const headers = {
    'Content-Type': 'application/json',
    ...(user && {
      'X-User-Id': String(user.userId || user.id),
      'X-User-Email': user.email,
      'X-User-Role': user.role,
    }),
    ...options.headers,
  };

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  const contentType = response.headers.get('content-type');
  let data = null;
  if (contentType && contentType.includes('application/json')) {
    data = await response.json();
  } else {
    data = await response.text();
  }

  if (!response.ok) {
    const errMsg = (data && data.error) || response.statusText || 'Request failed';
    const err = new Error(errMsg);
    err.status = response.status;
    err.data = data;
    throw err;
  }

  return data;
}
