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

