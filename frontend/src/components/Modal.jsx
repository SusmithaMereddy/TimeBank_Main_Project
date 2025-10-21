import React from 'react';
import { useNavigate } from 'react-router-dom';

const Modal = ({ children }) => {
  const navigate = useNavigate();

  // This function closes the modal by navigating back to the home page
  const closeModal = (e) => {
    // Only close if the click is on the background overlay itself
    if (e.target.className === 'modal-overlay') {
      navigate('/');
    }
  };

  return (
    <div className="modal-overlay" onClick={closeModal}>
      <div className="modal-content">
        {children}
      </div>
    </div>
  );
};

export default Modal;