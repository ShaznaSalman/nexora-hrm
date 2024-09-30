import axios from 'axios';

const TOKEN_KEY = 'token';
const http = axios.create({ baseURL: '/api' });
let onUnauthorized = () => {};

http.interceptors.request.use(cfg => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) cfg.headers.Authorization = `Bearer ${token}`;
  return cfg;
});

http.interceptors.response.use(
  r => r,
  err => {
    if (err.response?.status === 401 && !err.config?.url?.endsWith('/auth/login')) onUnauthorized();
    return Promise.reject(err);
  }
);

export const setToken = t => (t ? localStorage.setItem(TOKEN_KEY, t) : localStorage.removeItem(TOKEN_KEY));
export const setUnauthorizedHandler = fn => { onUnauthorized = fn; };

