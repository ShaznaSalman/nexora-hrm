import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { api, setToken, setUnauthorizedHandler } from './api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('user') || 'null'));

  const logout = useCallback(() => {
    setToken(null);
    localStorage.removeItem('user');
    setUser(null);
  }, []);

  useEffect(() => setUnauthorizedHandler(logout), [logout]);

  function signIn({ token, user }) {
    setToken(token);
    localStorage.setItem('user', JSON.stringify(user));
    setUser(user);
  }

  const login = async (username, password) => signIn(await api.login(username, password));
  const loginDemo = async () => signIn(await api.demoLogin());
  const changePassword = async (current, next) => signIn(await api.changePassword(current, next));

  const can = roles => !roles || (user && roles.includes(user.role));

  return <AuthContext.Provider value={{ user, login, loginDemo, logout, can, changePassword }}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
