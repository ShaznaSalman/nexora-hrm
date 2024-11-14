import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import Login from '../components/Login.jsx';
import ChangePassword from '../components/ChangePassword.jsx';

const auth = { login: vi.fn(), changePassword: vi.fn(), logout: vi.fn() };
vi.mock('../auth.jsx', () => ({ useAuth: () => auth }));
vi.mock('../api.js', () => ({ errorMessage: vi.fn(async () => 'Invalid username or password') }));

