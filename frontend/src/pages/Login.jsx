import React, { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { extractErrorMessage } from '../services/api';
import './AuthPages.css';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const from = location.state?.from?.pathname || '/dashboard';

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await login(form);
      navigate(from, { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="bn-auth-page">
      <div className="bn-auth-card bn-panel">
        <h2>Welcome back to BookNest</h2>
        <p className="bn-auth-subtitle">Sign in to pick up where you left off.</p>

        {error && <div className="bn-alert bn-alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="bn-field">
            <label htmlFor="email">Email</label>
            <input
              id="email"
              type="email"
              required
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
              placeholder="user@booknest.local"
            />
          </div>
          <div className="bn-field">
            <label htmlFor="password">Password</label>
            <input
              id="password"
              type="password"
              required
              value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })}
              placeholder="••••••••"
            />
          </div>
          <button className="bn-btn bn-btn-primary bn-btn-full" disabled={submitting} type="submit">
            {submitting ? 'Signing in…' : 'Sign in'}
          </button>
        </form>

        <p className="bn-auth-hint">
          Demo accounts: <code>user@booknest.local / User@123</code> or <code>admin@booknest.local / Admin@123</code>
        </p>
        <p>New to BookNest? <Link to="/register">Create an account</Link></p>
      </div>
    </div>
  );
}
