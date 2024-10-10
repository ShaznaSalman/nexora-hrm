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

