import { TeamsService } from "@/api/teams.service";
import getIdFromUrl from "@/utils/utils";
import {
  useMutation,
  useQueries,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";
import { useCurrentUser } from "./users.hooks";

export function useCreateTeam() {
  return useMutation({
    mutationFn: ({ institutionId, name }: { institutionId: number; name: string }) =>
      TeamsService.createTeam(institutionId, { name })
  });
}

export function useTeam(institutionId: number, teamId: number) {
  return useQuery({
    queryKey: ["team", institutionId, teamId],
    queryFn: () => TeamsService.getTeam(institutionId, teamId),
    enabled: !!institutionId && !!teamId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useUpdateTeam() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({
      institutionId,
      teamId,
      data,
    }: {
      institutionId: number;
      teamId: number;
      data: { name: string };
    }) => TeamsService.updateTeam(institutionId, teamId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["teams"] });
      queryClient.invalidateQueries({ queryKey: ["team"] });
    },
  });
}

export function useDeleteTeam() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({
      institutionId,
      teamId,
    }: {
      institutionId: number;
      teamId: number;
    }) => TeamsService.deleteTeam(institutionId, teamId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["teams"] });
      queryClient.invalidateQueries({ queryKey: ["team"] });
    },
  });
}

export function useTeamsByInstitution(
  institutionId: number,
  params?: { page?: number; size?: number; userId?: number },
) {
  return useQuery({
    queryKey: ["teams", institutionId, params],
    queryFn: () => TeamsService.getTeamsByInstitution(institutionId, params),
    enabled: !!institutionId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

// Type predicate to narrow institutionId type
function isValidInstitutionId(id: number | null): id is number {
  return id !== null;
}

// Helper function that takes a validated institutionId
const createTeamQuery = (institutionId: number, teamId: number) => ({
  queryKey: ["team", institutionId, teamId],
  queryFn: () => TeamsService.getTeam(institutionId, teamId),
  enabled: !!teamId,
});

export function useUserTeams() {
  const { data: self, isPending: isPendingSelf } = useCurrentUser();

  const institutionId = self?.institutionUrl
    ? getIdFromUrl(self.institutionUrl)
    : null;
  const teamIds =
    self?.teamUrls
      ?.map(getIdFromUrl)
      .filter((id): id is number => id !== null && id !== undefined) ?? [];

  // Use type predicate to narrow the type
  const hasValidInstitutionId = isValidInstitutionId(institutionId);
  const teamQueries = useQueries({
    queries:
      hasValidInstitutionId && teamIds.length > 0
        ? teamIds.map((teamId) => {
            const safeInstitutionId = institutionId as number;
            return createTeamQuery(safeInstitutionId, teamId as number);
          })
        : [],
  });

  const isPendingTeams = teamQueries.some((q) => q.isPending);
  const teams = teamQueries.map((q) => q.data).filter(Boolean);
  const error = teamQueries.find((q) => q.error)?.error;

  return {
    teams,
    teamIds,
    institutionId,
    isPending: isPendingSelf || isPendingTeams,
    error,
  };
}
