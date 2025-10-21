import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter as Router } from 'react-router-dom';
import { AuthProvider } from './contexts/AuthContext'; // Import the new provider
import App from './App.jsx';
import './index.css'; // This will be our global CSS reset

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <Router>
      <AuthProvider> {/* Wrap the entire App in the AuthProvider */}
        <App />
      </AuthProvider>
    </Router>
  </React.StrictMode>
);