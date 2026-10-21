import React from 'react';

const STATUS_CONFIG = {
  CREATED: { label: 'Created', bg: 'var(--status-created-bg)', color: 'var(--status-created-text)' },
  PAYMENT_PENDING: { label: 'Payment Pending', bg: 'var(--status-pending-bg)', color: 'var(--status-pending-text)' },
  PAID: { label: 'Paid', bg: 'var(--status-paid-bg)', color: 'var(--status-paid-text)' },
  CONFIRMED: { label: 'Confirmed', bg: 'var(--status-confirmed-bg)', color: 'var(--status-confirmed-text)' },
  ASSIGNED: { label: 'Assigned', bg: 'var(--primary-100)', color: 'var(--primary-700)' },
  PICKED_UP: { label: 'Picked Up', bg: 'var(--primary-100)', color: 'var(--primary-700)' },
  IN_TRANSIT: { label: 'In Transit', bg: 'var(--status-transit-bg)', color: 'var(--status-transit-text)' },
  OUT_FOR_DELIVERY: { label: 'Out for Delivery', bg: 'var(--status-delivery-bg)', color: 'var(--status-delivery-text)' },
  DELIVERED: { label: 'Delivered', bg: 'var(--status-delivered-bg)', color: 'var(--status-delivered-text)' },
  CANCELLED: { label: 'Cancelled', bg: 'var(--status-failed-bg)', color: 'var(--status-failed-text)' },
  DELIVERY_FAILED: { label: 'Delivery Failed', bg: 'var(--status-failed-bg)', color: 'var(--status-failed-text)' },
  PAYMENT_FAILED: { label: 'Payment Failed', bg: 'var(--status-failed-bg)', color: 'var(--status-failed-text)' },
};

export default function StatusBadge({ status }) {
  const normalized = (status || 'CREATED').toUpperCase();
  const config = STATUS_CONFIG[normalized] || {
    label: status,
    bg: 'var(--status-created-bg)',
    color: 'var(--status-created-text)',
  };

  const isAnimated = normalized === 'IN_TRANSIT' || normalized === 'OUT_FOR_DELIVERY';

  return (
    <span
      className={`status-badge ${isAnimated ? normalized.toLowerCase() : ''}`}
      style={{ backgroundColor: config.bg, color: config.color }}
    >
      <span className="status-dot" />
      {config.label}
    </span>
  );
}
