import React, { useState, useEffect } from 'react';
import { Search, Package, MapPin, Calendar, RefreshCw, AlertCircle } from 'lucide-react';
import { shipmentService } from '../services/shipmentService';
import ShipmentTimeline from '../components/ShipmentTimeline';
import StatusBadge from '../components/StatusBadge';
import Loading from '../components/Loading';

export default function Tracking({ initialTrackingNumber }) {
  const [trackingNumber, setTrackingNumber] = useState(initialTrackingNumber || 'CF100052');
  const [shipmentData, setShipmentData] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (initialTrackingNumber) {
      setTrackingNumber(initialTrackingNumber);
      fetchTracking(initialTrackingNumber);
    } else {
      fetchTracking('CF100052');
    }
  }, [initialTrackingNumber]);

  const fetchTracking = async (numberToTrack) => {
    if (!numberToTrack || !numberToTrack.trim()) return;
    setLoading(true);
    setError(null);
    try {
      const res = await shipmentService.trackShipment(numberToTrack.trim());
      if (res && res.shipment) {
        setShipmentData(res.shipment);
        setHistory(res.history || []);
      } else {
        setError(`No shipment found with tracking code: ${numberToTrack}`);
      }
    } catch (err) {
      setError(err.message || `Unable to locate tracking code: ${numberToTrack}`);
      setShipmentData(null);
      setHistory([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (e) => {
    e.preventDefault();
    fetchTracking(trackingNumber);
  };

  return (
    <div className="page-body">
      <div style={{ maxWidth: 860, margin: '0 auto' }}>
        <div style={{ marginBottom: '2rem', textAlign: 'center' }}>
          <h1 style={{ fontSize: '1.85rem' }}>Shipment Tracking</h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem', marginTop: '0.25rem' }}>
            Real-time lifecycle monitoring updated by Observer pattern & stored in MySQL
          </p>
        </div>

        {/* Search Input Bar */}
        <div className="card" style={{ marginBottom: '2rem' }}>
          <form onSubmit={handleSearch} style={{ display: 'flex', gap: '0.75rem' }}>
            <input
              type="text"
              className="form-input"
              placeholder="Enter tracking number (e.g. CF100052)"
              value={trackingNumber}
              onChange={(e) => setTrackingNumber(e.target.value)}
              style={{ fontSize: '1.05rem', fontFamily: 'monospace', fontWeight: 600 }}
            />
            <button type="submit" className="btn btn-primary" disabled={loading} style={{ whiteSpace: 'nowrap' }}>
              <Search size={18} />
              <span>{loading ? 'Searching...' : 'Track'}</span>
            </button>
          </form>
        </div>

        {loading ? (
          <Loading message={`Querying status for ${trackingNumber}...`} />
        ) : error ? (
          <div className="alert alert-error">
            <AlertCircle size={18} />
            <span>{error}</span>
          </div>
        ) : shipmentData ? (
          <div style={{ display: 'grid', gridTemplateColumns: '1.2fr 1fr', gap: '1.5rem' }}>
            {/* Left: Parcel Information */}
            <div>
              <div className="card" style={{ marginBottom: '1.5rem' }}>
                <div className="card-header">
                  <div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
                      Shipment Details
                    </div>
                    <div style={{ fontSize: '1.4rem', fontWeight: 800, fontFamily: 'monospace', color: 'var(--primary-600)' }}>
                      {shipmentData.trackingNumber}
                    </div>
                  </div>
                  <StatusBadge status={shipmentData.status} />
                </div>

                {/* Route Visual */}
                <div style={{ background: 'var(--bg-subtle)', padding: '1.25rem', borderRadius: 'var(--radius-md)', marginBottom: '1.25rem' }}>
                  <div style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem', marginBottom: '1rem' }}>
                    <MapPin size={18} color="#2563eb" style={{ marginTop: 2 }} />
                    <div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>From (Origin)</div>
                      <div style={{ fontWeight: 700 }}>{shipmentData.senderAddress}</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>{shipmentData.senderName} ({shipmentData.senderPhone})</div>
                    </div>
                  </div>

                  <div style={{ borderLeft: '2px dashed var(--border-medium)', height: 24, marginLeft: 8 }} />

                  <div style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem', marginTop: '0.25rem' }}>
                    <MapPin size={18} color="#059669" style={{ marginTop: 2 }} />
                    <div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>To (Destination)</div>
                      <div style={{ fontWeight: 700 }}>{shipmentData.receiverAddress}</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>{shipmentData.receiverName} ({shipmentData.receiverPhone})</div>
                    </div>
                  </div>
                </div>

                {/* Specs Grid */}
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', fontSize: '0.875rem' }}>
                  <div>
                    <span style={{ color: 'var(--text-muted)' }}>Delivery Tier:</span>
                    <div style={{ fontWeight: 600 }}>{shipmentData.deliveryType}</div>
                  </div>
                  <div>
                    <span style={{ color: 'var(--text-muted)' }}>Weight & Category:</span>
                    <div style={{ fontWeight: 600 }}>{shipmentData.packageWeight} kg ({shipmentData.packageType})</div>
                  </div>
                  <div>
                    <span style={{ color: 'var(--text-muted)' }}>Delivery Charge:</span>
                    <div style={{ fontWeight: 700, color: 'var(--primary-600)' }}>₹{shipmentData.deliveryCost}</div>
                  </div>
                  <div>
                    <span style={{ color: 'var(--text-muted)' }}>Created At:</span>
                    <div style={{ fontWeight: 500 }}>
                      {shipmentData.createdAt ? new Date(shipmentData.createdAt).toLocaleDateString() : 'Today'}
                    </div>
                  </div>
                </div>
              </div>
            </div>

            {/* Right: Visual Step Timeline */}
            <div>
              <div className="card">
                <div className="card-header">
                  <h2 className="card-title">Tracking Timeline</h2>
                  <button
                    className="btn btn-secondary btn-sm"
                    onClick={() => fetchTracking(shipmentData.trackingNumber)}
                    title="Poll for recent updates"
                  >
                    <RefreshCw size={14} />
                    <span>Refresh</span>
                  </button>
                </div>

                <ShipmentTimeline currentStatus={shipmentData.status} history={history} />
              </div>
            </div>
          </div>
        ) : null}
      </div>
    </div>
  );
}
