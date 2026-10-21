import React, { useState, useEffect } from 'react';
import { Package, Truck, Zap, Shield, ArrowRight, Check, AlertCircle } from 'lucide-react';
import { shipmentService } from '../services/shipmentService';

export default function CreateShipment({ user, onShipmentCreated }) {
  const [formData, setFormData] = useState({
    senderName: user?.name || 'Rahul Sharma',
    senderPhone: user?.phone || '+91 9876543210',
    senderAddress: 'Nagpur, MH',
    receiverName: 'Aman Verma',
    receiverPhone: '+91 9811223344',
    receiverAddress: 'Ahmedabad, GJ',
    packageWeight: 4.5,
    packageType: 'Electronics',
    deliveryType: 'EXPRESS',
  });

  const [tierPricing, setTierPricing] = useState({
    STANDARD: 230,
    EXPRESS: 520,
    PREMIUM: 790,
  });

  const [loading, setLoading] = useState(false);
  const [calculating, setCalculating] = useState(false);
  const [error, setError] = useState(null);

  // Recalculate price whenever weight changes
  useEffect(() => {
    const fetchTierQuotes = async () => {
      const weight = parseFloat(formData.packageWeight) || 1.0;
      setCalculating(true);
      try {
        const [stdRes, expRes, premRes] = await Promise.all([
          shipmentService.calculateCost(weight, 'STANDARD'),
          shipmentService.calculateCost(weight, 'EXPRESS'),
          shipmentService.calculateCost(weight, 'PREMIUM'),
        ]);
        setTierPricing({
          STANDARD: stdRes.estimatedCost,
          EXPRESS: expRes.estimatedCost,
          PREMIUM: premRes.estimatedCost,
        });
      } catch (err) {
        console.error('Failed to update live quotes:', err);
      } finally {
        setCalculating(false);
      }
    };

    fetchTierQuotes();
  }, [formData.packageWeight]);

  const handleChange = (field, value) => {
    setFormData(prev => ({ ...prev, [field]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const res = await shipmentService.createShipment(formData);
      if (res.success && res.shipment) {
        onShipmentCreated(res.shipment);
      } else {
        setError('Failed to create shipment. Check data fields.');
      }
    } catch (err) {
      setError(err.message || 'Error occurred while creating shipment.');
    } finally {
      setLoading(false);
    }
  };

  const currentCost = tierPricing[formData.deliveryType] || 520;

  return (
    <div className="page-body">
      <div style={{ maxWidth: 860, margin: '0 auto' }}>
        <div style={{ marginBottom: '2rem' }}>
          <h1 style={{ fontSize: '1.85rem' }}>Book a New Shipment</h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem', marginTop: '0.25rem' }}>
            Provide pickup & delivery details, choose an Abstract Factory delivery tier, and continue to payment.
          </p>
        </div>

        {error && (
          <div className="alert alert-error">
            <AlertCircle size={18} />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit}>
          {/* Sender & Receiver Card */}
          <div className="card" style={{ marginBottom: '1.5rem' }}>
            <h2 className="card-title" style={{ marginBottom: '1.25rem' }}>1. Route & Contact Information</h2>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem' }}>
              {/* Sender Details */}
              <div style={{ background: 'var(--bg-subtle)', padding: '1.25rem', borderRadius: 'var(--radius-md)' }}>
                <div style={{ fontWeight: 700, fontSize: '0.9rem', marginBottom: '1rem', color: 'var(--primary-700)' }}>
                  ORIGIN (SENDER)
                </div>
                <div className="form-group">
                  <label className="form-label">Sender Full Name</label>
                  <input
                    type="text"
                    className="form-input"
                    required
                    value={formData.senderName}
                    onChange={(e) => handleChange('senderName', e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Phone Number</label>
                  <input
                    type="text"
                    className="form-input"
                    required
                    value={formData.senderPhone}
                    onChange={(e) => handleChange('senderPhone', e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ marginBottom: 0 }}>
                  <label className="form-label">Pickup Address / City</label>
                  <input
                    type="text"
                    className="form-input"
                    required
                    value={formData.senderAddress}
                    onChange={(e) => handleChange('senderAddress', e.target.value)}
                  />
                </div>
              </div>

              {/* Receiver Details */}
              <div style={{ background: 'var(--bg-subtle)', padding: '1.25rem', borderRadius: 'var(--radius-md)' }}>
                <div style={{ fontWeight: 700, fontSize: '0.9rem', marginBottom: '1rem', color: 'var(--accent-indigo)' }}>
                  DESTINATION (RECEIVER)
                </div>
                <div className="form-group">
                  <label className="form-label">Receiver Full Name</label>
                  <input
                    type="text"
                    className="form-input"
                    required
                    value={formData.receiverName}
                    onChange={(e) => handleChange('receiverName', e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Phone Number</label>
                  <input
                    type="text"
                    className="form-input"
                    required
                    value={formData.receiverPhone}
                    onChange={(e) => handleChange('receiverPhone', e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ marginBottom: 0 }}>
                  <label className="form-label">Delivery Address / City</label>
                  <input
                    type="text"
                    className="form-input"
                    required
                    value={formData.receiverAddress}
                    onChange={(e) => handleChange('receiverAddress', e.target.value)}
                  />
                </div>
              </div>
            </div>
          </div>

          {/* Package Details */}
          <div className="card" style={{ marginBottom: '1.5rem' }}>
            <h2 className="card-title" style={{ marginBottom: '1.25rem' }}>2. Package Specifications</h2>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem' }}>
              <div className="form-group">
                <label className="form-label">Package Category</label>
                <select
                  className="form-select"
                  value={formData.packageType}
                  onChange={(e) => handleChange('packageType', e.target.value)}
                >
                  <option value="Electronics">Electronics & Gadgets</option>
                  <option value="Documents">Important Documents</option>
                  <option value="Apparel">Apparel & Textiles</option>
                  <option value="Medical">Medical Supplies</option>
                  <option value="Fragile">Fragile Goods</option>
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Package Weight (kg)</label>
                <input
                  type="number"
                  step="0.1"
                  min="0.1"
                  max="30"
                  className="form-input"
                  required
                  value={formData.packageWeight}
                  onChange={(e) => handleChange('packageWeight', parseFloat(e.target.value) || 0)}
                />
              </div>
            </div>
          </div>

          {/* Abstract Factory Tier Cards */}
          <div className="card" style={{ marginBottom: '1.5rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div>
                <h2 className="card-title">3. Delivery Tier (Abstract Factory Pattern)</h2>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                  Each tier provides a synchronized family of pricing, tracking, and handling rules.
                </p>
              </div>
              {calculating && <span style={{ fontSize: '0.8rem', color: 'var(--primary-600)' }}>Calculating quotes...</span>}
            </div>

            <div className="tier-grid">
              {/* Standard */}
              <div
                className={`tier-card ${formData.deliveryType === 'STANDARD' ? 'selected' : ''}`}
                onClick={() => handleChange('deliveryType', 'STANDARD')}
              >
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700 }}>
                    <Truck size={18} color="#475569" />
                    <span>Standard</span>
                  </div>
                  <div className="tier-price">₹{tierPricing.STANDARD}</div>
                  <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
                    Standard ground logistics (3-5 business days)
                  </div>
                </div>
                <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: '1rem', borderTop: '1px solid var(--border-subtle)', paddingTop: '0.75rem' }}>
                  ✓ Checkpoint Scans<br />
                  ✓ Max 30 kg
                </div>
              </div>

              {/* Express */}
              <div
                className={`tier-card ${formData.deliveryType === 'EXPRESS' ? 'selected' : ''}`}
                onClick={() => handleChange('deliveryType', 'EXPRESS')}
              >
                <div className="tier-badge" style={{ background: '#dbeafe', color: '#1d4ed8' }}>POPULAR</div>
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, color: 'var(--primary-600)' }}>
                    <Zap size={18} />
                    <span>Express Priority</span>
                  </div>
                  <div className="tier-price">₹{tierPricing.EXPRESS}</div>
                  <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
                    Priority air/surface transit (1-2 business days)
                  </div>
                </div>
                <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: '1rem', borderTop: '1px solid var(--border-subtle)', paddingTop: '0.75rem' }}>
                  ✓ Live GPS Tracking<br />
                  ✓ Fragile Handling & Insurance
                </div>
              </div>

              {/* Premium */}
              <div
                className={`tier-card ${formData.deliveryType === 'PREMIUM' ? 'selected' : ''}`}
                onClick={() => handleChange('deliveryType', 'PREMIUM')}
              >
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, color: '#7c3aed' }}>
                    <Shield size={18} />
                    <span>Premium VIP</span>
                  </div>
                  <div className="tier-price" style={{ color: '#7c3aed' }}>₹{tierPricing.PREMIUM}</div>
                  <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
                    Guaranteed Same-Day / Dedicated Courier
                  </div>
                </div>
                <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: '1rem', borderTop: '1px solid var(--border-subtle)', paddingTop: '0.75rem' }}>
                  ✓ 15-min Live Satellite Tracking<br />
                  ✓ Tamper-Evident Full Value Insurance
                </div>
              </div>
            </div>
          </div>

          {/* Submission Bar */}
          <div className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', background: 'var(--bg-subtle)' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Total Calculated Cost ({formData.deliveryType}):</div>
              <div style={{ fontSize: '1.75rem', fontWeight: 800, fontFamily: 'var(--font-heading)', color: 'var(--primary-600)' }}>
                ₹{currentCost}
              </div>
            </div>

            <button
              type="submit"
              className="btn btn-primary btn-lg"
              disabled={loading}
              style={{ padding: '0.85rem 2rem' }}
            >
              {loading ? 'Creating Shipment...' : 'Proceed to Payment'}
              {!loading && <ArrowRight size={18} />}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
