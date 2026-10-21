import React, { useState } from 'react';
import { CreditCard, QrCode, Banknote, ShieldCheck, CheckCircle2, AlertCircle, ArrowRight } from 'lucide-react';
import { shipmentService } from '../services/shipmentService';

export default function Payment({ shipment, onPaymentSuccess, onCancel }) {
  const [paymentMethod, setPaymentMethod] = useState('UPI');
  const [upiId, setUpiId] = useState('rahul@okaxis');
  const [cardNumber, setCardNumber] = useState('4532 •••• •••• 8891');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [successData, setSuccessData] = useState(null);

  if (!shipment) {
    return (
      <div className="page-body" style={{ textAlign: 'center', padding: '4rem 1rem' }}>
        <p>No shipment selected for payment.</p>
        <button className="btn btn-secondary" onClick={onCancel} style={{ marginTop: '1rem' }}>
          Back to Dashboard
        </button>
      </div>
    );
  }

  const handleProcessPayment = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);

    try {
      const res = await shipmentService.processPayment(
        shipment.id,
        paymentMethod,
        shipment.deliveryCost
      );

      if (res.success) {
        setSuccessData(res);
      } else {
        setError('Payment processing declined.');
      }
    } catch (err) {
      setError(err.message || 'Payment failed during chain validation.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page-body">
      <div style={{ maxWidth: 680, margin: '0 auto' }}>
        <div style={{ marginBottom: '2rem', textAlign: 'center' }}>
          <h1 style={{ fontSize: '1.85rem' }}>Complete Shipment Payment</h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem', marginTop: '0.25rem' }}>
            Validated via Chain of Responsibility & processed via Factory Method
          </p>
        </div>

        {/* Success State Banner */}
        {successData ? (
          <div className="card" style={{ textAlign: 'center', padding: '3rem 2rem' }}>
            <div style={{
              width: 64,
              height: 64,
              borderRadius: '50%',
              background: '#dcfce7',
              color: '#15803d',
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              marginBottom: '1.25rem'
            }}>
              <CheckCircle2 size={36} />
            </div>
            <h2 style={{ fontSize: '1.5rem', color: '#15803d', marginBottom: '0.5rem' }}>Payment Successful!</h2>
            <p style={{ color: 'var(--text-secondary)', marginBottom: '1.5rem', fontSize: '0.95rem' }}>
              Your transaction has been approved by the validation chain and recorded in the database.
            </p>

            <div style={{ background: 'var(--bg-subtle)', padding: '1.25rem', borderRadius: 'var(--radius-md)', maxWidth: 420, margin: '0 auto 2rem', textAlign: 'left', fontSize: '0.9rem' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                <span style={{ color: 'var(--text-muted)' }}>Tracking Number:</span>
                <span style={{ fontWeight: 700, color: 'var(--primary-600)' }}>{shipment.trackingNumber}</span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                <span style={{ color: 'var(--text-muted)' }}>Amount Paid:</span>
                <span style={{ fontWeight: 700 }}>₹{successData.amount}</span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                <span style={{ color: 'var(--text-muted)' }}>Payment Method:</span>
                <span style={{ fontWeight: 600 }}>{successData.paymentMethod}</span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-muted)' }}>Transaction Ref:</span>
                <span style={{ fontFamily: 'monospace', fontWeight: 600, fontSize: '0.8rem' }}>{successData.transactionReference}</span>
              </div>
            </div>

            <div style={{ display: 'flex', gap: '1rem', justifyContent: 'center' }}>
              <button
                className="btn btn-primary btn-lg"
                onClick={() => onPaymentSuccess(shipment.trackingNumber)}
              >
                <span>Track Package Now</span>
                <ArrowRight size={18} />
              </button>
            </div>
          </div>
        ) : (
          <>
            {/* Shipment Summary Card */}
            <div className="card" style={{ marginBottom: '1.5rem' }}>
              <div className="card-header" style={{ marginBottom: '0.75rem' }}>
                <div style={{ fontWeight: 700, fontSize: '1rem' }}>Shipment Summary</div>
                <span style={{ fontFamily: 'monospace', fontWeight: 700, color: 'var(--primary-600)' }}>
                  {shipment.trackingNumber}
                </span>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '1rem', padding: '1rem', background: 'var(--bg-subtle)', borderRadius: 'var(--radius-md)', fontSize: '0.875rem' }}>
                <div>
                  <div style={{ color: 'var(--text-muted)' }}>Route</div>
                  <div style={{ fontWeight: 600 }}>{shipment.senderAddress} → {shipment.receiverAddress}</div>
                </div>
                <div>
                  <div style={{ color: 'var(--text-muted)' }}>Tier & Weight</div>
                  <div style={{ fontWeight: 600 }}>{shipment.deliveryType} ({shipment.packageWeight} kg)</div>
                </div>
                <div>
                  <div style={{ color: 'var(--text-muted)' }}>Amount Due</div>
                  <div style={{ fontWeight: 800, color: 'var(--primary-600)', fontSize: '1.1rem' }}>₹{shipment.deliveryCost}</div>
                </div>
              </div>
            </div>

            {/* Error message */}
            {error && (
              <div className="alert alert-error">
                <AlertCircle size={18} />
                <span>{error}</span>
              </div>
            )}

            {/* Payment Method Selector (Factory Method) */}
            <form onSubmit={handleProcessPayment}>
              <div className="card" style={{ marginBottom: '1.5rem' }}>
                <h2 className="card-title" style={{ marginBottom: '1rem' }}>Select Payment Method (Factory Method)</h2>

                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '1rem', marginBottom: '1.5rem' }}>
                  {/* UPI */}
                  <div
                    className={`tier-card ${paymentMethod === 'UPI' ? 'selected' : ''}`}
                    onClick={() => setPaymentMethod('UPI')}
                    style={{ padding: '1rem', textAlign: 'center', cursor: 'pointer' }}
                  >
                    <QrCode size={28} color={paymentMethod === 'UPI' ? '#2563eb' : '#64748b'} style={{ margin: '0 auto 0.5rem' }} />
                    <div style={{ fontWeight: 700, fontSize: '0.9rem' }}>Instant UPI</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>GPay / PhonePe / Paytm</div>
                  </div>

                  {/* Card */}
                  <div
                    className={`tier-card ${paymentMethod === 'CARD' ? 'selected' : ''}`}
                    onClick={() => setPaymentMethod('CARD')}
                    style={{ padding: '1rem', textAlign: 'center', cursor: 'pointer' }}
                  >
                    <CreditCard size={28} color={paymentMethod === 'CARD' ? '#2563eb' : '#64748b'} style={{ margin: '0 auto 0.5rem' }} />
                    <div style={{ fontWeight: 700, fontSize: '0.9rem' }}>Card Payment</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Visa / Mastercard / RuPay</div>
                  </div>

                  {/* Cash */}
                  <div
                    className={`tier-card ${paymentMethod === 'CASH' ? 'selected' : ''}`}
                    onClick={() => setPaymentMethod('CASH')}
                    style={{ padding: '1rem', textAlign: 'center', cursor: 'pointer' }}
                  >
                    <Banknote size={28} color={paymentMethod === 'CASH' ? '#2563eb' : '#64748b'} style={{ margin: '0 auto 0.5rem' }} />
                    <div style={{ fontWeight: 700, fontSize: '0.9rem' }}>Cash on Delivery</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Pay upon pickup / drop</div>
                  </div>
                </div>

                {/* Conditional inputs */}
                {paymentMethod === 'UPI' && (
                  <div className="form-group" style={{ marginBottom: 0 }}>
                    <label className="form-label">Virtual Payment Address (VPA / UPI ID)</label>
                    <input
                      type="text"
                      className="form-input"
                      required
                      value={upiId}
                      onChange={(e) => setUpiId(e.target.value)}
                    />
                  </div>
                )}

                {paymentMethod === 'CARD' && (
                  <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr 1fr', gap: '1rem' }}>
                    <div className="form-group" style={{ marginBottom: 0 }}>
                      <label className="form-label">Card Number</label>
                      <input
                        type="text"
                        className="form-input"
                        required
                        value={cardNumber}
                        onChange={(e) => setCardNumber(e.target.value)}
                      />
                    </div>
                    <div className="form-group" style={{ marginBottom: 0 }}>
                      <label className="form-label">Expiry</label>
                      <input type="text" className="form-input" defaultValue="12/28" />
                    </div>
                    <div className="form-group" style={{ marginBottom: 0 }}>
                      <label className="form-label">CVV</label>
                      <input type="password" className="form-input" defaultValue="334" maxLength={3} />
                    </div>
                  </div>
                )}

                {paymentMethod === 'CASH' && (
                  <div style={{ background: 'var(--bg-subtle)', padding: '0.85rem', borderRadius: 'var(--radius-md)', fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
                    Cash will be collected by the logistics agent. Chain of responsibility limits apply (Max ₹50,000).
                  </div>
                )}
              </div>

              {/* Chain of Responsibility Visual Badge */}
              <div className="card" style={{ marginBottom: '1.5rem', background: '#f8fafc' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 600, fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>
                  <ShieldCheck size={16} color="#059669" />
                  <span>Validation Chain Pipeline (Chain of Responsibility)</span>
                </div>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem', fontSize: '0.75rem' }}>
                  <span style={{ background: '#ecfdf5', color: '#047857', padding: '0.2rem 0.5rem', borderRadius: 4, fontWeight: 600 }}>1. Amount Check</span>
                  <span style={{ color: 'var(--text-muted)' }}>→</span>
                  <span style={{ background: '#ecfdf5', color: '#047857', padding: '0.2rem 0.5rem', borderRadius: 4, fontWeight: 600 }}>2. Customer Validation</span>
                  <span style={{ color: 'var(--text-muted)' }}>→</span>
                  <span style={{ background: '#ecfdf5', color: '#047857', padding: '0.2rem 0.5rem', borderRadius: 4, fontWeight: 600 }}>3. Method Check</span>
                  <span style={{ color: 'var(--text-muted)' }}>→</span>
                  <span style={{ background: '#ecfdf5', color: '#047857', padding: '0.2rem 0.5rem', borderRadius: 4, fontWeight: 600 }}>4. Limit Enforcer</span>
                </div>
              </div>

              {/* Action Buttons */}
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={loading}>
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn btn-primary btn-lg"
                  disabled={loading}
                >
                  {loading ? 'Validating & Processing...' : `Authorize & Pay ₹${shipment.deliveryCost}`}
                </button>
              </div>
            </form>
          </>
        )}
      </div>
    </div>
  );
}
