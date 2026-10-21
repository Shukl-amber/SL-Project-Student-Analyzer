import { request } from './api';

export const notificationService = {
  async getUserNotifications(userId) {
    return request(`/notifications/user/${userId}`);
  },

  async markAsRead(notificationId) {
    return request(`/notifications/${notificationId}/read`, {
      method: 'PUT',
    });
  },
};
