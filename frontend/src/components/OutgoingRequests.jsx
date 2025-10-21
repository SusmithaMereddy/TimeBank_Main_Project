import React, { useState, useEffect } from 'react';
import api from '../services/api';

const OutgoingRequests = () => {
  const [requests, setRequests] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  const fetchOutgoingRequests = async () => {
    try {
      const response = await api.get('/requests/outgoing');
      setRequests(response.data);
    } catch (err) {
      setError('Could not fetch your outgoing requests.');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchOutgoingRequests();
  }, []);

  const handleComplete = async (requestId) => {
    if (window.confirm('Are you sure this service has been completed? This will transfer your time credits.')) {
      try {
        await api.put(`/requests/${requestId}/complete`);
        fetchOutgoingRequests(); // Refresh the list
      } catch (err) {
        alert('Failed to mark as complete. The service must be in an ACCEPTED state.');
      }
    }
  };

  if (isLoading) return <p>Loading your outgoing requests...</p>;
  if (error) return <p className="error-message">{error}</p>;

  return (
    <div className="requests-container">
      <h3 className="requests-column-title">My Outgoing Requests</h3>
      {requests.length === 0 ? (
        <p>You have not made any requests yet.</p>
      ) : (
        <ul className="requests-list">
          {requests.map(req => (
            <li key={req.id} className={`request-item status-border-${req.status.toLowerCase()}`}>
              
              {/* Main content area of the card */}
              <div className="request-item-content">
                <div className="request-title">{req.timeOffer.title}</div>
                
                {/* A flex container for the meta info and actions */}
                <div className="request-item-body">
                  <div className="request-meta">
                    <span>Offered by: <strong>{req.offerer.username}</strong></span>
                    <span>Status: <span className={`status status-${req.status.toLowerCase()}`}>{req.status}</span></span>
                  </div>

                  {/* The "Complete" button only shows for ACCEPTED requests */}
                  {req.status === 'ACCEPTED' && (
                    <div className="request-actions">
                      <button onClick={() => handleComplete(req.id)} className="btn btn-primary btn-small">Mark as Complete</button>
                    </div>
                  )}
                </div>
              </div>

            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default OutgoingRequests;