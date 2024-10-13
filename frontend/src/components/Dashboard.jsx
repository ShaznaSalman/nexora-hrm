import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import config from '../config.js';
import { api, errorMessage } from '../api.js';
import { formatTotal, pretty } from '../format.js';

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.dashboard().then(setData).catch(async e => setError(await errorMessage(e)));
  }, []);

  async function download(r) {
    try {
      await api.download(r.url, r.file);
    } catch (e) {
      setError(await errorMessage(e));
    }
  }

  if (error) return <div className="alert">Could not load the dashboard: {error}. Is the backend running?</div>;
  if (!data) return <p className="muted">Loading dashboard…</p>;

