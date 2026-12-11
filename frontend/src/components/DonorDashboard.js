import React, { useState, useEffect, useCallback } from 'react';
import { useAuth } from '../context/AuthContext';
import { api } from '../services/api';

const BLOOD_GROUPS = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];

export default function DonorDashboard({ onOpenAuth }) {
  const { user, isAuthenticated } = useAuth();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [actionSuccess, setActionSuccess] = useState(null);
  const [editing, setEditing] = useState(false);

  // Profile Form state
  const [bloodGroup, setBloodGroup] = useState('O+');
  const [city, setCity] = useState('');
  const [area, setArea] = useState('');
  const [phone, setPhone] = useState('');
  const [lastDonationDate, setLastDonationDate] = useState('');
  const [availability, setAvailability] = useState(true);
  const [contactConsent, setContactConsent] = useState(true);
  const [saving, setSaving] = useState(false);

  const loadProfile = useCallback(async () => {
    if (!isAuthenticated) return;
    setLoading(true);
    setError(null);
    try {
      const data = await api.getDonorProfile();
      setProfile(data);
      if (data) {
        setBloodGroup(data.bloodGroup || 'O+');
        setCity(data.city || '');
        setArea(data.area || '');
        setPhone(data.phone || '');
        setLastDonationDate(data.lastDonationDate || '');
        setAvailability(data.availability !== false);
        setContactConsent(data.contactConsent !== false);
      }
    } catch (err) {
      setError(err.message || 'Unable to retrieve donor profile');
    } finally {
      setLoading(false);
    }
  }, [isAuthenticated]);

  useEffect(() => {
    loadProfile();
  }, [loadProfile]);

  const handleToggleAvailability = async () => {
    if (!profile) return;
    const newStatus = !profile.availability;
    try {
      const updated = await api.updateAvailability({ availability: newStatus });
      setProfile(updated);
      setAvailability(updated.availability);
      setActionSuccess(`Availability status updated to ${newStatus ? 'AVAILABLE' : 'UNAVAILABLE'}`);
      setTimeout(() => setActionSuccess(null), 3000);
    } catch (err) {
      setError(err.message || 'Failed to update availability status');
    }
  };

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError(null);

    const payload = {
      bloodGroup,
      city,
      area,
      phone,
      lastDonationDate: lastDonationDate || null,
      availability,
      contactConsent,
    };

    try {
      let saved;
      if (profile) {
        saved = await api.updateDonorProfile(payload);
        setActionSuccess('Donor profile successfully updated!');
      } else {
        saved = await api.createDonorProfile(payload);
        setActionSuccess('Donor profile created successfully! Welcome to the donor pool.');
      }
      setProfile(saved);
      setEditing(false);
      setTimeout(() => setActionSuccess(null), 4000);
    } catch (err) {
      setError(err.message || 'Error saving donor profile');
    } finally {
      setSaving(false);
    }
  };

  if (!isAuthenticated) {
    return (
      <div className="section-card auth-required-card">
        <div className="auth-required-content">
          <div className="card-icon large-icon">🔐</div>
          <h2>Authentication Required</h2>
          <p>Sign in with your BloodLink account to access your donor dashboard, update donation availability, and manage contact consent.</p>
          <div className="auth-buttons-group" style={{ marginTop: '1.5rem' }}>
            <button className="btn-primary" onClick={() => onOpenAuth('login')}>
              Sign In
            </button>
            <button className="btn-secondary" onClick={() => onOpenAuth('register')}>
              Create Donor Account
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="donor-dashboard-container">
      {/* Action alerts */}
      {actionSuccess && (
        <div className="form-success-alert">
          <span>✅</span> {actionSuccess}
        </div>
      )}
      {error && (
        <div className="form-error-alert">
          <span>⚠️</span> {error}
        </div>
      )}

      {/* Header bar */}
      <div className="dashboard-hero-card">
        <div className="dashboard-hero-info">
          <div className="welcome-tag">Emergency Donor Center</div>
          <h1 className="donor-welcome-title">
            Hello, {user?.fullName || 'Donor'}
          </h1>
          <p className="donor-meta-text">
            Account Email: <strong>{user?.email}</strong> &bull; Role: <strong>{user?.role?.replace('ROLE_', '')}</strong>
          </p>
        </div>

        {profile && !editing && (
          <div className="hero-status-pill">
            <span className={`status-dot ${profile.availability ? 'pulse-anim' : ''}`}></span>
            <span>{profile.availability ? 'Available for Donation' : 'Currently Unavailable'}</span>
            <button
              className={`btn-toggle-switch ${profile.availability ? 'active' : ''}`}
              onClick={handleToggleAvailability}
              title="Click to toggle availability"
            >
              {profile.availability ? 'Turn OFF' : 'Turn ON'}
            </button>
          </div>
        )}
      </div>

      {loading ? (
        <div className="loading-card">
          <div className="spinner"></div>
          <p>Syncing donor profile from database...</p>
        </div>
      ) : profile && !editing ? (
        <div className="donor-profile-details-grid">
          {/* Main Blood Group Highlight Card */}
          <div className="glass-card blood-group-highlight-card">
            <div className="blood-drop-large">
              <span className="blood-group-text">{profile.bloodGroup}</span>
            </div>
            <div className="blood-group-label">Registered Blood Group</div>
            <div className="blood-badge-note">Verified compatible for emergency calls</div>
          </div>

          {/* Details Card */}
          <div className="glass-card profile-details-card">
            <div className="card-header">
              <h2 className="card-title">Donor Information</h2>
              <button className="btn-secondary-sm" onClick={() => setEditing(true)} id="btn-edit-profile">
                ✏️ Edit Profile
              </button>
            </div>

            <div className="details-list">
              <div className="details-item">
                <span className="details-label">Location (City & Area)</span>
                <span className="details-value">{profile.city}, {profile.area}</span>
              </div>
              <div className="details-item">
                <span className="details-label">Contact Phone</span>
                <span className="details-value">{profile.phone}</span>
              </div>
              <div className="details-item">
                <span className="details-label">Last Donation Date</span>
                <span className="details-value">{profile.lastDonationDate || 'Not recorded'}</span>
              </div>
              <div className="details-item">
                <span className="details-label">Emergency Contact Consent</span>
                <span className={`badge-consent ${profile.contactConsent ? 'yes' : 'no'}`}>
                  {profile.contactConsent ? 'Consent Granted' : 'Opted Out'}
                </span>
              </div>
              <div className="details-item">
                <span className="details-label">Profile Created</span>
                <span className="details-value" style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                  {new Date(profile.createdAt).toLocaleDateString()}
                </span>
              </div>
            </div>
          </div>
        </div>
      ) : (
        /* Profile Create / Edit Form */
        <div className="section-card form-editor-card">
          <div className="form-editor-header">
            <div>
              <h2 className="section-heading">
                {profile ? 'Edit Donor Profile' : 'Complete Your Donor Profile'}
              </h2>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem' }}>
                {profile
                  ? 'Update your donation availability and geographic region.'
                  : 'Provide your blood type and local area to be matched with emergency recipients.'}
              </p>
            </div>
            {profile && (
              <button className="btn-secondary-sm" onClick={() => setEditing(false)}>
                Cancel
              </button>
            )}
          </div>

          <form onSubmit={handleSaveProfile} className="donor-form-grid">
            <div className="form-group">
              <label htmlFor="donor-blood-group">Blood Group *</label>
              <select
                id="donor-blood-group"
                className="form-control"
                value={bloodGroup}
                onChange={(e) => setBloodGroup(e.target.value)}
                required
              >
                {BLOOD_GROUPS.map((bg) => (
                  <option key={bg} value={bg}>{bg}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="donor-city">City *</label>
              <input
                id="donor-city"
                type="text"
                className="form-control"
                placeholder="e.g. Bangalore, Mumbai, Delhi"
                value={city}
                onChange={(e) => setCity(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="donor-area">Area / Locality *</label>
              <input
                id="donor-area"
                type="text"
                className="form-control"
                placeholder="e.g. Koramangala, Indiranagar"
                value={area}
                onChange={(e) => setArea(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="donor-phone">Phone Number *</label>
              <input
                id="donor-phone"
                type="tel"
                className="form-control"
                placeholder="+91 98765 43210"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="donor-last-date">Last Donation Date (Optional)</label>
              <input
                id="donor-last-date"
                type="date"
                className="form-control"
                value={lastDonationDate}
                onChange={(e) => setLastDonationDate(e.target.value)}
              />
            </div>

            <div className="form-group checkbox-group-box">
              <label className="checkbox-label">
                <input
                  type="checkbox"
                  checked={availability}
                  onChange={(e) => setAvailability(e.target.checked)}
                />
                <span>I am currently active and available to donate blood</span>
              </label>
              <label className="checkbox-label" style={{ marginTop: '0.5rem' }}>
                <input
                  type="checkbox"
                  checked={contactConsent}
                  onChange={(e) => setContactConsent(e.target.checked)}
                />
                <span>I consent to be contacted directly for emergency blood requests</span>
              </label>
            </div>

            <div className="form-actions-bar">
              {profile && (
                <button
                  type="button"
                  className="btn-secondary"
                  onClick={() => setEditing(false)}
                >
                  Cancel
                </button>
              )}
              <button
                type="submit"
                className="btn-primary"
                disabled={saving}
                id="btn-save-donor-profile"
              >
                {saving ? 'Saving to Database...' : profile ? 'Save Changes' : 'Create Donor Profile'}
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
