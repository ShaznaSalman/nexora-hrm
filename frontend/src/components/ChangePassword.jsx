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

