import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import config from '../config.js';
import { api, errorMessage } from '../api.js';
import { formatTotal, pretty } from '../format.js';
import Chart from './Charts.jsx';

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

  return (
    <>
      <header className="page-head">
        <div>
          <h1>Dashboard</h1>
          <p className="muted">Overview of every module · data store: <b>{data.dataStore}</b></p>
        </div>
        <div className="actions">
          {config.reports.map(r => <button key={r.url} className="btn" onClick={() => download(r)}>⬇ {r.label}</button>)}
        </div>
      </header>

      <section className="kpis">
        {config.entities.map(e => {
          const s = data.collections[e.key] || {};
          const sumLabel = e.fields.find(f => f.name === e.sumField)?.label;
          return (
            <Link key={e.key} to={`/${e.path}`} className="kpi">
              <span>{e.label}</span>
              <strong>{s.count ?? 0}</strong>
              {e.sumField && <small>{sumLabel}: {formatTotal(s.total)}</small>}
            </Link>
          );
        })}
      </section>

      <section className="breakdowns charts">
        {(data.charts || []).map(c => <Chart key={c.title} chart={c} />)}
      </section>

      <section className="breakdowns">
        {config.entities.filter(e => e.statusField).map(e => {
          const s = data.collections[e.key] || {};
          const entries = Object.entries(s.breakdown || {});
          const max = Math.max(1, ...entries.map(([, n]) => n));
          const label = e.fields.find(f => f.name === e.statusField)?.label;
          return (
            <div key={e.key} className="card">
              <h3>{e.label} by {label?.toLowerCase()}</h3>
              {entries.length === 0 && <p className="muted">No records yet.</p>}
              {entries.map(([k, n]) => (
                <div key={k} className="bar-row">
                  <span>{pretty(k)}</span>
                  <div className="bar"><div style={{ width: `${(n / max) * 100}%` }} /></div>
                  <b>{n}</b>
                </div>
              ))}
            </div>
          );
        })}
      </section>
    </>
  );
}
