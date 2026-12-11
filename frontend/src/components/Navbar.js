import React from 'react';
import { useAuth } from '../context/AuthContext';

export default function Navbar({ activeTab, setActiveTab, onOpenAuth }) {
  const { user, isAuthenticated, logout } = useAuth();

  return (
    <header className="app-header">
      <div className="brand-wrapper" onClick={() => setActiveTab('health')} style={{ cursor: 'pointer' }}>
        <div className="brand-icon-box">
          <svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 2.69l5.66 5.66a8 8 0 1 1-11.31 0z" />
          </svg>
        </div>
        <span className="brand-name">BloodLink</span>
      </div>

      <nav className="nav-links">
        <button
          className={`nav-btn ${activeTab === 'dashboard' ? 'active' : ''}`}
          onClick={() => setActiveTab('dashboard')}
          id="nav-tab-dashboard"
        >
          🩸 Donor Center
        </button>
        <button
          className={`nav-btn ${activeTab === 'health' ? 'active' : ''}`}
          onClick={() => setActiveTab('health')}
          id="nav-tab-health"
        >
          🩺 System Health
        </button>
      </nav>

      <div className="header-actions">
        {isAuthenticated ? (
          <div className="user-profile-badge">
            <div className="user-avatar">{user.fullName.charAt(0).toUpperCase()}</div>
            <div className="user-info-text">
              <span className="user-name">{user.fullName}</span>
              <span className="user-role">{user.role ? user.role.replace('ROLE_', '') : 'DONOR'}</span>
            </div>
            <button className="btn-logout" onClick={logout} id="btn-logout" title="Sign out">
              Log Out
            </button>
          </div>
        ) : (
          <div className="auth-buttons-group">
            <button
              className="btn-secondary-sm"
              onClick={() => onOpenAuth('login')}
              id="btn-nav-login"
            >
              Sign In
            </button>
            <button
              className="btn-primary-sm"
              onClick={() => onOpenAuth('register')}
              id="btn-nav-register"
            >
              Register
            </button>
          </div>
        )}
      </div>
    </header>
  );
}
