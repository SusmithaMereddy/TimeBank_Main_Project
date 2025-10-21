import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { 
  FaUser, 
  FaEnvelope, 
  FaCoins, 
  FaTools, 
  FaEdit, 
  FaSave, 
  FaTimes, 
  FaHistory, 
  FaChevronDown, 
  FaChevronUp 
} from 'react-icons/fa';
import TransactionHistory from '../components/TransactionHistory';

const ProfilePage = () => {
  const [user, setUser] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  const [skills, setSkills] = useState('');
  const [isEditing, setIsEditing] = useState(false);
  const [updateMessage, setUpdateMessage] = useState('');
  const [updateError, setUpdateError] = useState('');
  
  const [isHistoryVisible, setIsHistoryVisible] = useState(false);

  // Fetches the user's profile data when the component loads
  useEffect(() => {
    const fetchUserProfile = async () => {
      setIsLoading(true);
      try {
        const response = await api.get('/users/me');
        setUser(response.data);
        setSkills(response.data.skills || '');
      } catch (err) {
        setError('Could not fetch user profile.');
        console.error(err);
      } finally {
        setIsLoading(false);
      }
    };

    fetchUserProfile();
  }, []); // The empty array ensures this runs only once

  // Handles the submission of the updated skills form
  const handleSkillsUpdate = async (e) => {
    e.preventDefault();
    setUpdateMessage('');
    setUpdateError('');
    try {
      const response = await api.put('/users/me', { skills });
      setUser(response.data); // Update user state with the latest data from the server
      setUpdateMessage('Skills updated successfully!');
      setIsEditing(false); // Hide the form on success
    } catch (err) {
      setUpdateError('Failed to update skills.');
    }
  };

  // Guard Clause 1: Show a loading message while fetching data
  if (isLoading) {
    return <div className="page-container"><p>Loading profile...</p></div>;
  }

  // Guard Clause 2: Show an error message if the API call fails
  if (error) {
    return <div className="page-container"><p className="error-message">{error}</p></div>;
  }
  
  // Guard Clause 3: Prevent crashing if user data is somehow still null
  if (!user) {
    return <div className="page-container"><p>Could not load user data.</p></div>;
  }

  // If all data is loaded, render the full page
  return (
    <div className="page-container">
      <div className="profile-page-header">
        <h1>My Profile</h1>
      </div>
      
      <div className="profile-card">
        {/* Section for basic user info */}
        <div className="profile-info">
          <div className="info-item">
            <span className="info-label"><FaUser className="info-icon" /> Username</span>
            <span className="info-value">{user.username}</span>
          </div>
          <div className="info-item">
            <span className="info-label"><FaEnvelope className="info-icon" /> Email</span>
            <span className="info-value">{user.email}</span>
          </div>
          <div className="info-item time-balance">
            <span className="info-label"><FaCoins className="info-icon" /> Time Balance</span>
            <span className="info-value balance-amount">{user.timeBalance} <span>credits</span></span>
          </div>
        </div>

        {/* Section for user's skills */}
        <div className="profile-skills">
          <div className="skills-header">
            <h2><FaTools className="info-icon" /> My Skills</h2>
            {!isEditing && (
              <button onClick={() => setIsEditing(true)} className="btn-edit-skills">
                <FaEdit /> Edit
              </button>
            )}
          </div>
          {!isEditing ? (
            <p className="skills-display">{skills || "You haven't added any skills yet."}</p>
          ) : (
            <form onSubmit={handleSkillsUpdate} className="skills-form">
              <textarea
                value={skills}
                onChange={(e) => setSkills(e.target.value)}
                placeholder="e.g., Gardening, Web Development, Tutoring..."
                rows="4"
              />
              <div className="skills-form-actions">
                <button type="submit" className="btn btn-success"><FaSave /> Save</button>
                <button type="button" onClick={() => setIsEditing(false)} className="btn btn-secondary"><FaTimes /> Cancel</button>
              </div>
            </form>
          )}
          {updateMessage && <p className="success-message">{updateMessage}</p>}
          {updateError && <p className="error-message">{updateError}</p>}
        </div>

        {/* Footer section inside the card for the history toggle button */}
        <div className="profile-card-footer">
          <button 
            onClick={() => setIsHistoryVisible(!isHistoryVisible)} 
            className="history-toggle-button"
          >
            {isHistoryVisible ? <FaChevronUp /> : <FaChevronDown />}
            {isHistoryVisible ? 'Hide Transaction History' : 'Show Transaction History'}
          </button>
        </div>
      </div>

      {/* Conditionally render the TransactionHistory component below the card */}
      {isHistoryVisible && (
        <div className="history-section">
          <TransactionHistory />
        </div>
      )}
    </div>
  );
};

export default ProfilePage;