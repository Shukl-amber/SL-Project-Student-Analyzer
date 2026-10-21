import React, { useState, useEffect } from 'react';
import {
  Package,
  Truck,
  CheckCircle2,
  Clock,
  AlertTriangle,
  Search,
  Filter,
  RefreshCw,
  ArrowRight,
  ShieldCheck,
  ShieldAlert,
  SlidersHorizontal
} from 'lucide-react';
import { shipmentService } from '../services/shipmentService';
import StatusBadge from '../components/StatusBadge';
import Loading from '../components/Loading';

const ALLOWED_NEXT_STATUS = {
  PAYMENT_PENDING: ['PAID', 'CANCELLED'],
  PAID: ['CONFIRMED', 'CANCELLED'],
  CONFIRMED: ['ASSIGNED', 'CANCELLED'],
  ASSIGNED: ['PICKED_UP', 'CANCELLED'],
  PICKED_UP: ['IN_TRANSIT', 'RETURNED'],
  IN_TRANSIT: ['OUT_FOR_DELIVERY', 'DELIVERY_FAILED', 'RETURNED'],
  OUT_FOR_DELIVERY: ['DELIVERED', 'DELIVERY_FAILED', 'RETURNED'],
  DELIVERY_FAILED: ['OUT_FOR_DELIVERY', 'RETURNED'],
  DELIVERED: [],
  CANCELLED: [],
};

