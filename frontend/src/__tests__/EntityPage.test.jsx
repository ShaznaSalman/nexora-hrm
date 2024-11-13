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

