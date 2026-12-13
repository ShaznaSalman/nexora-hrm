import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import config from '../config.js';
import Kanban from '../components/Kanban.jsx';
import { api } from '../api.js';

vi.mock('../api.js', () => ({
  api: { list: vi.fn(), update: vi.fn() },
  errorMessage: vi.fn(async () => 'Could not save'),
}));

const entity = config.entities.find(e => e.board);

describe.skipIf(!entity)('Kanban board', () => {
  const { field, title } = entity?.board ?? {};
  const [first, second] = entity?.fields.find(f => f.name === field).values ?? [];
  const card = { id: 'c1', [field]: first, [title]: 'Big deal', amount: 100 };

  beforeEach(() => {
    api.list.mockReset();
    api.update.mockReset();
    api.list.mockResolvedValue({ content: [card] });
  });

  const renderBoard = () => render(<MemoryRouter><Kanban entity={entity} /></MemoryRouter>);
  const column = name => screen.getByRole('region', { name });
  const label = v => v.replace(/_/g, ' ').toLowerCase().replace(/^\w/, c => c.toUpperCase());

  it('puts each card in the column of its stage', async () => {
    renderBoard();
    expect(await within(column(label(first))).findByText('Big deal')).toBeInTheDocument();
    expect(within(column(label(second))).queryByText('Big deal')).not.toBeInTheDocument();
  });

  it('saves the new stage when a card is dropped on another column', async () => {
    api.update.mockResolvedValue({ ...card, [field]: second });
    renderBoard();
    const dragged = await screen.findByText('Big deal');
    const dataTransfer = { setData: vi.fn() };
    fireEvent.dragStart(dragged.closest('article'), { dataTransfer });
    fireEvent.drop(column(label(second)), { dataTransfer });
    await waitFor(() => expect(api.update).toHaveBeenCalledWith(entity.path, 'c1', expect.objectContaining({ [field]: second })));
    expect(await within(column(label(second))).findByText('Big deal')).toBeInTheDocument();
  });

  it('puts the card back and shows an error when saving fails', async () => {
    api.update.mockRejectedValue(new Error('409'));
    renderBoard();
    const dragged = await screen.findByText('Big deal');
    const dataTransfer = { setData: vi.fn() };
    fireEvent.dragStart(dragged.closest('article'), { dataTransfer });
    fireEvent.drop(column(label(second)), { dataTransfer });
    expect(await screen.findByText('Could not save')).toBeInTheDocument();
    expect(within(column(label(first))).getByText('Big deal')).toBeInTheDocument();
  });
});
