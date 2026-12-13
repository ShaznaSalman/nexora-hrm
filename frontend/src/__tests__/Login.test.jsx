import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import Login from '../components/Login.jsx';
import ChangePassword from '../components/ChangePassword.jsx';

const auth = { login: vi.fn(), loginDemo: vi.fn(), changePassword: vi.fn(), logout: vi.fn() };
const demo = { enabled: false };
vi.mock('../auth.jsx', () => ({ useAuth: () => auth }));
vi.mock('../api.js', () => ({
  errorMessage: vi.fn(async () => 'Invalid username or password'),
  api: { authConfig: vi.fn(() => Promise.resolve({ demoLogin: demo.enabled })) },
}));

describe('Login', () => {
  it('signs in with what the user typed', async () => {
    auth.login.mockResolvedValue();
    render(<Login />);
    fireEvent.change(screen.getByLabelText('Username'), { target: { value: 'manager' } });
    fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'secret-pass' } });
    fireEvent.click(screen.getByRole('button', { name: 'Sign in' }));
    await waitFor(() => expect(auth.login).toHaveBeenCalledWith('manager', 'secret-pass'));
  });

  it('shows the error when sign-in fails', async () => {
    auth.login.mockRejectedValue(new Error('401'));
    render(<Login />);
    fireEvent.change(screen.getByLabelText('Username'), { target: { value: 'x' } });
    fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'y' } });
    fireEvent.click(screen.getByRole('button', { name: 'Sign in' }));
    expect(await screen.findByText('Invalid username or password')).toBeInTheDocument();
  });

  it('shows the one-click demo button only when the server enables it', async () => {
    demo.enabled = false;
    const { unmount } = render(<Login />);
    await waitFor(() => expect(screen.queryByRole('button', { name: /Try the demo/ })).not.toBeInTheDocument());
    unmount();

    demo.enabled = true;
    auth.loginDemo.mockResolvedValue();
    render(<Login />);
    fireEvent.click(await screen.findByRole('button', { name: /Try the demo/ }));
    await waitFor(() => expect(auth.loginDemo).toHaveBeenCalled());
  });

  it('offers the demo accounts in development builds', () => {
    render(<Login />);
    fireEvent.click(screen.getByRole('button', { name: 'staff' }));
    expect(screen.getByLabelText('Username')).toHaveValue('staff');
  });
});

describe('ChangePassword', () => {
  const fill = (current, next, confirm) => {
    fireEvent.change(screen.getByLabelText('Current password'), { target: { value: current } });
    fireEvent.change(screen.getByLabelText('New password'), { target: { value: next } });
    fireEvent.change(screen.getByLabelText('Confirm new password'), { target: { value: confirm } });
    fireEvent.click(screen.getByRole('button', { name: 'Save password' }));
  };

  it('checks length and matching before calling the server', () => {
    render(<ChangePassword forced />);
    fill('old-password', 'short', 'short');
    expect(screen.getByRole('alert')).toHaveTextContent('at least 8');
    fill('old-password', 'long-enough-1', 'long-enough-2');
    expect(screen.getByRole('alert')).toHaveTextContent('do not match');
    expect(auth.changePassword).not.toHaveBeenCalled();
  });

  it('saves a valid new password', async () => {
    auth.changePassword.mockResolvedValue();
    render(<ChangePassword forced />);
    fill('old-password', 'brand-new-pass', 'brand-new-pass');
    await waitFor(() => expect(auth.changePassword).toHaveBeenCalledWith('old-password', 'brand-new-pass'));
  });
});
