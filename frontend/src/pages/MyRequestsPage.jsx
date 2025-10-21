import React from 'react';
import IncomingRequests from '../components/IncomingRequests';
import OutgoingRequests from '../components/OutgoingRequests';

const MyRequestsPage = () => {
  return (
    // We use the page-container for consistent padding and max-width
    <div className="page-container">
      
      {/* The main title and subtitle have been REMOVED */}
      
      <div className="requests-layout">
        <div className="requests-column">
          {/* We will add the title back inside the component itself */}
          <IncomingRequests />
        </div>
        <div className="requests-column">
          <OutgoingRequests />
        </div>
      </div>
    </div>
  );
};

export default MyRequestsPage;