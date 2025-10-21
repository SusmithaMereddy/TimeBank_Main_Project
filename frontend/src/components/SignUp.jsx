import React, { useState } from 'react';
import api from '../services/api';

const SignUp = () => {
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  // ... (imports and state are the same)

  const handleSignUp = async (e) => {
    e.preventDefault();
    setError('');
    setMessage('');

    try {
      await api.post('/auth/signup', { username, email, password });
      setMessage('Registration successful! You can now log in.');
    } catch (err) {
      // Check if a specific response error exists in the 'data' field
      if (err.response && err.response.data) {
        // Backend sends the error as a plain string in the data field
        setError(err.response.data);
      } else {
        // Fallback for generic network errors
        setError('Registration failed. Please try again.');
      }
      // --------------------
      console.error('Sign up failed:', err);
    }
  };

  return (
    // Use the new, more structured classes
    <div className="auth-form-container">
      <form onSubmit={handleSignUp}>
        <h2>Sign Up</h2>
        <div className="form-group">
          <label htmlFor="signup-username">Username</label>
          <input id="signup-username" type="text" value={username} onChange={(e) => setUsername(e.target.value)} required />
        </div>
        <div className="form-group">
          <label htmlFor="signup-email">Email</label>
          <input id="signup-email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        </div>
        <div className="form-group">
          <label htmlFor="signup-password">Password</label>
          <input id="signup-password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        </div>
        {error && <p className="error-message">{error}</p>}
        {message && <p className="success-message">{message}</p>}
        <button type="submit" className="form-button">Sign Up</button>
      </form>
    </div>
  );
};

export default SignUp;