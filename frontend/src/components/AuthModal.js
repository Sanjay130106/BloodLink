import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';

export default function AuthModal({ initialMode = 'login', onClose }) {
  const { login, register } = useAuth();
  const [mode, setMode] = useState(initialMode); // 'login' or 'register'
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // Form states
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('DONOR');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);

    try {
      if (mode === 'login') {
        await login({ email, password });
      } else {
        await register({ fullName, email, password, role });
      }
      onClose();
    } catch (err) {
      setError(err.message || 'Authentication error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-dialog" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <div className="modal-tabs">
            <button
              className={`modal-tab ${mode === 'login' ? 'active' : ''}`}
              onClick={() => { setMode('login'); setError(null); }}
              id="tab-mode-login"
            >
              Sign In
            </button>
            <button
              className={`modal-tab ${mode === 'register' ? 'active' : ''}`}
              onClick={() => { setMode('register'); setError(null); }}
              id="tab-mode-register"
            >
              Create Account
            </button>
          </div>
          <button className="btn-close-modal" onClick={onClose} aria-label="Close">
            &times;
          </button>
        </div>

        <form className="modal-form" onSubmit={handleSubmit}>
          {error && (
            <div className="form-error-alert" id="auth-error-alert">
              <span>⚠️</span> {error}
            </div>
          )}

          {mode === 'register' && (
            <div className="form-group">
              <label htmlFor="reg-fullname">Full Name</label>
              <input
                id="reg-fullname"
                type="text"
                className="form-control"
                placeholder="Dr. John Doe"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
                autoFocus
              />
            </div>
          )}

          <div className="form-group">
            <label htmlFor="auth-email">Email Address</label>
            <input
              id="auth-email"
              type="email"
              className="form-control"
              placeholder="donor@example.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="auth-password">Password</label>
            <input
              id="auth-password"
              type="password"
              className="form-control"
              placeholder="••••••••"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              minLength={6}
            />
            {mode === 'register' && (
              <span className="field-hint">Must be at least 6 characters long</span>
            )}
          </div>

          {mode === 'register' && (
            <div className="form-group">
              <label>Account Type</label>
              <div className="role-selector-group">
                <label className={`role-radio-label ${role === 'DONOR' ? 'selected' : ''}`}>
                  <input
                    type="radio"
                    name="accountRole"
                    value="DONOR"
                    checked={role === 'DONOR'}
                    onChange={() => setRole('DONOR')}
                  />
                  <span>🩸 Blood Donor</span>
                </label>
                <label className={`role-radio-label ${role === 'RECIPIENT' ? 'selected' : ''}`}>
                  <input
                    type="radio"
                    name="accountRole"
                    value="RECIPIENT"
                    checked={role === 'RECIPIENT'}
                    onChange={() => setRole('RECIPIENT')}
                  />
                  <span>🏥 Recipient / Seeker</span>
                </label>
              </div>
            </div>
          )}

          <button
            type="submit"
            className="btn-primary form-submit-btn"
            disabled={loading}
            id="btn-auth-submit"
          >
            {loading ? 'Please wait...' : mode === 'login' ? 'Sign In to BloodLink' : 'Register Account'}
          </button>
        </form>
      </div>
    </div>
  );
}
