import { useEffect, useState } from 'react';
import { api, errorMessage } from '../api.js';
import { pretty } from '../format.js';
import Attachments from './Attachments.jsx';

function blank(entity) {
  return Object.fromEntries(entity.fields.map(f => [f.name, f.type === 'boolean' ? false : f.type === 'enum' ? f.values[0] : '']));
}

export function toPayload(entity, values) {
  const out = { ...values };
  for (const f of entity.fields) {
    const v = out[f.name];
    if (f.type === 'number' || f.type === 'int') out[f.name] = v === '' || v === null || v === undefined ? null : Number(v);
    else if (v === '') out[f.name] = null;
  }
  return out;
}

/** Loads the options for every link field (e.g. the customer list for a sales order). */
function useRefOptions(entity) {
  const [options, setOptions] = useState({});
  useEffect(() => {
    entity.fields.filter(f => f.type === 'ref').forEach(f => {
      api.list(f.refPath, { size: 1000, sort: f.refDisplay[0], dir: 'asc' })
        .then(r => setOptions(o => ({ ...o, [f.name]: r.content.map(x => ({ id: x.id, label: f.refDisplay.map(k => x[k]).filter(Boolean).join(' ') })) })))
        .catch(() => setOptions(o => ({ ...o, [f.name]: [] })));
    });
  }, [entity]);
  return options;
}

export default function EntityForm({ entity, initial, onSave, onClose }) {
  const [values, setValues] = useState({ ...blank(entity), ...initial, ...(entity.adminOnly ? { password: '' } : {}) });
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const refOptions = useRefOptions(entity);
  const isNew = !initial.id;
  const set = (name, v) => setValues(s => ({ ...s, [name]: v }));

  async function submit(e) {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      await onSave(toPayload(entity, values));
    } catch (err) {
      setError(await errorMessage(err));
      setSaving(false);
    }
  }

  function input(f) {
    const v = values[f.name] ?? '';
    switch (f.type) {
      case 'enum':
        return <select value={v} onChange={e => set(f.name, e.target.value)}>{f.values.map(x => <option key={x} value={x}>{pretty(x)}</option>)}</select>;
      case 'ref':
        return (
          <select value={v} required={f.required} onChange={e => set(f.name, e.target.value)}>
            <option value="">{refOptions[f.name] ? '— Select —' : 'Loading…'}</option>
            {(refOptions[f.name] || []).map(o => <option key={o.id} value={o.id}>{o.label}</option>)}
          </select>
        );
      case 'text':
        return <textarea rows={3} value={v} onChange={e => set(f.name, e.target.value)} />;
      case 'boolean':
        return <input type="checkbox" checked={!!values[f.name]} onChange={e => set(f.name, e.target.checked)} />;
      case 'password':
        return <input type="password" autoComplete="new-password" minLength={6} required={isNew} placeholder={isNew ? '' : 'Leave blank to keep current'} value={v} onChange={e => set(f.name, e.target.value)} />;
      default:
        return (
          <input
            type={f.type === 'number' || f.type === 'int' ? 'number' : f.type === 'date' ? 'date' : f.type === 'email' ? 'email' : 'text'}
            step={f.type === 'number' ? '0.01' : f.type === 'int' ? '1' : undefined}
            min={f.min} max={f.max}
            required={f.required}
            disabled={f.readOnly}
            value={v}
            onChange={e => set(f.name, e.target.value)}
          />
        );
    }
  }

  return (
    <div className="modal-backdrop" onMouseDown={onClose}>
      <form className="modal" onSubmit={submit} onMouseDown={e => e.stopPropagation()}>
        <h2>{isNew ? 'New' : 'Edit'} {entity.singular}</h2>
        {error && <div className="alert">{error}</div>}
        <div className="form-grid">
          {entity.fields.map(f => (
            <label key={f.name} className={f.type === 'text' ? 'wide' : f.type === 'boolean' ? 'check' : ''}>
              <span>{f.label}{f.required && ' *'}{f.readOnly && ' (auto)'}</span>
              {input(f)}
            </label>
          ))}
        </div>
        {!isNew && !entity.adminOnly && <Attachments collection={entity.key} recordId={initial.id} />}
        <div className="modal-actions">
          <button type="button" className="btn" onClick={onClose}>Cancel</button>
          <button type="submit" className="btn primary" disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
        </div>
      </form>
    </div>
  );
}
