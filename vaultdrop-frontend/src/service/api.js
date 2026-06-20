import axios from 'axios'
const api = axios.create({
  baseURL: 'http://localhost:8090/api',
  headers: { 'Content-Type': 'application/json' }
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const login = async (username, password) => {
  try {
    const res = await api.post("/auth/login", { username, password });
    if (res.data.accessToken) {
      localStorage.setItem('token', res.data.accessToken);
      localStorage.setItem('username', res.data.username);
      localStorage.setItem('refreshToken', res.data.refreshToken);
    }
    return res.data;

  } catch (error) {
    console.error('Login error:', error);
    throw error;
  }
}

export const register = async (username, email, password) => {
  try {
    const res = await api.post("/auth/register", { username, email, password });
    return res.data;
  } catch (error) {
    console.error('Registration error:', error);
    throw error;
  }
}

export const logout = () => {
  localStorage.clear();
  window.location.href = '/login';
}

export const createSecret = async (content, expiryHours) => {
  try {
    const res = await api.post('/secrets', { content, expiryHours });
    return res.data;

  } catch (error){
    console.error('Failed to create secret:', error);
    throw error;

  }
}

export const viewSecret = async (key) => {
  try {
    const res = await api.get(`/secrets/${key}`);
    return res.data.content;
  } catch (error) {
    console.error('secret already viewed or invalid secret');
    throw error;
  }
}
