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

export const api = {
  login: (username, password) => http.post('/auth/login', { username, password }).then(r => r.data),
  authConfig: () => http.get('/auth/config').then(r => r.data),
  demoLogin: () => http.post('/auth/demo').then(r => r.data),
  changePassword: (currentPassword, newPassword) => http.post('/auth/password', { currentPassword, newPassword }).then(r => r.data),
  attachments: (collection, recordId) => http.get('/attachments', { params: { collection, recordId } }).then(r => r.data),
  uploadAttachment(collection, recordId, file) {
    const form = new FormData();
    form.append('collection', collection);
    form.append('recordId', recordId);
    form.append('file', file);
    return http.post('/attachments', form).then(r => r.data);
  },
  removeAttachment: id => http.delete(`/attachments/${id}`),
  dashboard: () => http.get('/dashboard').then(r => r.data),
  list: (path, params = {}) => http.get(`/${path}`, { params }).then(r => r.data),
  create: (path, body) => http.post(`/${path}`, body).then(r => r.data),
  update: (path, id, body) => http.put(`/${path}/${id}`, body).then(r => r.data),
  remove: (path, id) => http.delete(`/${path}/${id}`),
  action: (url, params) => http.post(url, null, { params }).then(r => r.data),
  async download(url, filename, params) {
    const r = await http.get(url, { params, responseType: 'blob' });
    const href = URL.createObjectURL(r.data);
    const a = Object.assign(document.createElement('a'), { href, download: filename });
    a.click();
    URL.revokeObjectURL(href);
  },
};

const readText = blob => (typeof blob.text === 'function' ? blob.text() : new Promise((resolve, reject) => {
  const reader = new FileReader();
  reader.onload = () => resolve(reader.result);
  reader.onerror = () => reject(reader.error);
  reader.readAsText(blob);
}));

export async function errorMessage(err) {
  let data = err?.response?.data;
  if (data instanceof Blob) {
    try { data = JSON.parse(await readText(data)); } catch { data = null; }
  }
  if (err?.response?.status === 403) return data?.message || 'Your role is not allowed to do that.';
  if (data?.errors) return Object.entries(data.errors).map(([f, m]) => `${f}: ${m}`).join(' · ');
  return data?.message || err?.message || 'Request failed';
}
