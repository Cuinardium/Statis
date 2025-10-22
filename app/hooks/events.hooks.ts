import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { EventsService } from '@/api/events.service';
import { QUERY_KEYS } from '@/constants/QueryKeys';
import { MUTATION_KEYS } from '@/constants/MutationKeys';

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

export function useCreateEvent(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.createEvent,
    mutationFn: ({ institutionId, teamId, matchId, data }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      data: any;
    }) => EventsService.createEvent(institutionId, teamId, matchId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['match-events'] });
      onSuccess?.();
    },
    onError: (error: Error) => {
      onError?.(error);
    },
  });
}

export function useUpdateEvent(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.updateEvent,
    mutationFn: ({ institutionId, teamId, matchId, eventId, data }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      eventId: number;
      data: any;
    }) => EventsService.updateEvent(institutionId, teamId, matchId, eventId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['match-events'] });
      onSuccess?.();
    },
    onError: (error: Error) => {
      onError?.(error);
    },
  });
}

export function useDeleteEvent(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.deleteEvent,
    mutationFn: ({ institutionId, teamId, matchId, eventId }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      eventId: number;
    }) => EventsService.deleteEvent(institutionId, teamId, matchId, eventId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['match-events'] });
      onSuccess?.();
    },
    onError: (error: Error) => {
      onError?.(error);
    },
  });
}
