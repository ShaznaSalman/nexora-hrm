import { useState } from 'react';
import { NavLink, Navigate, Route, Routes } from 'react-router-dom';
import config, { auditEntity, notificationsEntity, usersEntity } from './config.js';
import { useAuth } from './auth.jsx';
import Dashboard from './components/Dashboard.jsx';
import EntityPage from './components/EntityPage.jsx';
import Kanban from './components/Kanban.jsx';
import ChangePassword from './components/ChangePassword.jsx';
import Login from './components/Login.jsx';

const groups = config.entities.reduce((acc, e) => {
  (acc[e.group] ||= []).push(e);
  return acc;
}, {});

export default function App() {
  const { user, logout, can } = useAuth();
  const [changingPassword, setChangingPassword] = useState(false);
  if (!user) return <Login />;
  if (user.mustChangePassword) return <ChangePassword forced />;
  const isAdmin = can(['ADMIN']);
  const canAudit = can(['ADMIN', 'MANAGER']);

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">{config.name.split(' ')[1]}</div>
          <div>
            <strong>{config.name}</strong>
            <small>{config.title}</small>
          </div>
        </div>
        <nav>
          <NavLink to="/" end>Dashboard</NavLink>
          {Object.entries(groups).map(([group, items]) => (
            <div key={group} className="nav-group">
              <span>{group}</span>
              {items.map(e => <NavLink key={e.key} to={`/${e.path}`}>{e.label}</NavLink>)}
            </div>
          ))}
          {canAudit && (
            <div className="nav-group">
              <span>Administration</span>
              {isAdmin && <NavLink to="/users">Users</NavLink>}
              <NavLink to="/audit-log">Audit log</NavLink>
              {isAdmin && <NavLink to="/notifications">Email alerts</NavLink>}
            </div>
          )}
        </nav>
        <div className="user-box">
          <div>
            <strong>{user.fullName || user.username}</strong>
            <small>{user.role.toLowerCase()}</small>
          </div>
          <div className="user-actions">
            <button className="btn small ghost" onClick={() => setChangingPassword(true)}>Password</button>
            <button className="btn small ghost" onClick={logout}>Sign out</button>
          </div>
        </div>
      </aside>
      <main className="content">
        <Routes>
          <Route path="/" element={<Dashboard />} />
          {config.entities.map(e => (
            <Route key={e.key} path={`/${e.path}`} element={<EntityPage key={e.key} entity={e} />} />
          ))}
          {config.entities.filter(e => e.board).map(e => (
            <Route key={`${e.key}-board`} path={`/${e.path}/board`} element={<Kanban entity={e} />} />
          ))}
          {isAdmin && <Route path="/users" element={<EntityPage key="users" entity={usersEntity} />} />}
          {canAudit && <Route path="/audit-log" element={<EntityPage key="audit" entity={auditEntity} />} />}
          {isAdmin && <Route path="/notifications" element={<EntityPage key="notifications" entity={notificationsEntity} />} />}
          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </main>
      {changingPassword && <ChangePassword onClose={() => setChangingPassword(false)} />}
    </div>
  );
}
