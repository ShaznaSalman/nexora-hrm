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

