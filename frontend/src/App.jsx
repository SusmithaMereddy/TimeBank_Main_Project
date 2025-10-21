import React from 'react';
import MyRequestsPage from './pages/MyRequestsPage'; 
import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './contexts/AuthContext';

// Import all necessary components and pages
import Navbar from './components/Navbar';
import Modal from './components/Modal';
import Login from './components/Login';
import SignUp from './components/SignUp';
import HomePage from './pages/HomePage';
import DashboardPage from './pages/DashboardPage';
import ProfilePage from './pages/ProfilePage';
import './App.css'; // The main stylesheet

// PrivateRoute now uses the useAuth hook
const PrivateRoute = ({ children }) => {
  const { token } = useAuth();
  return token ? children : <Navigate to="/login" />;
};

function App() {
  return (
    <div className="app-container">
      <Navbar /> {/* Navbar no longer needs props passed to it */}
      <main className="main-content">
        <Routes>
          <Route path="/" element={<HomePage />}>
            {/* Login no longer needs props passed to it */}
            <Route path="login" element={<Modal><Login /></Modal>} />
            <Route path="signup" element={<Modal><SignUp /></Modal>} />
          </Route>

          <Route path="/dashboard" element={<PrivateRoute><DashboardPage /></PrivateRoute>} />
          <Route path="/profile" element={<PrivateRoute><ProfilePage /></PrivateRoute>} />
          <Route path="/requests" element={<PrivateRoute><MyRequestsPage /></PrivateRoute>} />
        </Routes>
      </main>
    </div>
  );
}

export default App;