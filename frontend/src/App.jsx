import { useState } from 'react';
import { NavLink, Navigate, Route, Routes } from 'react-router-dom';
import config, { auditEntity, notificationsEntity, usersEntity } from './config.js';
import { useAuth } from './auth.jsx';
import Dashboard from './components/Dashboard.jsx';
import EntityPage from './components/EntityPage.jsx';
import ChangePassword from './components/ChangePassword.jsx';
import Login from './components/Login.jsx';

const groups = config.entities.reduce((acc, e) => {
  (acc[e.group] ||= []).push(e);
  return acc;
}, {});

