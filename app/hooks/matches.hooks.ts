import { MatchesService } from "@/api/matches.service";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

export function useMatch(institutionId: number, teamId: number, matchId: number) {
  return useQuery({
    queryKey: ['match', institutionId, teamId, matchId],
    queryFn: () => MatchesService.getMatch(institutionId, teamId, matchId),
    enabled: !!institutionId && !!teamId && !!matchId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useMatchesByTeam(institutionId: number, teamId: number, params?: {
  page?: number;
  size?: number;
  date?: string;
}) {
  return useQuery({
    queryKey: ['matches', institutionId, teamId, params],
    queryFn: () => MatchesService.getMatchesByTeam(institutionId, teamId, params),
    enabled: !!institutionId && !!teamId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useCreateMatch() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ institutionId, teamId, data }: {
      institutionId: number;
      teamId: number;
      data: { opponent: string; datetime: string; location: string }
    }) => MatchesService.createMatch(institutionId, teamId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['matches'] });
      queryClient.invalidateQueries({ queryKey: ['match'] });
    },
  });
}

export function useUpdateMatch() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ institutionId, teamId, matchId, data }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      data: { opponent: string; datetime: string; location: string }
    }) => MatchesService.updateMatch(institutionId, teamId, matchId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['matches'] });
      queryClient.invalidateQueries({ queryKey: ['match'] });
    },
  });
}

export function useDeleteMatch() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ institutionId, teamId, matchId }: {
      institutionId: number;
      teamId: number;
      matchId: number
    }) => MatchesService.deleteMatch(institutionId, teamId, matchId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['matches'] });
      queryClient.invalidateQueries({ queryKey: ['match'] });
    },
  });
}

export function useMatchPlayers(institutionId: number, teamId: number, matchId: number, params?: {
  page?: number;
  size?: number;
  userId?: number;
}) {
  return useQuery({
    queryKey: ['match-players', institutionId, teamId, matchId, params],
    queryFn: () => MatchesService.getMatchPlayers(institutionId, teamId, matchId, params),
    enabled: !!institutionId && !!teamId && !!matchId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useAssignPlayerToMatch() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ institutionId, teamId, matchId, data }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      data: { playerId: number }
    }) => MatchesService.assignPlayerToMatch(institutionId, teamId, matchId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['match-players'] });
      queryClient.invalidateQueries({ queryKey: ['match'] });
    },
  });
}

export function useRemovePlayerFromMatch() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ institutionId, teamId, matchId, playerId }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      playerId: number
    }) => MatchesService.removePlayerFromMatch(institutionId, teamId, matchId, playerId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['match-players'] });
      queryClient.invalidateQueries({ queryKey: ['match'] });
    },
  });
}