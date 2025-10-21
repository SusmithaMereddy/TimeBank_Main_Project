import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext'; // Import the hook

const Navbar = () => {
  const { token, logout } = useAuth(); // Get state and functions directly from context

  return (
    <nav className="navbar">
      <Link to={token ? "/dashboard" : "/"} className="nav-brand">TimeBank</Link>
      <div className="nav-links">
        {token ? (
          <>
            <Link to="/dashboard">Dashboard</Link>
            <Link to="/requests">My Requests</Link>
            <Link to="/profile">Profile</Link>
            <button onClick={logout} className="nav-logout-btn">Logout</button>
          </>
        ) : (
          <>
            <Link to="/login">Login</Link>
            <Link to="/signup">Sign Up</Link>
          </>
        )}
      </div>
    </nav>
  );
};

export default Navbar;