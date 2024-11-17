import { describe, expect, it } from 'vitest';
import { formatBytes, formatValue, pretty } from '../format.js';

describe('format', () => {
  it('turns enum codes into readable text', () => {
    expect(pretty('ON_LEAVE')).toBe('On leave');
    expect(formatValue({ type: 'enum' }, 'IN_PROGRESS')).toBe('In progress');
  });

  it('formats money with two decimals and thousands separators', () => {
    expect(formatValue({ type: 'number' }, 1234.5)).toBe('1,234.50');
  });

