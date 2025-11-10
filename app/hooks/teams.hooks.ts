import { TeamsService } from "@/api/teams.service";
import getIdFromUrl from "@/utils/utils";
import {
  useMutation,
  useQueries,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";
import { useCurrentUser } from "./users.hooks";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { MUTATION_KEYS } from "@/constants/MutationKeys";

export function useCreateTeam(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.createTeam,
    mutationFn: ({ institutionId, name }: { institutionId: number; name: string }) =>
      TeamsService.createTeam(institutionId, { name }),
    onSuccess: (_, variables) => {
      // Invalidate teams cache to refresh the list
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.currentUser });
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.teams(variables.institutionId) });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useTeam(institutionId: number, teamId: number) {
  return useQuery({
    queryKey: QUERY_KEYS.team(institutionId, teamId),
    queryFn: () => TeamsService.getTeam(institutionId, teamId),
    enabled: !!institutionId && !!teamId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useUpdateTeam(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.updateTeam,
    mutationFn: ({
      institutionId,
      teamId,
      data,
    }: {
      institutionId: number;
      teamId: number;
      data: { name: string };
    }) => TeamsService.updateTeam(institutionId, teamId, data),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.teams(variables.institutionId) });
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.team(variables.institutionId, variables.teamId) });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useTeamsByIds(institutionId: number | null, teamIds: number[]) {
    // Make sure we only include valid team IDs
    const uniqueIds = Array.from(new Set(teamIds)).filter(Boolean).sort((a, b) => a - b);

    // Helper type guard
    const hasValidInstitutionId = institutionId !== null && institutionId !== undefined;

    // Build React Query queries
    const teamQueries = useQueries({
        queries:
            hasValidInstitutionId && uniqueIds.length > 0
                ? uniqueIds.map((teamId) => ({
                    queryKey: QUERY_KEYS.team(institutionId!, teamId),
                    queryFn: () => TeamsService.getTeam(institutionId!, teamId),
                    enabled: !!institutionId && !!teamId,
                    staleTime: 1000 * 60 * 5, // 5 minutes
                }))
                : [],
    });

    // Derived state
    const isPending = teamQueries.some((q) => q.isPending);
    const teams = teamQueries.map((q) => q.data).filter(Boolean);
    const error = teamQueries.find((q) => q.error)?.error;

    return {
        data: teams,
        isPending,
        error,
    };
}



export function useDeleteTeam(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.deleteTeam,
    mutationFn: ({
      institutionId,
      teamId,
    }: {
      institutionId: number;
      teamId: number;
    }) => TeamsService.deleteTeam(institutionId, teamId),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.currentUser });
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.teams(variables.institutionId) });
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.team(variables.institutionId, variables.teamId) });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useTeamsByInstitution(
  institutionId?: number | undefined | null,
  params?: { page?: number; size?: number; userId?: number },
) {
  return useQuery({
    queryKey: QUERY_KEYS.teams(institutionId!),
    queryFn: () => TeamsService.getTeamsByInstitution(institutionId!, params),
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
  queryKey: QUERY_KEYS.team(institutionId, teamId),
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

  // If user is loaded but has no teams, we're not pending
  const isPending = isPendingSelf || (teamIds.length > 0 && isPendingTeams);

  return {
    teams,
    teamIds,
    institutionId,
    isPending,
    error,
  };
}

