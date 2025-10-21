import React, { useState, useEffect } from 'react';
import api from '../services/api';
// Import icons for clear visual feedback
import { FaArrowUp, FaArrowDown } from 'react-icons/fa';

const TransactionHistory = () => {
  const [transactions, setTransactions] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchHistory = async () => {
      try {
        const response = await api.get('/transactions/me');
        setTransactions(response.data);
      } catch (err) {
        setError('Could not fetch transaction history.');
        console.error(err);
      } finally {
        setIsLoading(false);
      }
    };
    fetchHistory();
  }, []);

  if (isLoading) return <p>Loading transaction history...</p>;
  if (error) return <p className="error-message">{error}</p>;

  return (
    <div className="transaction-history-container">
      <h2>Transaction History</h2>
      {transactions.length === 0 ? (
        <div className="no-transactions">
          <p>You have no transactions yet.</p>
          <span>Start by offering or requesting a service!</span>
        </div>
      ) : (
        <table className="transaction-table">
          <thead>
            <tr>
              <th className="th-date">Date & Time</th>
              <th>Description</th>
              <th className="th-amount">Credits</th>
            </tr>
          </thead>
          <tbody>
            {transactions.map(tx => (
              <tr key={tx.id}>
                {/* Now uses toLocaleString() to show the full timestamp */}
                <td className="td-date">{new Date(tx.transactionDate).toLocaleString()}</td>
                <td>{tx.description}</td>
                {/* Dynamically assigns 'amount-earned' (green) or 'amount-spent' (red) */}
                <td className={tx.amount > 0 ? 'amount-earned' : 'amount-spent'}>
                  {tx.amount > 0 ? (
                    <><FaArrowUp className="tx-icon" /> +{tx.amount}</>
                  ) : (
                    <><FaArrowDown className="tx-icon" /> {tx.amount}</>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
};

export default TransactionHistory;