import api from '@/lib/axios';


export const registerUser = async (payload: { name: string; birthDate: string }) => {
  const { data } = await api.post('/users', payload);
  return data;
};

export const getSelf = async () => {
  const {data} = await api.get('/users/me');
  return data;
}