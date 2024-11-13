import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import config from '../config.js';
import EntityForm, { toPayload } from '../components/EntityForm.jsx';
import { api } from '../api.js';

vi.mock('../api.js', () => ({
  api: { list: vi.fn(), attachments: vi.fn(() => Promise.resolve([])) },
  errorMessage: vi.fn(async () => 'error'),
}));
vi.mock('../auth.jsx', () => ({ useAuth: () => ({ can: () => true }) }));

const withRef = config.entities.find(e => e.fields.some(f => f.type === 'ref'));
const refField = withRef.fields.find(f => f.type === 'ref');
const withNumber = config.entities.find(e => e.fields.some(f => f.type === 'number' || f.type === 'int'));
const numberField = withNumber.fields.find(f => f.type === 'number' || f.type === 'int');

describe('toPayload', () => {
  it('turns number inputs into numbers and empty inputs into null', () => {
    const out = toPayload(withNumber, { [numberField.name]: '12', [withNumber.title]: '' });
    expect(out[numberField.name]).toBe(12);
    expect(out[withNumber.title]).toBeNull();
  });
});

