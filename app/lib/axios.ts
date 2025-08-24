// lib/axios.ts
import { logger } from '@/utils/logger';
import axios from 'axios';
import { getAuth, signOut } from 'firebase/auth';

const api = axios.create({
  baseURL: process.env.EXPO_PUBLIC_API_BASE_URL,
});

api.interceptors.request.use(
  async (config) => {
    const auth = getAuth();
    const user = auth.currentUser;

    if (user) {
      const token = await user.getIdToken();
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor to handle 401 errors
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      // Sign out the user on 401 error
      const auth = getAuth();
      await signOut(auth);
    }
    return Promise.reject(error);
  }
);

export default api;
