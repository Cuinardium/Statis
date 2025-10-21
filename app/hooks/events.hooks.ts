import { useQuery } from '@tanstack/react-query';
import { EventsService } from '@/api/events.service';
import { QUERY_KEYS } from '@/constants/QueryKeys';

export function useMatchEvents(institutionId: number, teamId: number, matchId: number) {
  const { data, isPending, error } = useQuery({
    queryKey: QUERY_KEYS.matchEvents(institutionId, teamId, matchId),
    queryFn: () => EventsService.getMatchEvents(institutionId, teamId, matchId),
    enabled: !!institutionId && !!teamId && !!matchId
  });

  return {
    events: data,
    isPending,
    error
  };
}
