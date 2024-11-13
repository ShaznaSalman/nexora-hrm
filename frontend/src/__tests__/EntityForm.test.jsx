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

describe('EntityForm', () => {
  it(`offers linked ${refField.label.toLowerCase()} records in a dropdown`, async () => {
    const linked = Object.fromEntries(refField.refDisplay.map((k, i) => [k, `Linked${i}`]));
    api.list.mockResolvedValue({ content: [{ id: 'x1', ...linked }] });
    render(<EntityForm entity={withRef} initial={{}} onSave={vi.fn()} onClose={vi.fn()} />);
    const label = refField.refDisplay.map((_, i) => `Linked${i}`).join(' ');
    expect(await screen.findByRole('option', { name: label })).toHaveValue('x1');
    expect(api.list).toHaveBeenCalledWith(refField.refPath, expect.objectContaining({ size: 1000 }));
  });

  it('shows attachments only for records that already exist', async () => {
    api.list.mockResolvedValue({ content: [] });
    const { unmount } = render(<EntityForm entity={withRef} initial={{}} onSave={vi.fn()} onClose={vi.fn()} />);
    expect(screen.queryByText('Attachments')).not.toBeInTheDocument();
    unmount();
    render(<EntityForm entity={withRef} initial={{ id: 'r1' }} onSave={vi.fn()} onClose={vi.fn()} />);
    expect(await screen.findByText('Attachments')).toBeInTheDocument();
    expect(api.attachments).toHaveBeenCalledWith(withRef.key, 'r1');
  });
});
