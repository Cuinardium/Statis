import { useQuery } from '@tanstack/react-query';
import { StatsService } from '@/api/stats.service';
import { QUERY_KEYS } from '@/constants/QueryKeys';

export function useMatchStats(institutionId: number, teamId: number, matchId: number) {
  const { data, isPending, error } = useQuery({
    queryKey: QUERY_KEYS.matchStats(institutionId, teamId, matchId),
    queryFn: () => StatsService.getMatchStats(institutionId, teamId, matchId),
    enabled: !!institutionId && !!teamId && !!matchId
  });

  return {
    stats: data,
    isPending,
    error
  };
}

export function useTeamStats(institutionId: number, teamId: number) {
  const { data, isPending, error } = useQuery({
    queryKey: QUERY_KEYS.teamStats(institutionId, teamId),
    queryFn: () => StatsService.getTeamStats(institutionId, teamId),
    enabled: !!institutionId && !!teamId
  });

  return {
    stats: data,
    isPending,
    error
  };
}

export function useTeamMemberStats(institutionId: number, teamId: number, memberId: number) {
  const { data, isPending, error } = useQuery({
    queryKey: QUERY_KEYS.teamMemberStats(institutionId, teamId, memberId),
    queryFn: () => StatsService.getTeamMemberStats(institutionId, teamId, memberId),
    enabled: !!institutionId && !!teamId && !!memberId
  });

  return {
    stats: data,
    isPending,
    error
  };
}

export function useMatchAssignmentStats(institutionId: number, teamId: number, matchId: number, playerId: number) {
  const { data, isPending, error } = useQuery({
    queryKey: QUERY_KEYS.matchAssignmentStats(institutionId, teamId, matchId, playerId),
    queryFn: () => StatsService.getMatchAssignmentStats(institutionId, teamId, matchId, playerId),
    enabled: !!institutionId && !!teamId && !!matchId && !!playerId
  });

  return {
    stats: data,
    isPending,
    error
  };
}

