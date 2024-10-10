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

  async function remove(f) {
    if (!window.confirm(`Remove ${f.fileName}?`)) return;
    try {
      await api.removeAttachment(f.id);
      load();
    } catch (err) {
      setError(await errorMessage(err));
    }
  }

  return (
    <section className="attachments">
      <div className="attachments-head">
        <h3>Attachments</h3>
        <button type="button" className="btn small" disabled={busy} onClick={() => input.current?.click()}>
          {busy ? 'Uploading…' : '+ Attach file'}
        </button>
        <input ref={input} type="file" accept={ACCEPT} hidden onChange={upload} data-testid="attachment-input" />
      </div>
      {error && <div className="alert" role="alert">{error}</div>}
      {files === null && <p className="muted">Loading…</p>}
      {files?.length === 0 && <p className="muted">No files yet. PDF, images, Office documents, CSV or text, up to 10 MB.</p>}
      <ul>
        {files?.map(f => (
          <li key={f.id}>
            <button type="button" className="link" onClick={() => api.download(`/attachments/${f.id}/download`, f.fileName).catch(async e => setError(await errorMessage(e)))}>
              {f.fileName}
            </button>
            <span className="muted">{formatBytes(f.size)} · {f.uploadedBy} · {new Date(f.createdAt).toLocaleDateString()}</span>
            {can(['ADMIN']) && <button type="button" className="btn small danger" onClick={() => remove(f)}>Remove</button>}
          </li>
        ))}
      </ul>
    </section>
  );
}
