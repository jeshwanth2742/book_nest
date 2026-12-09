import React from 'react';
import { useNavigate } from 'react-router-dom';
import SearchBar from './SearchBar';
import { useAuth } from '../hooks/useAuth';
import { useCart } from '../hooks/useCart';
import './Navbar.css';

export default function Navbar() {
  const navigate = useNavigate();
  const { user, logout, isAuthenticated } = useAuth();
  const { count } = useCart();

  const handleSearch = (query) => {
    navigate(query ? `/books?query=${encodeURIComponent(query)}` : '/books');
  };

  return (
    <header className="bn-navbar">
      <div className="bn-navbar__search">
        <SearchBar onSearch={handleSearch} />
      </div>
      <div className="bn-navbar__actions">
        {isAuthenticated ? (
          <>
            <button className="bn-navbar__icon-btn" onClick={() => navigate('/cart')} aria-label="Cart">
              🛒 {count > 0 && <span className="bn-navbar__badge">{count}</span>}
            </button>
            <button className="bn-navbar__icon-btn" onClick={() => navigate('/wishlist')} aria-label="Wishlist">
              ♥
            </button>
            <div className="bn-navbar__user">
              <span>{user?.name}</span>
              <button className="bn-btn bn-btn-ghost" onClick={() => { logout(); navigate('/login'); }}>
                Sign out
              </button>
            </div>
          </>
        ) : (
          <button className="bn-btn bn-btn-primary" onClick={() => navigate('/login')}>Sign in</button>
        )}
      </div>
    </header>
  );
}
