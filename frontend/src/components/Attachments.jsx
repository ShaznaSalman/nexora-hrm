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

