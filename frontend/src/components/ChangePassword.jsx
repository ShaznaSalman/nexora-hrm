import { useState } from 'react';
import { errorMessage } from '../api.js';
import { useAuth } from '../auth.jsx';

const MIN = 8;

/** Used both as the forced first-sign-in screen and as a modal from the sidebar. */
export default function ChangePassword({ forced = false, onClose }) {
  const { changePassword, logout } = useAuth();
  const [current, setCurrent] = useState('');
  const [next, setNext] = useState('');
  const [confirm, setConfirm] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    if (next.length < MIN) return setError(`The new password must be at least ${MIN} characters.`);
    if (next !== confirm) return setError('The new passwords do not match.');
    setBusy(true);
    setError('');
    try {
      await changePassword(current, next);
      onClose?.();
    } catch (err) {
      setError(await errorMessage(err));
      setBusy(false);
    }
  }

  const form = (
    <form className={forced ? 'login-card' : 'modal narrow'} onSubmit={submit} onMouseDown={e => e.stopPropagation()}>
      <h2>{forced ? 'Choose a new password' : 'Change password'}</h2>
      {forced && <p className="muted">For security, please replace the password you were given before continuing.</p>}
      {error && <div className="alert" role="alert">{error}</div>}
      <label className="field">Current password<input type="password" autoComplete="current-password" value={current} onChange={e => setCurrent(e.target.value)} required /></label>
      <label className="field">New password<input type="password" autoComplete="new-password" value={next} onChange={e => setNext(e.target.value)} required /></label>
      <label className="field">Confirm new password<input type="password" autoComplete="new-password" value={confirm} onChange={e => setConfirm(e.target.value)} required /></label>
      <div className="modal-actions">
        {forced
          ? <button type="button" className="btn" onClick={logout}>Sign out</button>
          : <button type="button" className="btn" onClick={onClose}>Cancel</button>}
        <button className="btn primary" disabled={busy}>{busy ? 'Saving…' : 'Save password'}</button>
      </div>
    </form>
  );

  return forced
    ? <div className="login-page">{form}</div>
    : <div className="modal-backdrop" onMouseDown={onClose}>{form}</div>;
}
