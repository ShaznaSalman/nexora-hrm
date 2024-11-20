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

  it('shows a dash for empty values and Yes/No for booleans', () => {
    expect(formatValue({ type: 'string' }, null)).toBe('—');
    expect(formatValue({ type: 'string' }, '')).toBe('—');
    expect(formatValue({ type: 'boolean' }, false)).toBe('No');
    expect(formatValue({ type: 'boolean' }, true)).toBe('Yes');
  });

  it('formats file sizes', () => {
    expect(formatBytes(0)).toBe('0 B');
    expect(formatBytes(512)).toBe('512 B');
    expect(formatBytes(1536)).toBe('1.5 KB');
    expect(formatBytes(3 * 1024 * 1024)).toBe('3.0 MB');
  });
});
