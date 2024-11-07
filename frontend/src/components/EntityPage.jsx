import { useCallback, useEffect, useState } from 'react';
import { api, errorMessage } from '../api.js';
import { useAuth } from '../auth.jsx';
import { formatValue } from '../format.js';
import EntityForm from './EntityForm.jsx';

const ENUM_TONES = ['tone-a', 'tone-b', 'tone-c', 'tone-d', 'tone-e', 'tone-f'];
const PAGE_SIZES = [10, 20, 50, 100];
const isNum = f => f.type === 'number' || f.type === 'int';
const sortKey = f => (f.type === 'ref' ? f.displayField : f.name);

export default function EntityPage({ entity }) {
  const { can } = useAuth();
  const [data, setData] = useState({ content: [], totalElements: 0, totalPages: 0 });
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [sort, setSort] = useState({ field: null, dir: 'asc' });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [editing, setEditing] = useState(null); // null = closed, {} = new, row = edit
  const columns = entity.fields.filter(f => f.type !== 'password' && (f.type !== 'text' || entity.readOnly)).slice(0, 7);
  const readOnly = !!entity.readOnly;
  const canDelete = can(['ADMIN']) && !readOnly;

  const fail = async e => setError(await errorMessage(e));

  const load = useCallback(() => {
    setLoading(true);
    const params = { page, size, ...(query ? { q: query } : {}), ...(sort.field ? { sort: sort.field, dir: sort.dir } : {}) };
    api.list(entity.path, params)
      .then(r => { setData(r); setError(''); })
      .catch(fail)
      .finally(() => setLoading(false));
  }, [entity.path, query, page, size, sort]);

  useEffect(() => {
    const t = setTimeout(load, 200);
    return () => clearTimeout(t);
  }, [load]);

  useEffect(() => setPage(0), [query, size]);

  function toggleSort(field) {
    if (entity.noSort) return;
    const key = sortKey(field);
    setSort(s => (s.field === key ? { field: key, dir: s.dir === 'asc' ? 'desc' : 'asc' } : { field: key, dir: 'asc' }));
  }

  async function save(values) {
    if (values.id) await api.update(entity.path, values.id, values);
    else await api.create(entity.path, values);
    setEditing(null);
    setNotice(`${entity.singular} saved.`);
    load();
  }

  async function remove(row) {
    if (!window.confirm(`Delete this ${entity.singular.toLowerCase()}? This cannot be undone.`)) return;
    try {
      await api.remove(entity.path, row.id);
      setNotice(`${entity.singular} deleted.`);
      load();
    } catch (e) {
      fail(e);
    }
  }

  async function runAction(action, row) {
    if (action.confirm && !window.confirm(action.confirm)) return;
    try {
      const r = await api.action(`/${entity.path}/${row.id}/${action.path}`);
      setNotice(r?.message || `${action.label}: done.`);
      setError('');
      load();
    } catch (e) {
      fail(e);
    }
  }

  async function runPageAction(action) {
    const value = action.param ? window.prompt(action.prompt) : null;
    if (action.param && !value) return;
    try {
      const r = await api.action(`/${entity.path}/${action.path}`, action.param ? { [action.param]: value.trim() } : undefined);
      setNotice(r?.message || `${action.label}: done.`);
      setError('');
      load();
    } catch (e) {
      fail(e);
    }
  }

  async function download(url, filename, params) {
    try {
      await api.download(url, filename, params);
    } catch (e) {
      fail(e);
    }
  }

  const visibleActions = row => (entity.actions || []).filter(a =>
    can(a.roles) && (!a.showWhen || a.showWhen.values.includes(row[a.showWhen.field])));
  const from = data.totalElements === 0 ? 0 : page * size + 1;
  const to = Math.min((page + 1) * size, data.totalElements);

  return (
    <>
      <header className="page-head">
        <div>
          <h1>{entity.label}</h1>
          <p className="muted">{entity.group} · {data.totalElements} record{data.totalElements === 1 ? '' : 's'}</p>
        </div>
        <div className="actions">
          <input className="search" placeholder="Search…" value={query} onChange={e => setQuery(e.target.value)} />
          {(entity.pageActions || []).filter(a => can(a.roles)).map(a => (
            <button key={a.path} className="btn" onClick={() => runPageAction(a)}>{a.label}</button>
          ))}
          {!entity.adminOnly && !readOnly && (
            <button className="btn" onClick={() => download(`/${entity.path}/export.csv`, `${entity.key}.csv`, query ? { q: query } : undefined)}>⬇ CSV</button>
          )}
          {!readOnly && <button className="btn primary" onClick={() => setEditing({})}>+ New {entity.singular}</button>}
        </div>
      </header>

