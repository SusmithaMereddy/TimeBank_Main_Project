import React, { useState } from 'react';
import OfferList from '../components/OfferList';
import CreateOfferForm from '../components/CreateOfferForm';

const DashboardPage = () => {
  const [offerListKey, setOfferListKey] = useState(0);
  const [isFormVisible, setIsFormVisible] = useState(false);

  // This function is passed to the form.
  // It handles refreshing the offer list and hiding the form on success.
  const handleOfferCreated = () => {
    setOfferListKey(prevKey => prevKey + 1);
    
    // We add a delay so the user can see the "Success!" message before the form disappears.
    setTimeout(() => {
      setIsFormVisible(false);
    }, 1500);
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <div className="page-header-title">
          <h1>TimeBank Dashboard</h1>
          <p>Offer your skills or request help from the community.</p>
        </div>
        
        <div className="page-header-actions">
          {/* This button is only visible when the form is hidden */}
          {!isFormVisible && (
            <button 
              onClick={() => setIsFormVisible(true)} 
              className="btn btn-primary"
            >
              + Create a New Offer
            </button>
          )}
        </div>
      </div>
      
      {/* The form wrapper is only rendered when isFormVisible is true */}
      {isFormVisible && (
        <div className="create-offer-form-wrapper">
          {/* 
            The CreateOfferForm component now handles its own "Cancel" button.
            We just need to pass it the function to call when "Cancel" is clicked.
          */}
          <CreateOfferForm 
            onOfferCreated={handleOfferCreated} 
            onCancel={() => setIsFormVisible(false)} 
          />
        </div>
      )}
      
      <hr className="divider" />

      <div className="offer-list-section">
        {/* The key is used to force a re-render when a new offer is created */}
        <OfferList key={offerListKey} />
      </div>
    </div>
  );
};

export default DashboardPage;