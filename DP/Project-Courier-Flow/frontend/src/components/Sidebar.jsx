import React from 'react';
import {
  LayoutDashboard,
  PlusCircle,
  Search,
  SlidersHorizontal,
  Database,
  ShieldCheck,
  CheckCircle2
} from 'lucide-react';

export default function Sidebar({ user, activeTab, onSelectTab }) {
  const isAdmin = user?.role === 'ADMIN';

  return (
    <aside className="sidebar">
      <div className="sidebar-nav">
        <div className="sidebar-heading">Navigation</div>

        {!isAdmin && (
          <>
            <div
              className={`nav-item ${activeTab === 'dashboard' ? 'active' : ''}`}
              onClick={() => onSelectTab('dashboard')}
            >
              <LayoutDashboard size={18} />
              <span>Customer Portal</span>
            </div>

            <div
              className={`nav-item ${activeTab === 'create' ? 'active' : ''}`}
              onClick={() => onSelectTab('create')}
            >
              <PlusCircle size={18} />
              <span>Create Shipment</span>
            </div>
          </>
        )}

        {isAdmin && (
          <>
            <div
              className={`nav-item ${activeTab === 'admin' ? 'active' : ''}`}
              onClick={() => onSelectTab('admin')}
            >
              <LayoutDashboard size={18} />
              <span>Admin Dashboard</span>
            </div>

            <div
              className={`nav-item ${activeTab === 'admin-shipments' ? 'active' : ''}`}
              onClick={() => onSelectTab('admin')}
            >
              <SlidersHorizontal size={18} />
              <span>Fleet Operations</span>
            </div>
          </>
        )}

        <div
          className={`nav-item ${activeTab === 'track' ? 'active' : ''}`}
          onClick={() => onSelectTab('track')}
        >
          <Search size={18} />
          <span>Live Tracking</span>
        </div>
      </div>

      {/* Backend / Singleton status pill */}
      <div style={{
        background: 'var(--bg-subtle)',
        border: '1px solid var(--border-subtle)',
        borderRadius: 'var(--radius-md)',
        padding: '0.85rem',
        fontSize: '0.78rem',
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', fontWeight: 700, marginBottom: '0.35rem', color: 'var(--text-primary)' }}>
          <Database size={14} color="#2563eb" />
          <span>Singleton Database</span>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.3rem', color: '#15803d', fontWeight: 600 }}>
          <CheckCircle2 size={12} />
          <span>Active & Seeded</span>
        </div>
        <div style={{ color: 'var(--text-muted)', marginTop: '0.3rem', fontSize: '0.72rem' }}>
          Port 8080 (REST / JDBC)
        </div>
      </div>
    </aside>
  );
}
