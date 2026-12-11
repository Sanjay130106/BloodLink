import React, { useState, useEffect, useCallback } from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import { api } from './services/api';
import Navbar from './components/Navbar';
import AuthModal from './components/AuthModal';
import DonorDashboard from './components/DonorDashboard';
import './App.css';

function MainContent() {
  const { isAuthenticated } = useAuth();
  const [activeTab, setActiveTab] = useState('dashboard');
  const [authModalOpen, setAuthModalOpen] = useState(false);
  const [authModalMode, setAuthModalMode] = useState('login');

  // Health probe state (preserved from Phase 1)
  const [healthData, setHealthData] = useState(null);
  const [healthLoading, setHealthLoading] = useState(false);
  const [healthError, setHealthError] = useState(null);
  const [latency, setLatency] = useState(null);
  const [lastChecked, setLastChecked] = useState(null);

  const fetchHealth = useCallback(async () => {
    setHealthLoading(true);
    setHealthError(null);
    const startTime = performance.now();

    try {
      const data = await api.getHealth();
      const duration = Math.round(performance.now() - startTime);
      setLatency(duration);
      setHealthData(data);
      setLastChecked(new Date().toLocaleTimeString());
    } catch (err) {
      setHealthError(err.message || 'Unable to connect to Spring Boot backend');
      setHealthData(null);
    } finally {
      setHealthLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchHealth();
  }, [fetchHealth]);

  const handleOpenAuth = (mode) => {
    setAuthModalMode(mode);
    setAuthModalOpen(true);
  };

  const isBackendUp = healthData && healthData.status === 'UP';
  const isDbConnected = healthData?.database?.connected === true;

  return (
    <div className="app-container">
      {/* Dynamic Header Navbar */}
      <Navbar
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        onOpenAuth={handleOpenAuth}
      />

      {/* Main Tab Views */}
      {activeTab === 'dashboard' ? (
        <DonorDashboard onOpenAuth={handleOpenAuth} />
      ) : (
        <div className="health-tab-view">
          {/* Hero Section */}
          <section className="hero-section">
            <div className="hero-tag">Phase 2: Authentication &amp; Donor Profiles</div>
            <h1 className="hero-title">
              Full-Stack <span>System Health &amp; Diagnostics</span>
            </h1>
            <p className="hero-subtitle">
              Spring Boot REST API, Flyway version-controlled migrations, Spring Security with stateless JWT,
              and live MySQL database persistence.
            </p>
          </section>

          {/* 3-Tier Status Grid */}
          <div className="dashboard-grid">
            {/* Frontend Tier */}
            <div className="glass-card" id="card-frontend-status">
              <div className="card-header">
                <div className="card-title-group">
                  <div className="card-icon">⚛️</div>
                  <h2 className="card-title">Frontend Tier</h2>
                </div>
                <span className="status-badge online">
                  <span className="status-dot"></span>
                  Active
                </span>
              </div>
              <div className="card-body">
                <p>React 18 application bundled with Webpack 5 (Non-Vite architecture).</p>
                <ul className="metric-list">
                  <li className="metric-item">
                    <span className="metric-label">Bundler</span>
                    <span className="metric-value">Webpack 5 + Babel</span>
                  </li>
                  <li className="metric-item">
                    <span className="metric-label">Dev Server</span>
                    <span className="metric-value">Port 3000 (Proxy :8080)</span>
                  </li>
                  <li className="metric-item">
                    <span className="metric-label">Client Engine</span>
                    <span className="metric-value">React 18.3.1</span>
                  </li>
                </ul>
              </div>
            </div>

            {/* Backend Tier */}
            <div className="glass-card" id="card-backend-status">
              <div className="card-header">
                <div className="card-title-group">
                  <div className="card-icon">☕</div>
                  <h2 className="card-title">Backend API</h2>
                </div>
                <span className={`status-badge ${isBackendUp ? 'online' : 'offline'}`}>
                  <span className="status-dot"></span>
                  {isBackendUp ? 'UP' : 'Awaiting Boot'}
                </span>
              </div>
              <div className="card-body">
                <p>Spring Boot 3.4.3 REST service with Spring Security &amp; JWT.</p>
                <ul className="metric-list">
                  <li className="metric-item">
                    <span className="metric-label">Security</span>
                    <span className="metric-value">Stateless JWT + BCrypt</span>
                  </li>
                  <li className="metric-item">
                    <span className="metric-label">Persistence</span>
                    <span className="metric-value">Spring Data JPA + Flyway</span>
                  </li>
                  <li className="metric-item">
                    <span className="metric-label">Java Version</span>
                    <span className="metric-value">{healthData?.environment?.javaVersion || '24.0.2 (JDK 24)'}</span>
                  </li>
                </ul>
              </div>
            </div>

            {/* Database Tier */}
            <div className="glass-card" id="card-database-status">
              <div className="card-header">
                <div className="card-title-group">
                  <div className="card-icon">🐬</div>
                  <h2 className="card-title">MySQL Database</h2>
                </div>
                <span className={`status-badge ${isDbConnected ? 'online' : 'waiting'}`}>
                  <span className="status-dot"></span>
                  {isDbConnected ? 'Connected' : 'Connecting'}
                </span>
              </div>
              <div className="card-body">
                <p>MySQL 8.0 datastore schema targeted for bloodlink_db.</p>
                <ul className="metric-list">
                  <li className="metric-item">
                    <span className="metric-label">Database Target</span>
                    <span className="metric-value">{healthData?.database?.catalog || 'bloodlink_db'}</span>
                  </li>
                  <li className="metric-item">
                    <span className="metric-label">Engine Version</span>
                    <span className="metric-value">{healthData?.database?.databaseVersion || 'MySQL 8.0'}</span>
                  </li>
                  <li className="metric-item">
                    <span className="metric-label">Connection State</span>
                    <span className="metric-value">{isDbConnected ? 'Verified (SELECT 1)' : 'Offline'}</span>
                  </li>
                </ul>
              </div>
            </div>
          </div>

          {/* Live Health Check Inspector */}
          <div className="section-card" id="section-health-inspector">
            <div className="section-top">
              <div>
                <h2 className="section-heading">Live Health Endpoint Inspector</h2>
                <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginTop: '0.25rem' }}>
                  Real-time diagnostic probe testing Spring Boot REST API &amp; MySQL handshake
                </p>
              </div>
              <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'center' }}>
                <div className="endpoint-display">
                  <span className="method-tag">GET</span>
                  <span>/api/health</span>
                </div>
                <button
                  id="btn-ping-health"
                  className="btn-primary"
                  onClick={fetchHealth}
                  disabled={healthLoading}
                >
                  {healthLoading ? 'Pinging...' : 'Ping Endpoint'}
                </button>
              </div>
            </div>

            {latency !== null && (
              <div style={{ display: 'flex', gap: '1.5rem', marginBottom: '1rem', fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
                <span>⚡ Latency: <strong style={{ color: '#38bdf8' }}>{latency} ms</strong></span>
                {lastChecked && <span>🕒 Last Checked: <strong style={{ color: '#f8fafc' }}>{lastChecked}</strong></span>}
              </div>
            )}

            {healthError ? (
              <div style={{ background: 'rgba(244, 63, 94, 0.1)', border: '1px solid rgba(244, 63, 94, 0.3)', borderRadius: 'var(--radius-md)', padding: '1.25rem', color: '#fda4af' }}>
                <strong>Connection Notice:</strong> {healthError}.
              </div>
            ) : healthData ? (
              <pre className="json-viewer" id="health-json-output">
                {JSON.stringify(healthData, null, 2)}
              </pre>
            ) : null}
          </div>
        </div>
      )}

      {/* Auth Modal */}
      {authModalOpen && (
        <AuthModal
          initialMode={authModalMode}
          onClose={() => setAuthModalOpen(false)}
        />
      )}

      {/* Footer */}
      <footer className="app-footer">
        BloodLink Platform &bull; Work in Progress (Development Build)
      </footer>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <MainContent />
    </AuthProvider>
  );
}
