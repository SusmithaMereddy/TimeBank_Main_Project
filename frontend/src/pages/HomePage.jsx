import React from 'react';
import { Outlet } from 'react-router-dom';

const HomePage = () => {
  return (
    <div className="homepage-container">
      {/* This is the background content */}
      <div className="hero-section">
        <h1>Welcome to the TimeBank Platform</h1>
        <p>Trade your time and skills with members of your community.</p>
      </div>

      {/* This Outlet will render our nested routes (the login/signup modals) */}
      <Outlet />
    </div>
  );
};

export default HomePage;