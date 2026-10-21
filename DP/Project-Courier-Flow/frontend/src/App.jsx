import React, { useState, useEffect } from 'react';
import Navbar from './components/Navbar';
import Sidebar from './components/Sidebar';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import CreateShipment from './pages/CreateShipment';
import Payment from './pages/Payment';
import Tracking from './pages/Tracking';
import AdminDashboard from './pages/AdminDashboard';
import { authService } from './services/authService';

export default function App() {
  const [user, setUser] = useState(() => authService.getCurrentUser());
  const [activeTab, setActiveTab] = useState(() => {
    const u = authService.getCurrentUser();
    return u?.role === 'ADMIN' ? 'admin' : 'dashboard';
  });

  const [activePaymentShipment, setActivePaymentShipment] = useState(null);
  const [activeTrackingNumber, setActiveTrackingNumber] = useState('CF100052');

  const handleLoginSuccess = (loggedInUser) => {
    setUser(loggedInUser);
    setActiveTab(loggedInUser.role === 'ADMIN' ? 'admin' : 'dashboard');
  };

  const handleLogout = () => {
    authService.logout();
    setUser(null);
    setActiveTab('dashboard');
  };

  const handleShipmentCreated = (newShipment) => {
    setActivePaymentShipment(newShipment);
    setActiveTab('payment');
  };

  const handlePaymentSuccess = (trackingNumber) => {
    setActiveTrackingNumber(trackingNumber);
    setActivePaymentShipment(null);
    setActiveTab('track');
  };

  const handleTrackShipment = (trackingNumber) => {
    setActiveTrackingNumber(trackingNumber);
    setActiveTab('track');
  };

  const handleSelectShipmentForPayment = (shipment) => {
    setActivePaymentShipment(shipment);
    setActiveTab('payment');
  };

  if (!user) {
    return <Login onLoginSuccess={handleLoginSuccess} />;
  }

  return (
    <div className="app-container">
      <Sidebar
        user={user}
        activeTab={activeTab}
        onSelectTab={setActiveTab}
      />

      <div className="main-content">
        <Navbar
          user={user}
          currentTab={activeTab}
          onLogout={handleLogout}
          onNavigate={setActiveTab}
        />

        {activeTab === 'dashboard' && (
          <Dashboard
            user={user}
            onNavigate={setActiveTab}
            onSelectShipmentForPayment={handleSelectShipmentForPayment}
            onTrackShipment={handleTrackShipment}
          />
        )}

        {activeTab === 'create' && (
          <CreateShipment
            user={user}
            onShipmentCreated={handleShipmentCreated}
          />
        )}

        {activeTab === 'payment' && (
          <Payment
            shipment={activePaymentShipment}
            onPaymentSuccess={handlePaymentSuccess}
            onCancel={() => setActiveTab(user.role === 'ADMIN' ? 'admin' : 'dashboard')}
          />
        )}

        {activeTab === 'track' && (
          <Tracking
            initialTrackingNumber={activeTrackingNumber}
          />
        )}

        {activeTab === 'admin' && (
          <AdminDashboard
            user={user}
            onTrackShipment={handleTrackShipment}
          />
        )}
      </div>
    </div>
  );
}
