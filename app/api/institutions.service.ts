import api from '@/lib/axios';


export const createInstitution = async (payload: { name: string }) => {
  const { data } = await api.post('/institutions', payload);
  return data;
};

export const getInstitution = async (id: number) => {
    const {data} = await api.get(`/institutions/${id}`)
    console.log(data);
    return data;
}