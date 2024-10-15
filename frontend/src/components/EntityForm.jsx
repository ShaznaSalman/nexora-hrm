import { useEffect, useState } from 'react';
import { api, errorMessage } from '../api.js';
import { pretty } from '../format.js';
import Attachments from './Attachments.jsx';

function blank(entity) {
  return Object.fromEntries(entity.fields.map(f => [f.name, f.type === 'boolean' ? false : f.type === 'enum' ? f.values[0] : '']));
}

