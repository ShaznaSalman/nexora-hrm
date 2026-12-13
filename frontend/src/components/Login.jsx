import { useEffect, useState } from 'react';
import config from '../config.js';
import { api, errorMessage } from '../api.js';
import { useAuth } from '../auth.jsx';

const DEMO = [['admin', 'admin123'], ['manager', 'manager123'], ['staff', 'staff123']];

export default function Login() {
  const { login, loginDemo } = useAuth();
  const [demoEnabled, setDemoEnabled] = useState(false);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    api.authConfig().then(c => setDemoEnabled(!!c?.demoLogin)).catch(() => {});
  }, []);

  async function tryDemo() {
    setBusy(true);
    setError('');
    try {
      await loginDemo();
    } catch (err) {
      setError(await errorMessage(err));
      setBusy(false);
    }
  }

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      await login(username, password);
    } catch (err) {
      setError(await errorMessage(err));
      setBusy(false);
    }
  }

  return (
    <div className="login-page">
      <form className="login-card" onSubmit={submit}>
        <div className="brand-mark big">{config.name.split(' ')[1]}</div>
        <h1>{config.name}</h1>
        <p className="muted">{config.title}</p>
        {error && <div className="alert">{error}</div>}
        <label className="field">Username<input autoFocus value={username} onChange={e => setUsername(e.target.value)} required /></label>
        <label className="field">Password<input type="password" value={password} onChange={e => setPassword(e.target.value)} required /></label>
        <button className="btn primary block" disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button>
        {demoEnabled && (
          <button type="button" className="btn block demo-btn" disabled={busy} onClick={tryDemo}>
            ▶ Try the demo <small>(signs in as a manager, no password)</small>
          </button>
        )}
        {import.meta.env.DEV && <div className="demo-accounts">
          <span>Demo accounts:</span>
          {DEMO.map(([u, p]) => (
            <button type="button" key={u} className="link" onClick={() => { setUsername(u); setPassword(p); }}>{u}</button>
          ))}
        </div>}
      </form>
    </div>
  );
}
