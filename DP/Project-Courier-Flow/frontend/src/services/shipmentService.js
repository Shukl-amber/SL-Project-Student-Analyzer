import { request } from './api';

export const shipmentService = {
  // Live tier cost calculation via Abstract Factory
  async calculateCost(weight, deliveryType) {
    return request('/shipments/calculate-cost', {
      method: 'POST',
      body: JSON.stringify({ weight, deliveryType }),
    });
  },

  // Create new shipment
  async createShipment(shipmentData) {
    return request('/shipments', {
      method: 'POST',
      body: JSON.stringify(shipmentData),
    });
  },

  // Public/Customer tracking by tracking number
  async trackShipment(trackingNumber) {
    return request(`/shipments/track/${encodeURIComponent(trackingNumber)}`);
  },

  // Customer shipments list
  async getCustomerShipments(customerId) {
    return request(`/shipments/customer/${customerId}`);
  },

  // Admin: Get all shipments with search and status filter
  async getAllShipments(search = '', status = 'ALL') {
    const params = new URLSearchParams();
    if (search) params.append('search', search);
    if (status && status !== 'ALL') params.append('status', status);
    return request(`/shipments?${params.toString()}`);
  },

  // Admin: Update shipment status (Protected by Proxy Pattern)
  async updateStatus(shipmentId, status) {
    return request(`/shipments/${shipmentId}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    });
  },

  // Admin: Get dashboard analytics
  async getAnalytics() {
    return request('/shipments/analytics');
  },

  // Process payment for shipment (Factory Method + Chain of Responsibility)
  async processPayment(shipmentId, paymentMethod, amount) {
    return request('/payments', {
      method: 'POST',
      body: JSON.stringify({ shipmentId, paymentMethod, amount }),
    });
  },
};
