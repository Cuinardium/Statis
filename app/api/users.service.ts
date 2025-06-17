import { useMutation } from '@tanstack/react-query';
import api from '@/lib/axios';


export const registerUser = async (payload: { name: string; birthdate: string }) => {
  const { data } = await api.post('/register', payload);
  return data;
};