import { describe, expect, it } from 'vitest';
import { errorMessage } from '../api.js';

describe('errorMessage', () => {
  it('lists validation errors by field', async () => {
    const err = { response: { status: 400, data: { message: 'Validation failed', errors: { name: 'is required', email: 'is invalid' } } } };
    expect(await errorMessage(err)).toBe('name: is required · email: is invalid');
  });

  it('uses the server message for business-rule conflicts', async () => {
    expect(await errorMessage({ response: { status: 409, data: { message: 'Not enough stock' } } })).toBe('Not enough stock');
  });

  it('reads JSON error bodies from failed file downloads', async () => {
    const blob = new Blob([JSON.stringify({ message: 'Invoice not found' })], { type: 'application/json' });
    expect(await errorMessage({ response: { status: 404, data: blob } })).toBe('Invoice not found');
  });

  it('explains forbidden actions', async () => {
    expect(await errorMessage({ response: { status: 403, data: '' } })).toBe('Your role is not allowed to do that.');
  });

  it('falls back to the network error text', async () => {
    expect(await errorMessage({ message: 'Network Error' })).toBe('Network Error');
  });
});