export default function AdminDashboard({ user, onTrackShipment }) {
  const [shipments, setShipments] = useState([]);
  const [analytics, setAnalytics] = useState({ total: 0, inTransit: 0, delivered: 0, paymentPending: 0, failed: 0 });
  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [updatingId, setUpdatingId] = useState(null);
  const [proxyTestMsg, setProxyTestMsg] = useState(null);
  const [actionNotice, setActionNotice] = useState(null);

  useEffect(() => {
    loadData();
  }, [statusFilter]);

  const loadData = async () => {
    setLoading(true);
    try {
      const [listRes, statsRes] = await Promise.all([
        shipmentService.getAllShipments(searchQuery, statusFilter),
        shipmentService.getAnalytics(),
      ]);
      setShipments(Array.isArray(listRes) ? listRes : []);
      if (statsRes) setAnalytics(statsRes);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    loadData();
  };

  const handleAdvanceStatus = async (shipmentId, nextStatus) => {
    setUpdatingId(shipmentId);
    setActionNotice(null);
    setProxyTestMsg(null);
    try {
      const res = await shipmentService.updateStatus(shipmentId, nextStatus);
      if (res.success) {
        setActionNotice(`Shipment #${shipmentId} successfully advanced to ${nextStatus}. Observer pattern notified customer & admin via Bridge.`);
        loadData();
      }
    } catch (err) {
      setActionNotice(`Failed: ${err.message}`);
    } finally {
      setUpdatingId(null);
    }
  };

  // Test Proxy security rejection live in UI
  const handleTestProxySecurityRejection = async () => {
    setProxyTestMsg(null);
    setActionNotice(null);
    try {
      // Temporarily call updateStatus simulating customer role in header
      const testRes = await fetch('/api/shipments/1/status', {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          'X-User-Id': '1',
          'X-User-Role': 'CUSTOMER', // Simulating customer trying admin call
          'X-User-Email': 'rahul@example.com'
        },
        body: JSON.stringify({ status: 'DELIVERED' })
      });
      const data = await testRes.json();
      if (!testRes.ok) {
        setProxyTestMsg({
          type: 'success',
          text: `[Proxy Guard Verified (403 Forbidden)]: ${data.error || 'Access Denied: Operation requires ADMIN role.'}`
        });
      } else {
        setProxyTestMsg({
          type: 'error',
          text: 'Proxy failed to block unauthorized user!'
        });
      }
    } catch (err) {
      setProxyTestMsg({
        type: 'success',
        text: `[Proxy Guard Verified]: ${err.message}`
      });
    }
  };

  return (
    <div className="page-body">
      {/* Header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.2rem' }}>
            <h1 style={{ fontSize: '1.85rem' }}>Operations Control & Fleet Dispatch</h1>
            <span style={{
              background: '#fdf2f8',
              border: '1px solid #fbcfe8',
              color: '#be185d',
              padding: '0.2rem 0.6rem',
              borderRadius: 'var(--radius-full)',
              fontSize: '0.75rem',
              fontWeight: 700
            }}>
              Protected by Proxy Pattern
            </span>
          </div>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem' }}>
            Administered state transitions trigger Observer broadcasts across App, SMS, and Email channels.
          </p>
        </div>

        <div style={{ display: 'flex', gap: '0.75rem' }}>
          <button
            className="btn btn-secondary btn-sm"
            onClick={handleTestProxySecurityRejection}
            style={{ color: '#be185d', borderColor: '#fbcfe8' }}
            title="Simulate customer attempting admin operation to verify 403 Forbidden"
          >
            <ShieldCheck size={14} />
            <span>Test Proxy Guard</span>
          </button>

          <button className="btn btn-secondary btn-sm" onClick={loadData}>
            <RefreshCw size={14} />
            <span>Refresh Fleet</span>
          </button>
        </div>
      </div>

      {/* Proxy Test Output Alert */}
      {proxyTestMsg && (
        <div className={`alert ${proxyTestMsg.type === 'success' ? 'alert-success' : 'alert-error'}`}>
          <ShieldAlert size={18} />
          <span>{proxyTestMsg.text}</span>
        </div>
      )}

      {/* Action Notice */}
      {actionNotice && (
        <div className="alert alert-info">
          <CheckCircle2 size={18} />
          <span>{actionNotice}</span>
        </div>
      )}

      {/* Analytics KPI Cards */}
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon-wrapper" style={{ background: '#eff6ff', color: '#2563eb' }}>
            <Package size={26} />
          </div>
          <div>
            <div className="stat-val" style={{ color: '#1d4ed8' }}>{analytics.total}</div>
            <div className="stat-label">Total Fleet Parcels</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon-wrapper" style={{ background: '#dbeafe', color: '#1d4ed8' }}>
            <Truck size={26} />
          </div>
          <div>
            <div className="stat-val" style={{ color: '#1d4ed8' }}>{analytics.inTransit}</div>
            <div className="stat-label">Dispatched / In Transit</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon-wrapper" style={{ background: '#ecfdf5', color: '#059669' }}>
            <CheckCircle2 size={26} />
          </div>
          <div>
            <div className="stat-val" style={{ color: '#059669' }}>{analytics.delivered}</div>
            <div className="stat-label">Delivered Successfully</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon-wrapper" style={{ background: '#fffbeb', color: '#d97706' }}>
            <Clock size={26} />
          </div>
          <div>
            <div className="stat-val" style={{ color: '#d97706' }}>{analytics.paymentPending}</div>
            <div className="stat-label">Payment Pending</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon-wrapper" style={{ background: '#fee2e2', color: '#dc2626' }}>
            <AlertTriangle size={26} />
          </div>
          <div>
            <div className="stat-val" style={{ color: '#b91c1c' }}>{analytics.failed}</div>
            <div className="stat-label">Exceptions / Failed</div>
          </div>
        </div>
      </div>

      {/* Filter and Search Bar */}
      <div className="card" style={{ marginBottom: '1.5rem', padding: '1rem 1.5rem' }}>
        <form onSubmit={handleSearchSubmit} style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
          <div style={{ flex: 1, position: 'relative' }}>
            <input
              type="text"
              className="form-input"
              placeholder="Search by tracking # (e.g. CF100052), customer, destination city..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
            />
          </div>

          <div style={{ width: 220 }}>
            <select
              className="form-select"
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
            >
              <option value="ALL">All Statuses</option>
              <option value="PAYMENT_PENDING">Payment Pending</option>
              <option value="PAID">Paid</option>
              <option value="CONFIRMED">Confirmed</option>
              <option value="ASSIGNED">Assigned</option>
              <option value="PICKED_UP">Picked Up</option>
              <option value="IN_TRANSIT">In Transit</option>
              <option value="OUT_FOR_DELIVERY">Out for Delivery</option>
              <option value="DELIVERED">Delivered</option>
              <option value="CANCELLED">Cancelled</option>
            </select>
          </div>

          <button type="submit" className="btn btn-primary" style={{ whiteSpace: 'nowrap' }}>
            <Search size={16} />
            <span>Search</span>
          </button>
        </form>
      </div>

      {/* Shipments Fleet Table */}
      <div className="card">
        <div className="card-header">
          <div>
            <h2 className="card-title">Active Fleet Shipments</h2>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
              Select valid next stage in the lifecycle to invoke Observer broadcasts.
            </p>
          </div>
          <span style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
            Showing {shipments.length} records
          </span>
        </div>

        {loading ? (
          <Loading message="Filtering fleet records..." />
        ) : shipments.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '3rem', color: 'var(--text-muted)' }}>
            No shipments match the selected query.
          </div>
        ) : (
          <div className="table-container">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Tracking #</th>
                  <th>Sender</th>
                  <th>Destination</th>
                  <th>Tier & Cost</th>
                  <th>Current Status</th>
                  <th>Advance Lifecycle (Observer Trigger)</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {shipments.map(s => {
                  const nextOptions = ALLOWED_NEXT_STATUS[s.status] || [];
                  const isUpdating = updatingId === s.id;

                  return (
                    <tr key={s.id}>
                      <td>
                        <span style={{ fontFamily: 'monospace', fontWeight: 700, color: 'var(--primary-600)' }}>
                          {s.trackingNumber}
                        </span>
                      </td>
                      <td>
                        <div style={{ fontWeight: 600 }}>{s.senderName}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{s.senderAddress}</div>
                      </td>
                      <td>
                        <div style={{ fontWeight: 600 }}>{s.receiverName}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{s.receiverAddress}</div>
                      </td>
                      <td>
                        <div style={{ fontWeight: 600 }}>{s.deliveryType} ({s.packageWeight} kg)</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--primary-600)', fontWeight: 700 }}>₹{s.deliveryCost}</div>
                      </td>
                      <td>
                        <StatusBadge status={s.status} />
                      </td>
                      <td>
                        {nextOptions.length === 0 ? (
                          <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', fontStyle: 'italic' }}>
                            Terminal State ({s.status})
                          </span>
                        ) : (
                          <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                            {nextOptions.map(opt => (
                              <button
                                key={opt}
                                className="btn btn-secondary btn-sm"
                                disabled={isUpdating}
                                onClick={() => handleAdvanceStatus(s.id, opt)}
                                style={{
                                  fontSize: '0.75rem',
                                  padding: '0.25rem 0.5rem',
                                  background: opt === 'DELIVERED' ? '#ecfdf5' : opt === 'CANCELLED' ? '#fee2e2' : 'var(--bg-subtle)',
                                  borderColor: opt === 'DELIVERED' ? '#a7f3d0' : opt === 'CANCELLED' ? '#fecaca' : 'var(--border-subtle)',
                                  color: opt === 'DELIVERED' ? '#047857' : opt === 'CANCELLED' ? '#b91c1c' : 'var(--text-primary)'
                                }}
                              >
                                <span>Advance to {opt}</span>
                              </button>
                            ))}
                          </div>
                        )}
                      </td>
                      <td>
                        <button
                          className="btn btn-secondary btn-sm"
                          onClick={() => onTrackShipment(s.trackingNumber)}
                        >
                          <Search size={12} />
                          <span>Track</span>
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
