import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import config, { auditEntity } from '../config.js';
import EntityPage from '../components/EntityPage.jsx';
import { api } from '../api.js';

const role = { current: 'STAFF' };
vi.mock('../auth.jsx', () => ({ useAuth: () => ({ can: roles => !roles || roles.includes(role.current) }) }));
vi.mock('../api.js', () => ({
  api: { list: vi.fn(), action: vi.fn(), download: vi.fn(), remove: vi.fn() },
  errorMessage: vi.fn(async () => 'error'),
}));

const entity = config.entities[0];
const row = { id: 'r1', [entity.title]: 'Alpha row' };

beforeEach(() => {
  role.current = 'STAFF';
  api.list.mockReset();
  api.list.mockResolvedValue({ content: [row], totalElements: 1, totalPages: 1 });
});

describe(`EntityPage (${entity.label})`, () => {
  it('shows the rows the API returns', async () => {
    render(<EntityPage entity={entity} />);
    expect(await screen.findByText('Alpha row')).toBeInTheDocument();
    expect(screen.getByText('1–1 of 1')).toBeInTheDocument();
  });

  it('hides Delete from staff and shows it to admins', async () => {
    const { unmount } = render(<EntityPage entity={entity} />);
    await screen.findByText('Alpha row');
    expect(screen.queryByRole('button', { name: 'Delete' })).not.toBeInTheDocument();
    unmount();

    role.current = 'ADMIN';
    render(<EntityPage entity={entity} />);
    expect(await screen.findByRole('button', { name: 'Delete' })).toBeInTheDocument();
  });

  it('asks the API for a sorted page when a column header is clicked', async () => {
    render(<EntityPage entity={entity} />);
    await screen.findByText('Alpha row');
    const first = entity.fields.find(f => f.type !== 'text' && f.type !== 'password');
    fireEvent.click(screen.getByRole('columnheader', { name: new RegExp(first.label) }));
    await waitFor(() => expect(api.list).toHaveBeenLastCalledWith(entity.path,
      expect.objectContaining({ sort: first.type === 'ref' ? first.displayField : first.name, dir: 'asc', page: 0 })));
  });

  it('sends the search text to the API', async () => {
    render(<EntityPage entity={entity} />);
    await screen.findByText('Alpha row');
    fireEvent.change(screen.getByPlaceholderText('Search…'), { target: { value: 'alp' } });
    await waitFor(() => expect(api.list).toHaveBeenLastCalledWith(entity.path, expect.objectContaining({ q: 'alp' })));
  });

  it('shows the audit log read-only', async () => {
    role.current = 'ADMIN';
    api.list.mockResolvedValue({ content: [{ id: 'a1', user: 'alice', action: 'UPDATE', summary: 'status: A -> B' }], totalElements: 1, totalPages: 1 });
    render(<EntityPage entity={auditEntity} />);
    expect(await screen.findByText('alice')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /New/ })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Edit' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Delete' })).not.toBeInTheDocument();
  });
});
