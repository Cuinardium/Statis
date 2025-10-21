import { MatchesService } from "@/api/matches.service";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { MUTATION_KEYS } from "@/constants/MutationKeys";
import {useUserTeams} from "@/hooks/teams.hooks";
import {useUserInstitution} from "@/hooks/institutions.hooks";

export function useMatch(institutionId: number, teamId: number, matchId: number) {
  return useQuery({
    queryKey: QUERY_KEYS.match(institutionId, teamId, matchId),
    queryFn: () => MatchesService.getMatch(institutionId, teamId, matchId),
    enabled: !!institutionId && !!teamId && !!matchId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useMatchDetails(teamId: number, matchId: number) {
  const { institutionId, isPending: isPendingInstitution} = useUserInstitution();

  const matchDetailsQuery = useQuery({
    queryKey: QUERY_KEYS.match(matchId, teamId, institutionId!),
    queryFn: () => MatchesService.getMatch(institutionId!, teamId, matchId),
    enabled: !!institutionId && !isPendingInstitution && !!teamId && !!matchId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });

  return {
    match: matchDetailsQuery.data,
    isPending: matchDetailsQuery.isPending
  }
}

export function useUserMatches(params?: {
  page?: number;
  size?: number;
  date?: string;
}) {
  const { teams, isPending: isPendingTeams } = useUserTeams();
  const { institutionId, isPending: isPendingInstitution} = useUserInstitution();

  const teamIds = teams?.filter((t) => !!t).map((t) => t.id) ?? [];

  const matchesQuery = useQuery({
    queryKey: ['matches', 'institution', institutionId],
    queryFn: () => MatchesService.getMatchesByInstitution(institutionId!, teamIds, params),
    enabled: !!institutionId && teamIds.length > 0 && !isPendingTeams && !isPendingInstitution,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });

  // If dependencies are loading, we're pending
  // If user has no teams, we're not pending (empty result)
  const isPending = isPendingTeams || isPendingInstitution || 
    (teamIds.length > 0 && matchesQuery.isPending);

  return {
    matches: matchesQuery.data,
    isPending
  }
}

export function useMatchesByTeam(institutionId: number, teamId: number, params?: {
  page?: number;
  size?: number;
  date?: string;
}) {
  return useQuery({
    queryKey: QUERY_KEYS.matches(institutionId, teamId),
    queryFn: () => MatchesService.getMatchesByTeam(institutionId, teamId, params),
    enabled: !!institutionId && !!teamId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useCreateMatch(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.createMatch,
    mutationFn: ({ institutionId, teamId, data }: {
      institutionId: number;
      teamId: number;
      data: { opponent: string; datetime: string; location: string }
    }) => MatchesService.createMatch(institutionId, teamId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['matches'] });
      queryClient.invalidateQueries({ queryKey: ['match'] });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useUpdateMatch(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.updateMatch,
    mutationFn: ({ institutionId, teamId, matchId, data }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      data: { opponent: string; datetime: string; location: string }
    }) => MatchesService.updateMatch(institutionId, teamId, matchId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['matches'] });
      queryClient.invalidateQueries({ queryKey: ['match'] });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useDeleteMatch(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.deleteMatch,
    mutationFn: ({ institutionId, teamId, matchId }: {
      institutionId: number;
      teamId: number;
      matchId: number
    }) => MatchesService.deleteMatch(institutionId, teamId, matchId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['matches'] });
      queryClient.invalidateQueries({ queryKey: ['match'] });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useMatchPlayers(teamId: number, matchId: number, params?: {
  page?: number;
  size?: number;
  userId?: number;
}) {
  const { institutionId, isPending: isPendingInstitution} = useUserInstitution();

  const matchPlayersQuery = useQuery({
    queryKey: QUERY_KEYS.matchPlayers(matchId, teamId, institutionId!),
    queryFn: () => MatchesService.getMatchPlayers(institutionId!, teamId, matchId),
    enabled: !!institutionId && !isPendingInstitution && !!teamId && !!matchId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });

  return {
    matchPlayers: matchPlayersQuery.data,
    isPending: matchPlayersQuery.isPending
  }
}

export function useAssignPlayerToMatch(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.assignPlayerToMatch,
    mutationFn: ({ institutionId, teamId, matchId, data }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      data: { playerId: number }
    }) => MatchesService.assignPlayerToMatch(institutionId, teamId, matchId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['match-players'] }); // Keep partial for now
      queryClient.invalidateQueries({ queryKey: ['match'] }); // Keep partial for now
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useRemovePlayerFromMatch(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.removePlayerFromMatch,
    mutationFn: ({ institutionId, teamId, matchId, playerId }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      playerId: number
    }) => MatchesService.removePlayerFromMatch(institutionId, teamId, matchId, playerId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['match-players'] });
      queryClient.invalidateQueries({ queryKey: ['match'] });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}