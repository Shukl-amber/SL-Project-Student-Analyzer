import React, { useState } from 'react';
import { Package, ShieldAlert, ArrowRight, UserCheck, ShieldCheck } from 'lucide-react';
import { authService } from '../services/authService';

export default function Login({ onLoginSuccess }) {
  const [email, setEmail] = useState('rahul@example.com');
  const [password, setPassword] = useState('password123');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const data = await authService.login(email, password);
      if (data.success) {
        onLoginSuccess(data);
      } else {
        setError('Login failed. Please check your credentials.');
      }
    } catch (err) {
      setError(err.message || 'Unable to connect to CourierFlow server at port 8080.');
    } finally {
      setLoading(false);
    }
  };

  const handleQuickFill = (demoEmail, demoPass) => {
    setEmail(demoEmail);
    setPassword(demoPass);
    setError(null);
  };

  return (
    <div style={{
      minHeight: '100vh',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      background: 'radial-gradient(circle at top, #eff6ff 0%, #f8fafc 100%)',
      padding: '2rem'
    }}>
      <div className="card" style={{ maxWidth: 440, width: '100%', padding: '2.5rem', boxShadow: 'var(--shadow-xl)' }}>
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div style={{
            width: 56,
            height: 56,
            borderRadius: 16,
            background: 'linear-gradient(135deg, #2563eb, #6366f1)',
            display: 'inline-flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#fff',
            boxShadow: '0 8px 20px rgba(37, 99, 235, 0.35)',
            marginBottom: '1rem'
          }}>
            <Package size={30} />
          </div>
          <h1 style={{ fontSize: '1.75rem', fontWeight: 800 }}>Courier<span style={{ color: 'var(--primary-600)' }}>Flow</span></h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginTop: '0.25rem' }}>
            Smart Courier & Logistics Management System
          </p>
        </div>

        {error && (
          <div className="alert alert-error" style={{ fontSize: '0.85rem' }}>
            <ShieldAlert size={18} />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Email Address</label>
            <input
              type="email"
              className="form-input"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="e.g. user@example.com"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Password</label>
            <input
              type="password"
              className="form-input"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', marginTop: '0.5rem', padding: '0.85rem' }}
            disabled={loading}
          >
            {loading ? 'Authenticating...' : 'Sign In to Portal'}
            {!loading && <ArrowRight size={16} />}
          </button>
        </form>

        <div style={{ margin: '1.75rem 0 1rem', position: 'relative', textAlign: 'center' }}>
          <div style={{ height: 1, background: 'var(--border-subtle)', position: 'absolute', left: 0, right: 0, top: '50%' }} />
          <span style={{
            position: 'relative',
            background: 'var(--bg-surface)',
            padding: '0 0.75rem',
            fontSize: '0.75rem',
            color: 'var(--text-muted)',
            textTransform: 'uppercase',
            fontWeight: 700
          }}>
            Demo Viva Accounts
          </span>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={() => handleQuickFill('rahul@example.com', 'password123')}
            style={{ display: 'flex', flexDirection: 'column', padding: '0.6rem 0.5rem', height: 'auto' }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.3rem', fontWeight: 700, color: '#2563eb' }}>
              <UserCheck size={14} />
              <span>Customer</span>
            </div>
            <span style={{ fontSize: '0.7rem', color: 'var(--text-muted)' }}>Rahul Sharma</span>
          </button>

          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={() => handleQuickFill('admin@courierflow.com', 'admin123')}
            style={{ display: 'flex', flexDirection: 'column', padding: '0.6rem 0.5rem', height: 'auto' }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.3rem', fontWeight: 700, color: '#db2777' }}>
              <ShieldCheck size={14} />
              <span>Admin</span>
            </div>
            <span style={{ fontSize: '0.7rem', color: 'var(--text-muted)' }}>Operations Lead</span>
          </button>
        </div>
      </div>
    </div>
  );
}
