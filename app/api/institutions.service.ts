import api from '@/lib/axios';


export const createInstitution = async (payload: { name: string }) => {
  const { data } = await api.post('/institutions', payload);
  return data;
};