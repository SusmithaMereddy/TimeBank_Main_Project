import React, { useState } from 'react';
import api from '../services/api';

const CreateOfferForm = ({ onOfferCreated, onCancel }) => {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [category, setCategory] = useState('');
  const [duration, setDuration] = useState(60);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);
    setError('');
    setSuccess('');

    try {
      const offerData = { title, description, category, duration: parseInt(duration) };
      await api.post('/offers', offerData);
      
      setSuccess('Offer created successfully!');
      
      setTitle('');
      setDescription('');
      setCategory('');
      setDuration(60);

      // Notify parent after a delay to show the success message
      setTimeout(() => {
        if (onOfferCreated) {
          onOfferCreated();
        }
      }, 1500);

    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create offer.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="create-offer-container">
      <h2>Create a New Offer</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="title">Title</label>
          <input
            id="title"
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="e.g., 1 Hour of Garden Weeding"
            required
          />
        </div>
        <div className="form-group">
          <label htmlFor="description">Description</label>
          <textarea
            id="description"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Describe the service you are offering."
            rows="4"
          />
        </div>
        <div className="form-group">
          <label htmlFor="category">Category</label>
          <input
            id="category"
            type="text"
            value={category}
            onChange={(e) => setCategory(e.target.value)}
            placeholder="e.g., Home & Garden"
            required
          />
        </div>
        <div className="form-group">
          <label htmlFor="duration">Duration (in credits)</label>
          <input
            id="duration"
            type="number"
            value={duration}
            onChange={(e) => setDuration(e.target.value)}
            min="1"
            required
          />
        </div>
        {error && <p className="error-message">{error}</p>}
        {success && <p className="success-message">{success}</p>}
        
        <div className="form-actions">
          <button type="button" className="btn btn-secondary" onClick={onCancel}>
            Cancel
          </button>
          <button type="submit" className="form-button" disabled={isLoading}>
            {isLoading ? 'Submitting...' : 'Create Offer'}
          </button>
        </div>
      </form>
    </div>
  );
};

export default CreateOfferForm;