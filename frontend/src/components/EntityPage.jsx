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

