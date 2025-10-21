import React, { useState, useEffect } from 'react';
import api from '../services/api';

const OfferList = () => {
  const [offers, setOffers] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');
  
  // NEW STATE: To track the status of individual request submissions
  const [requestStatus, setRequestStatus] = useState({});

  const fetchOffers = async () => {
    setIsLoading(true);
    try {
      const response = await api.get('/offers');
      setOffers(response.data);
    } catch (err) {
      setError('Could not fetch offers. Please try again later.');
      console.error(err);
    } finally {
      setIsLoading(false);
    }
  };
  
  useEffect(() => {
    fetchOffers();
  }, []);

  // NEW FUNCTION: Handles the "Request" button click
  const handleRequest = async (offerId) => {
    // Set the status for this specific offer to 'loading'
    setRequestStatus(prev => ({ ...prev, [offerId]: { loading: true } }));

    try {
      // Make the API call to the backend endpoint
      await api.post(`/requests/offer/${offerId}`);

      // On success, update the status to show a success message
      setRequestStatus(prev => ({ ...prev, [offerId]: { success: 'Request sent!' } }));

      // OPTIONAL but recommended: Refresh the whole list after a successful request
      // This will make the newly requested offer disappear from the "Available" list
      setTimeout(() => {
        fetchOffers();
        setRequestStatus({}); // Clear all statuses after refresh
      }, 2000); // Wait 2 seconds before refreshing to let user see the success message

    } catch (err) {
      // On failure, update the status to show an error message
      const errorMessage = err.response?.data?.message || 'Failed to send request.';
      setRequestStatus(prev => ({ ...prev, [offerId]: { error: errorMessage } }));
      console.error('Request failed:', err);
    }
  };


  if (isLoading) {
    return <p>Loading available offers...</p>;
  }

  if (error) {
    return <p style={{ color: 'red' }}>{error}</p>;
  }

  return (
    <div className="offer-list-container">
      <h2>Available Offers</h2>
      {offers.length === 0 ? (
        <p>No offers available at the moment. Why not create one?</p>
      ) : (
        <ul className="offer-list">
          {offers.map((offer) => {
            const status = requestStatus[offer.id] || {};
            return (
              <li key={offer.id} className="offer-item">
                <div className="offer-item-content">
                  <h3>{offer.title}</h3>
                  <p>{offer.description}</p>
                  <div className="offer-details">
                    <span><strong>Category:</strong> {offer.category}</span>
                    <span><strong>Duration:</strong> {offer.duration} credits</span>
                    <span><strong>Offered by:</strong> {offer.user.username}</span>
                  </div>
                </div>
                
                {/* NEW BUTTON & STATUS LOGIC */}
                <div className="offer-item-action">
                  <button 
                    onClick={() => handleRequest(offer.id)}
                    disabled={status.loading || status.success}
                    className="request-btn"
                  >
                    {status.loading ? 'Sending...' : 'Request Service'}
                  </button>
                  {status.success && <p className="success-message-inline">{status.success}</p>}
                  {status.error && <p className="error-message-inline">{status.error}</p>}
                </div>
              </li>
            );
          })}
        </ul>
      )}
    </div>
  );
};

export default OfferList;