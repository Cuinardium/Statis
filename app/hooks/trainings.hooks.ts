import { TrainingsService } from "@/api/trainings.service";
import { useQuery } from "@tanstack/react-query";
import { useUserInstitution } from "./institutions.hooks";
import { useUserRole } from "./institution-members.hooks";
import { useUserTeams } from "./teams.hooks";

export const useTrainings = () => {
  const { institutionId } = useUserInstitution();
  const { role } = useUserRole();
  const { teamIds, isPending: isPendingTeams } = useUserTeams();

  const isAdmin = role === "ADMIN" || role === "CREATOR";

  return useQuery({
    queryKey: ['trainings', isAdmin ? 'all' : teamIds],
    queryFn: () => TrainingsService.getTrainings(institutionId!, isAdmin ? undefined : teamIds),
    enabled: !!institutionId && (isAdmin || !isPendingTeams),
  });
};