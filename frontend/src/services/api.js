import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api', // The base URL of your Spring Boot backend
});

// This is a CRITICAL piece of code.
// It's an "interceptor" that automatically adds the JWT token
// to the 'Authorization' header of every single API request you make.
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      // Make sure the header value is formatted as "Bearer <token>"
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

export default api;