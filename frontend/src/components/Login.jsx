import { useState } from 'react';
import config from '../config.js';
import { errorMessage } from '../api.js';
import { useAuth } from '../auth.jsx';

const DEMO = [['admin', 'admin123'], ['manager', 'manager123'], ['staff', 'staff123']];

export default function Login() {
  const { login } = useAuth();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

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

