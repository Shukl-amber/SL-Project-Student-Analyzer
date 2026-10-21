import React, { useState, useEffect } from 'react';
import { Package, Bell, LogOut, ShieldCheck, UserCheck, Check } from 'lucide-react';
import { notificationService } from '../services/notificationService';

export default function Navbar({ user, onLogout, onNavigate, currentTab }) {
  const [notifications, setNotifications] = useState([]);
  const [showDrawer, setShowDrawer] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);

  useEffect(() => {
    if (user && (user.userId || user.id)) {
      const uid = user.userId || user.id;
      loadNotifications(uid);
      const interval = setInterval(() => loadNotifications(uid), 8000);
      return () => clearInterval(interval);
    }
  }, [user]);

  const loadNotifications = async (uid) => {
    try {
      const list = await notificationService.getUserNotifications(uid);
      if (Array.isArray(list)) {
        setNotifications(list);
        setUnreadCount(list.filter(n => !n.isRead).length);
      }
    } catch (e) {
      // Ignore network polling error
    }
  };

  const handleMarkAsRead = async (id, e) => {
    e.stopPropagation();
    try {
      await notificationService.markAsRead(id);
      setNotifications(prev =>
        prev.map(n => n.id === id ? { ...n, isRead: true } : n)
      );
      setUnreadCount(prev => Math.max(0, prev - 1));
    } catch (err) {
      console.error(err);
    }
  };

  return (
    <nav className="navbar">
      <div className="nav-brand" style={{ cursor: 'pointer' }} onClick={() => onNavigate(user?.role === 'ADMIN' ? 'admin' : 'dashboard')}>
        <div style={{
          width: 38,
          height: 38,
          borderRadius: 10,
          background: 'linear-gradient(135deg, #2563eb, #6366f1)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          color: '#fff',
          boxShadow: '0 4px 10px rgba(37, 99, 235, 0.3)'
        }}>
          <Package size={22} />
        </div>
        <span>Courier<span style={{ color: 'var(--primary-500)' }}>Flow</span></span>
        <span className="nav-brand-badge">7 Patterns</span>
      </div>

      <div className="nav-actions">
        {/* User Role Badge */}
        {user && (
          <div style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.5rem',
            padding: '0.35rem 0.75rem',
            borderRadius: 'var(--radius-full)',
            background: user.role === 'ADMIN' ? '#fdf2f8' : '#eff6ff',
            border: user.role === 'ADMIN' ? '1px solid #fbcfe8' : '1px solid #bfdbfe',
            fontSize: '0.85rem'
          }}>
            {user.role === 'ADMIN' ? (
              <ShieldCheck size={16} color="#db2777" />
            ) : (
              <UserCheck size={16} color="#2563eb" />
            )}
            <span style={{ fontWeight: 600, color: user.role === 'ADMIN' ? '#be185d' : '#1d4ed8' }}>
              {user.name || user.email}
            </span>
            <span style={{
              fontSize: '0.7rem',
              background: user.role === 'ADMIN' ? '#db2777' : '#2563eb',
              color: '#fff',
              padding: '0.1rem 0.4rem',
              borderRadius: 4,
              fontWeight: 700
            }}>
              {user.role}
            </span>
          </div>
        )}

        {/* Notification Bell with Bridge Pattern Drawer */}
        <div style={{ position: 'relative' }}>
          <button
            className="btn btn-secondary btn-sm"
            style={{ position: 'relative', padding: '0.5rem 0.6rem' }}
            onClick={() => setShowDrawer(!showDrawer)}
            title="Notifications (Bridge Pattern)"
          >
            <Bell size={18} />
            {unreadCount > 0 && (
              <span style={{
                position: 'absolute',
                top: -4,
                right: -4,
                width: 18,
                height: 18,
                borderRadius: '50%',
                background: '#ef4444',
                color: '#fff',
                fontSize: 10,
                fontWeight: 800,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                boxShadow: '0 0 0 2px #fff'
              }}>
                {unreadCount}
              </span>
            )}
          </button>

          {showDrawer && (
            <div className="notification-drawer">
              <div style={{
                padding: '1rem 1.25rem',
                borderBottom: '1px solid var(--border-subtle)',
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center'
              }}>
                <div style={{ fontWeight: 700, fontSize: '0.95rem' }}>
                  Notifications (Bridge Pattern)
                </div>
                <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                  {unreadCount} unread
                </span>
              </div>

              {notifications.length === 0 ? (
                <div style={{ padding: '2rem 1rem', textAlign: 'center', color: 'var(--text-muted)', fontSize: '0.9rem' }}>
                  No notifications yet.
                </div>
              ) : (
                notifications.map(n => (
                  <div key={n.id} className={`notif-item ${!n.isRead ? 'unread' : ''}`}>
                    <div style={{ flex: 1 }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 2 }}>
                        <span style={{ fontWeight: 600, fontSize: '0.85rem' }}>{n.notificationType}</span>
                        <span style={{
                          fontSize: '0.65rem',
                          padding: '0.1rem 0.35rem',
                          borderRadius: 4,
                          background: n.channel === 'SMS' ? '#fef3c7' : n.channel === 'EMAIL' ? '#ede9fe' : '#dbeafe',
                          color: n.channel === 'SMS' ? '#92400e' : n.channel === 'EMAIL' ? '#5b21b6' : '#1e40af',
                          fontWeight: 700
                        }}>
                          {n.channel || 'APP'}
                        </span>
                      </div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
                        {n.message}
                      </div>
                    </div>
                    {!n.isRead && (
                      <button
                        className="btn btn-sm"
                        style={{ padding: '0.2rem 0.4rem', alignSelf: 'center', background: 'transparent' }}
                        onClick={(e) => handleMarkAsRead(n.id, e)}
                        title="Mark as read"
                      >
                        <Check size={14} color="#10b981" />
                      </button>
                    )}
                  </div>
                ))
              )}
            </div>
          )}
        </div>

        {/* Logout Button */}
        {user && (
          <button
            className="btn btn-secondary btn-sm"
            onClick={onLogout}
            title="Logout"
            style={{ color: '#dc2626', borderColor: '#fecaca' }}
          >
            <LogOut size={16} />
          </button>
        )}
      </div>
    </nav>
  );
}
