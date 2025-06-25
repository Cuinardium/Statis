import api from '@/lib/axios';


export const createTeam = async ({name, institutionId}: { name: string;institutionId : string }) => {
  const { data } = await api.post(`/institutions/${institutionId}/teams`, {
    name
  });
  return data;
};

export const getTeam = async ({teamId, institutionId} : {teamId: number, institutionId: string}) => {
  const {data} = await api.get(`/institutions/${institutionId}/teams/${teamId}`)
}
