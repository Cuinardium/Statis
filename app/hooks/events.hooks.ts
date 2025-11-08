import { EventsService } from '@/api/events.service';
import { MUTATION_KEYS } from '@/constants/MutationKeys';
import { QUERY_KEYS } from '@/constants/QueryKeys';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';

// Your useMatchEvents hook is perfect, no changes needed.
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

// --- MODIFIED ---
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
    
    // 1. Optimistic Update
    onMutate: async (variables) => {
      const { institutionId, teamId, matchId, data } = variables;
      // Use the *exact* query key as your useQuery hook
      const queryKey = QUERY_KEYS.matchEvents(institutionId, teamId, matchId);

      // Cancel any outgoing refetches
      await queryClient.cancelQueries({ queryKey });

      // Snapshot the previous value
      const previousEvents = queryClient.getQueryData(queryKey);

      // Optimistically update to the new value
      queryClient.setQueryData(queryKey, (old: any[] | undefined) => {
        // Create a temporary event
        const tempEvent = { ...data, tempId: Date.now() }; 
        return [...(old || []), tempEvent];
      });

      // Return a context object with the snapshot
      return { previousEvents, queryKey };
    },
    
    // 2. Rollback on failure
    onError: (error: Error, _variables, context) => {
      // Rollback to the previous state
      if (context?.previousEvents) {
        queryClient.setQueryData(context.queryKey, context.previousEvents);
      }
      onError?.(error);
    },
    
    // Call user's success callback on actual success
    onSuccess: () => {
      onSuccess?.();
    },

    // 3. Always sync after success or error
    onSettled: (_data, _error, _variables, context) => {
      if (context) {
        queryClient.invalidateQueries({ queryKey: context.queryKey });
      }
    },
  });
}

// --- MODIFIED ---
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
    
    onMutate: async (variables) => {
      const { institutionId, teamId, matchId, eventId, data } = variables;
      const queryKey = QUERY_KEYS.matchEvents(institutionId, teamId, matchId);

      await queryClient.cancelQueries({ queryKey });
      const previousEvents = queryClient.getQueryData(queryKey);

      // Optimistically update the specific event
      queryClient.setQueryData(queryKey, (old: any[] | undefined) => 
        (old || []).map(event => 
          // Assuming the event object has an 'id' property
          event.id === eventId ? { ...event, ...data } : event
        )
      );

      return { previousEvents, queryKey };
    },
    
    onError: (error: Error, _variables, context) => {
      if (context?.previousEvents) {
        queryClient.setQueryData(context.queryKey, context.previousEvents);
      }
      onError?.(error);
    },

    onSuccess: () => {
      onSuccess?.();
    },

    onSettled: (_data, _error, _variables, context) => {
      if (context) {
        queryClient.invalidateQueries({ queryKey: context.queryKey });
      }
    },
  });
}

// --- MODIFIED ---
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

    onMutate: async (variables) => {
      const { institutionId, teamId, matchId, eventId } = variables;
      const queryKey = QUERY_KEYS.matchEvents(institutionId, teamId, matchId);

      await queryClient.cancelQueries({ queryKey });
      const previousEvents = queryClient.getQueryData(queryKey);

      // Optimistically filter out the deleted event
      queryClient.setQueryData(queryKey, (old: any[] | undefined) => 
        (old || []).filter(event => event.id !== eventId)
      );

      return { previousEvents, queryKey };
    },

    onError: (error: Error, _variables, context) => {
      if (context?.previousEvents) {
        queryClient.setQueryData(context.queryKey, context.previousEvents);
      }
      onError?.(error);
    },

    onSuccess: () => {
      onSuccess?.();
    },

    onSettled: (_data, _error, _variables, context) => {
      if (context) {
        queryClient.invalidateQueries({ queryKey: context.queryKey });
      }
    },
  });
}
