import React, { useState, useEffect } from 'react';
import { Package, Truck, CheckCircle2, Clock, PlusCircle, Search, ArrowRight, CreditCard } from 'lucide-react';
import { shipmentService } from '../services/shipmentService';
import StatusBadge from '../components/StatusBadge';
import Loading from '../components/Loading';

export default function Dashboard({ user, onNavigate, onSelectShipmentForPayment, onTrackShipment }) {
  const [shipments, setShipments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [trackingQuery, setTrackingQuery] = useState('');

  useEffect(() => {
    loadShipments();
  }, [user]);

  const loadShipments = async () => {
    if (!user) return;
    setLoading(true);
    setError(null);
    try {
      const uid = user.userId || user.id;
      const data = await shipmentService.getCustomerShipments(uid);
      setShipments(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message || 'Failed to load customer shipments.');
    } finally {
      setLoading(false);
    }
  };

  const activeCount = shipments.filter(s =>
    ['IN_TRANSIT', 'OUT_FOR_DELIVERY', 'ASSIGNED', 'PICKED_UP', 'CONFIRMED'].includes(s.status)
  ).length;

  const deliveredCount = shipments.filter(s => s.status === 'DELIVERED').length;
  const pendingPaymentCount = shipments.filter(s => s.status === 'PAYMENT_PENDING').length;

  const handleQuickTrack = (e) => {
    e.preventDefault();
    if (trackingQuery.trim()) {
      onTrackShipment(trackingQuery.trim());
    }
  };

  return (
    <div className="page-body">
      {/* Header Banner */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
        <div>
          <h1 style={{ fontSize: '1.85rem' }}>Welcome back, {user?.name || 'Customer'}!</h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem', marginTop: '0.2rem' }}>
            Manage your courier bookings, monitor real-time dispatches, and track packages.
          </p>
        </div>
        <button
          className="btn btn-primary"
          onClick={() => onNavigate('create')}
          style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
        >
          <PlusCircle size={18} />
          <span>Book New Shipment</span>
        </button>
      </div>

      {/* KPI Stats Grid */}
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon-wrapper" style={{ background: 'var(--primary-50)', color: 'var(--primary-600)' }}>
            <Package size={26} />
          </div>
          <div>
            <div className="stat-val" style={{ color: 'var(--primary-700)' }}>{shipments.length}</div>
            <div className="stat-label">Total Bookings</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon-wrapper" style={{ background: '#eff6ff', color: '#1d4ed8' }}>
            <Truck size={26} />
          </div>
          <div>
            <div className="stat-val" style={{ color: '#1d4ed8' }}>{activeCount}</div>
            <div className="stat-label">Active / In Transit</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon-wrapper" style={{ background: '#ecfdf5', color: '#059669' }}>
            <CheckCircle2 size={26} />
          </div>
          <div>
            <div className="stat-val" style={{ color: '#059669' }}>{deliveredCount}</div>
            <div className="stat-label">Delivered</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon-wrapper" style={{ background: '#fffbeb', color: '#d97706' }}>
            <Clock size={26} />
          </div>
          <div>
            <div className="stat-val" style={{ color: '#d97706' }}>{pendingPaymentCount}</div>
            <div className="stat-label">Pending Payment</div>
          </div>
        </div>
      </div>

      {/* Quick Track Input Bar */}
      <div className="card" style={{ marginBottom: '2rem', background: 'linear-gradient(135deg, #1e293b, #0f172a)', color: '#fff' }}>
        <div style={{ maxWidth: 640 }}>
          <h2 style={{ color: '#fff', fontSize: '1.25rem', marginBottom: '0.35rem' }}>Track any shipment in real-time</h2>
          <p style={{ color: '#94a3b8', fontSize: '0.875rem', marginBottom: '1rem' }}>
            Enter your 8-character CourierFlow tracking code (e.g. CF100052)
          </p>
          <form onSubmit={handleQuickTrack} style={{ display: 'flex', gap: '0.5rem' }}>
            <input
              type="text"
              className="form-input"
              style={{ background: 'rgba(255, 255, 255, 0.1)', borderColor: 'rgba(255, 255, 255, 0.2)', color: '#fff' }}
              placeholder="Enter tracking number (e.g. CF100052)"
              value={trackingQuery}
              onChange={(e) => setTrackingQuery(e.target.value)}
            />
            <button type="submit" className="btn btn-primary" style={{ whiteSpace: 'nowrap' }}>
              <Search size={16} />
              <span>Track</span>
            </button>
          </form>
        </div>
      </div>

      {/* Shipments Table */}
      <div className="card">
        <div className="card-header">
          <div>
            <h2 className="card-title">My Recent Shipments</h2>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
              Shipments processed through Abstract Factory, Factory Method, and Observer patterns.
            </p>
          </div>
          <button className="btn btn-secondary btn-sm" onClick={loadShipments}>
            Refresh
          </button>
        </div>

        {loading ? (
          <Loading message="Fetching your shipments..." />
        ) : error ? (
          <div className="alert alert-error">{error}</div>
        ) : shipments.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '3rem 1rem', color: 'var(--text-muted)' }}>
            <Package size={48} style={{ opacity: 0.3, margin: '0 auto 1rem' }} />
            <p style={{ fontSize: '1.05rem', fontWeight: 600 }}>No shipments created yet</p>
            <p style={{ fontSize: '0.85rem', marginBottom: '1.25rem' }}>Book your first courier to see the full design pattern lifecycle.</p>
            <button className="btn btn-primary btn-sm" onClick={() => onNavigate('create')}>
              Create Shipment
            </button>
          </div>
        ) : (
          <div className="table-container">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Tracking #</th>
                  <th>Route</th>
                  <th>Tier & Weight</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {shipments.map(s => (
                  <tr key={s.id}>
                    <td>
                      <span style={{ fontFamily: 'monospace', fontWeight: 700, color: 'var(--primary-600)' }}>
                        {s.trackingNumber}
                      </span>
                    </td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{s.senderAddress} → {s.receiverAddress}</div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>To: {s.receiverName}</div>
                    </td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{s.deliveryType}</div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{s.packageWeight} kg ({s.packageType})</div>
                    </td>
                    <td>
                      <span style={{ fontWeight: 700, fontFamily: 'var(--font-heading)' }}>
                        ₹{s.deliveryCost}
                      </span>
                    </td>
                    <td>
                      <StatusBadge status={s.status} />
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: '0.4rem' }}>
                        {s.status === 'PAYMENT_PENDING' && (
                          <button
                            className="btn btn-primary btn-sm"
                            style={{ background: '#f59e0b', borderColor: '#d97706' }}
                            onClick={() => onSelectShipmentForPayment(s)}
                          >
                            <CreditCard size={14} />
                            <span>Pay ₹{s.deliveryCost}</span>
                          </button>
                        )}
                        <button
                          className="btn btn-secondary btn-sm"
                          onClick={() => onTrackShipment(s.trackingNumber)}
                        >
                          <Search size={14} />
                          <span>Track</span>
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
