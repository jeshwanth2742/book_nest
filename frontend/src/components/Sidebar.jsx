import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import './Sidebar.css';

const LINKS = [
  { to: '/dashboard', label: 'Dashboard', icon: '🏠' },
  { to: '/books', label: 'Discover', icon: '🔎' },
  { to: '/library', label: 'My Library', icon: '📚' },
  { to: '/dashboard#for-you', label: 'For You', icon: '✨', match: false },
  { to: '/wishlist', label: 'Wishlist', icon: '♡' },
  { to: '/orders', label: 'Orders', icon: '🧾' },
  { to: '/chat', label: 'AI Assistant', icon: '💬' },
];

export default function Sidebar() {
  const { isAdmin } = useAuth();

  return (
    <aside className="bn-sidebar">
      <div className="bn-sidebar__brand">
        <span className="bn-sidebar__logo">📖</span>
        <span>BookNest</span>
      </div>
      <nav className="bn-sidebar__nav">
        {LINKS.map((link) => (
          <NavLink
            key={link.label}
            to={link.to}
            className={({ isActive }) => `bn-sidebar__link ${isActive && link.match !== false ? 'is-active' : ''}`}
          >
            <span className="bn-sidebar__icon">{link.icon}</span>
            {link.label}
          </NavLink>
        ))}
        {isAdmin && (
          <NavLink to="/admin/books" className={({ isActive }) => `bn-sidebar__link ${isActive ? 'is-active' : ''}`}>
            <span className="bn-sidebar__icon">🛠️</span>
            Admin
          </NavLink>
        )}
      </nav>
    </aside>
  );
}
