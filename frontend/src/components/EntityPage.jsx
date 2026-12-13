import { useCallback, useEffect, useState } from 'react';
import { api, errorMessage } from '../api.js';
import { useAuth } from '../auth.jsx';
import { formatValue } from '../format.js';
import { Link } from 'react-router-dom';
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
          {entity.board && <Link className="btn" to={`/${entity.path}/board`}>▦ Board</Link>}
          {(entity.pageActions || []).filter(a => can(a.roles)).map(a => (
            <button key={a.path} className="btn" onClick={() => runPageAction(a)}>{a.label}</button>
          ))}
          {!entity.adminOnly && !readOnly && (
            <button className="btn" onClick={() => download(`/${entity.path}/export.csv`, `${entity.key}.csv`, query ? { q: query } : undefined)}>⬇ CSV</button>
          )}
          {!readOnly && <button className="btn primary" onClick={() => setEditing({})}>+ New {entity.singular}</button>}
        </div>
      </header>

      {error && <div className="alert" onClick={() => setError('')}>{error}</div>}
      {notice && !error && <div className="notice" onClick={() => setNotice('')}>{notice}</div>}

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              {columns.map(c => {
                const active = sort.field === sortKey(c);
                return (
                  <th key={c.name} className={`${entity.noSort ? '' : 'sortable'} ${isNum(c) ? 'num' : ''}`} onClick={() => toggleSort(c)}>
                    {c.label} <span className="sort-ind">{active ? (sort.dir === 'asc' ? '▲' : '▼') : ''}</span>
                  </th>
                );
              })}
              <th />
            </tr>
          </thead>
          <tbody>
            {loading && data.content.length === 0 && <tr><td colSpan={columns.length + 1} className="muted">Loading…</td></tr>}
            {!loading && data.content.length === 0 && <tr><td colSpan={columns.length + 1} className="muted">No records found.</td></tr>}
            {data.content.map(row => (
              <tr key={row.id} onDoubleClick={() => !readOnly && setEditing(row)}>
                {columns.map(c => (
                  <td key={c.name} className={isNum(c) ? 'num' : ''}>
                    {c.type === 'enum' && row[c.name]
                      ? <span className={`badge ${ENUM_TONES[c.values.indexOf(row[c.name]) % ENUM_TONES.length]}`}>{formatValue(c, row[c.name])}</span>
                      : c.type === 'ref' ? (row[c.displayField] || '—') : formatValue(c, row[c.name])}
                  </td>
                ))}
                <td className="row-actions">
                  {visibleActions(row).map(a => (
                    <button key={a.path} className="btn small accent" onClick={() => runAction(a, row)}>{a.label}</button>
                  ))}
                  {entity.pdf && (
                    <button className="btn small" onClick={() => download(`/${entity.path}/${row.id}/${entity.pdf.path}`, `${row[entity.title] || entity.key}.pdf`)}>{entity.pdf.label}</button>
                  )}
                  {!readOnly && <button className="btn small" onClick={() => setEditing(row)}>Edit</button>}
                  {canDelete && <button className="btn small danger" onClick={() => remove(row)}>Delete</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="pager">
        <span className="muted">{from}–{to} of {data.totalElements}</span>
        <label className="muted">
          Rows
          <select value={size} onChange={e => setSize(Number(e.target.value))}>
            {PAGE_SIZES.map(s => <option key={s} value={s}>{s}</option>)}
          </select>
        </label>
        <button className="btn small" disabled={page === 0} onClick={() => setPage(0)}>«</button>
        <button className="btn small" disabled={page === 0} onClick={() => setPage(p => p - 1)}>‹ Prev</button>
        <span>Page {data.totalPages === 0 ? 0 : page + 1} of {data.totalPages}</span>
        <button className="btn small" disabled={page + 1 >= data.totalPages} onClick={() => setPage(p => p + 1)}>Next ›</button>
        <button className="btn small" disabled={page + 1 >= data.totalPages} onClick={() => setPage(data.totalPages - 1)}>»</button>
      </div>

      {editing && <EntityForm entity={entity} initial={editing} onSave={save} onClose={() => setEditing(null)} />}
    </>
  );
}
