import { TrainingsService } from "@/api/trainings.service";
import { useQuery } from "@tanstack/react-query";
import { useUserInstitution } from "./institutions.hooks";

export const useTrainings = (teamIds?: number[]) => {
  const { institutionId } = useUserInstitution();

  return useQuery({
    queryKey: ['trainings', teamIds],
    queryFn: () => TrainingsService.getTrainings(institutionId!, teamIds),
  });
};