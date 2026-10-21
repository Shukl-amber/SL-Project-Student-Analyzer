import React from 'react';
import { Check, Circle } from 'lucide-react';

const STANDARD_STEPS = [
  { key: 'CREATED', label: 'Shipment Created' },
  { key: 'PAID', label: 'Payment Confirmed' },
  { key: 'ASSIGNED', label: 'Shipment Assigned' },
  { key: 'PICKED_UP', label: 'Picked Up by Courier' },
  { key: 'IN_TRANSIT', label: 'In Transit' },
  { key: 'OUT_FOR_DELIVERY', label: 'Out for Delivery' },
  { key: 'DELIVERED', label: 'Delivered' },
];

export default function ShipmentTimeline({ currentStatus, history = [] }) {
  const normalized = (currentStatus || 'CREATED').toUpperCase();

  // Find index of current status in progression
  const currentIndex = STANDARD_STEPS.findIndex(s => s.key === normalized);

  // Map history to find timestamps
  const historyMap = {};
  if (Array.isArray(history)) {
    history.forEach(h => {
      if (h.newStatus) {
        historyMap[h.newStatus.toUpperCase()] = h.changedAt;
      }
    });
  }

  const formatTime = (ts) => {
    if (!ts) return null;
    try {
      const d = new Date(ts);
      return d.toLocaleDateString('en-IN', {
        day: 'numeric',
        month: 'short',
        hour: '2-digit',
        minute: '2-digit'
      });
    } catch {
      return ts;
    }
  };

  return (
    <div className="timeline">
      {STANDARD_STEPS.map((step, idx) => {
        const isCompleted = currentIndex >= 0 && idx < currentIndex;
        const isActive = idx === currentIndex;
        const timestamp = historyMap[step.key];

        let stepClass = 'timeline-step';
        if (isCompleted) stepClass += ' completed';
        else if (isActive) stepClass += ' active';

        return (
          <div key={step.key} className={stepClass}>
            <div className="timeline-icon">
              {isCompleted ? (
                <Check size={12} strokeWidth={3} />
              ) : isActive ? (
                <Circle size={8} fill="currentColor" />
              ) : (
                <Circle size={8} />
              )}
            </div>
            <div className="timeline-content">
              <div className="timeline-title" style={{
                color: isActive ? 'var(--primary-600)' : isCompleted ? 'var(--text-primary)' : 'var(--text-muted)',
                fontWeight: isActive ? 700 : isCompleted ? 600 : 500
              }}>
                {step.label}
              </div>
              {timestamp && (
                <div className="timeline-time">
                  {formatTime(timestamp)}
                </div>
              )}
            </div>
          </div>
        );
      })}
    </div>
  );
}
