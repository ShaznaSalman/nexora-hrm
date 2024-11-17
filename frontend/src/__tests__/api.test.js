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

