import { useCallback, useEffect, useRef, useState } from 'react';
import { api, errorMessage } from '../api.js';
import { useAuth } from '../auth.jsx';
import { formatBytes } from '../format.js';

const ACCEPT = '.pdf,.png,.jpg,.jpeg,.gif,.webp,.txt,.csv,.doc,.docx,.xls,.xlsx';
const MAX_BYTES = 10 * 1024 * 1024;

/** Files attached to one record (receipts, contracts, CVs). */
export default function Attachments({ collection, recordId }) {
  const { can } = useAuth();
  const [files, setFiles] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const input = useRef(null);

  const load = useCallback(() => {
    api.attachments(collection, recordId)
      .then(setFiles)
      .catch(async e => { setFiles([]); setError(await errorMessage(e)); });
  }, [collection, recordId]);

  useEffect(load, [load]);

  async function upload(e) {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    if (file.size > MAX_BYTES) return setError('Files can be at most 10 MB.');
    setBusy(true);
    setError('');
    try {
      await api.uploadAttachment(collection, recordId, file);
      load();
    } catch (err) {
      setError(await errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

