import React, { useState, useEffect } from 'react';
import api from '../services/api';

const IncomingRequests = () => {
  const [requests, setRequests] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  const fetchIncomingRequests = async () => {
    try {
      const response = await api.get('/requests/incoming');
      setRequests(response.data);
    } catch (err) {
      setError('Could not fetch incoming requests.');
    } finally {
      if (isLoading) {
        setIsLoading(false);
      }
    }
  };

  useEffect(() => {
    fetchIncomingRequests();
  }, []);

  const handleAction = async (action, requestId) => {
    if (action === 'reject') {
      if (!window.confirm('Are you sure you want to reject this request?')) {
        return;
      }
    }
    try {
      await api.put(`/requests/${requestId}/${action}`);
      fetchIncomingRequests();
    } catch (err) {
      alert(`Failed to ${action} request. Please try again.`);
    }
  };

  if (isLoading) return <p>Loading incoming requests...</p>;
  if (error) return <p className="error-message">{error}</p>;

  return (
    <div className="requests-container">
      <h3 className="requests-column-title">Incoming Requests</h3>
      {requests.length === 0 ? (
        <p>You have no incoming service requests.</p>
      ) : (
        <ul className="requests-list">
          {requests.map(req => (
            <li key={req.id} className={`request-item status-border-${req.status.toLowerCase()}`}>
              
              {/* THIS IS THE NEW STRUCTURE */}
              <div className="request-item-content">
                <div className="request-title">{req.timeOffer.title}</div>
                
                {/* A new flex container for the meta info and actions */}
                <div className="request-item-body">
                  <div className="request-meta">
                    <span>Requested by: <strong>{req.requester.username}</strong></span>
                    <span>Status: <span className={`status status-${req.status.toLowerCase()}`}>{req.status}</span></span>
                  </div>
                  
                  {/* Actions are now inside this flex container */}
                  {req.status === 'PENDING' && (
                    <div className="request-actions">
                      <button onClick={() => handleAction('accept', req.id)} className="btn btn-success btn-small">Accept</button>
                      <button onClick={() => handleAction('reject', req.id)} className="btn btn-danger btn-small">Reject</button>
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

export default IncomingRequests;