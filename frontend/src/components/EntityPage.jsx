import { useCallback, useEffect, useState } from 'react';
import { api, errorMessage } from '../api.js';
import { useAuth } from '../auth.jsx';
import { formatValue } from '../format.js';
import EntityForm from './EntityForm.jsx';

const ENUM_TONES = ['tone-a', 'tone-b', 'tone-c', 'tone-d', 'tone-e', 'tone-f'];
const PAGE_SIZES = [10, 20, 50, 100];
const isNum = f => f.type === 'number' || f.type === 'int';
const sortKey = f => (f.type === 'ref' ? f.displayField : f.name);

