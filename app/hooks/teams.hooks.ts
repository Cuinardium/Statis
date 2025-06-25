import { getInstitution } from "@/api/institutions.service";
import { createTeam, getTeam } from "@/api/teams.service";
import getIdFromUrl from "@/utils/utils";
import { useMutation, useQueries, useQuery } from "@tanstack/react-query";
import { useSelf } from "./users.hooks";

export function useCreateTeam() {
    return useMutation({ mutationFn: createTeam });
  }

export function useUserTeams() {
  const { data: self, isPending: isPendingSelf } = useSelf();

  const teamIds = self?.teamUrls?.map(getIdFromUrl) ?? [];

  const teamQueries = useQueries({
    queries: teamIds.map(id => ({
      queryKey: ['team', id],
      queryFn: () => getTeam(id),
      enabled: !!id,
    })),
  });

  const isPendingTeams = teamQueries.some(q => q.isPending);
  const teams = teamQueries.map(q => q.data).filter(Boolean);
  const error = teamQueries.find(q => q.error)?.error;

  return {
    teams,
    teamIds,
    isPending: isPendingSelf || isPendingTeams,
    error,
  };
}
