import axios from 'axios';

const TOKEN_KEY = 'token';
const http = axios.create({ baseURL: '/api' });
let onUnauthorized = () => {};

http.interceptors.request.use(cfg => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) cfg.headers.Authorization = `Bearer ${token}`;
  return cfg;
});

