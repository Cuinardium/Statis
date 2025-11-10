import { EventsService } from "@/api/events.service";
import { CreateEventRequest, EventDto, UpdateEventRequest } from "@/api/types";
import { MUTATION_KEYS } from "@/constants/MutationKeys";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { logger } from "@/utils/logger";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";

// ---------- Helpers ----------

/** Checks for common network-related errors */
const isNetworkError = (err: any) => {
  if (err?.code === "ERR_NETWORK") return true; // axios
  if (err?.name === "TypeError" && !err?.response) return true; // fetch
  if (err?.name === "AbortError") return true;
  return false;
};

/** Standard exponential backoff for retries, max 30s */
const retryBackoff = (attempt: number) => Math.min(30_000, 1000 * 2 ** attempt);

/**
 * Custom retry logic.
 * Retries indefinitely on network errors or 5xx server errors.
 * Does not retry on 4xx client errors.
 */
const retryRequest = (failureCount: number, error: any) => {
  const status = error?.response?.status as number | undefined;

  const isNetwork =
    error?.code === "ERR_NETWORK" ||
    (error?.name === "TypeError" && !error?.response);

  if (isNetwork) return failureCount < 50; // High retry limit for network issues
  if (status === undefined) return failureCount < 50; // Unknown error, retry
  if (status >= 500) return failureCount < 50; // 5xx server error, retry
  
  return false; // 4xx client error, no retry
};

/** Gets the query key for a match's events */
const getEventsKey = (institutionId: number, teamId: number, matchId: number) =>
  QUERY_KEYS.matchEvents(institutionId, teamId, matchId);

// ---------- Read ----------

/**
 * Fetches events for a match, handling offline and optimistic data.
 * This queryFn merges server data with local-only optimistic items
 * and filters out items pending deletion/update.
 */
export function useMatchEvents(
  institutionId: number,
  teamId: number,
  matchId: number,
) {
  const enabled = !!institutionId && !!teamId && !!matchId;
  const queryClient = useQueryClient();
  const queryKey = getEventsKey(institutionId, teamId, matchId);

  const { data, isPending, error } = useQuery<EventDto[]>({
    queryKey: getEventsKey(institutionId, teamId, matchId),
    networkMode: "offlineFirst",
    queryFn: async () => {
      const mutationCache = queryClient.getMutationCache();

      // Find all pending deletions
      const pendingDeletions = mutationCache.findAll({
        mutationKey: MUTATION_KEYS.deleteEvent,
        status: "pending",
      });
      const pendingDeletionIds = new Set(
        pendingDeletions.map(
          (mutation) =>
            (mutation.state.variables as { eventId: number }).eventId,
        ),
      );

      // Find all pending updates
      const pendingEdits = mutationCache.findAll({
        mutationKey: MUTATION_KEYS.updateEvent,
        status: "pending",
      });
      const pendingEditIds = new Set(
        pendingEdits.map(
          (mutation) =>
            (mutation.state.variables as { eventId: number }).eventId,
        ),
      );

      // Fetch server data
      const serverEvents = await EventsService.getMatchEvents(
        institutionId,
        teamId,
        matchId,
      );

      // Filter out server items that have a pending mutation (local state is newer)
      const filteredServerEvents = serverEvents.filter(
        (event) =>
          !pendingDeletionIds.has(event.id) && !pendingEditIds.has(event.id),
      );

      // Get current cache to find optimistic (un-submitted) items
      const currentCache = queryClient.getQueryData<EventDto[]>(queryKey) ?? [];
      const optimisticEvents = currentCache.filter(
        (event) => event.id < 0 && !!event.clientId,
      );
      const optimisticUpdates = currentCache.filter((event) =>
        pendingEditIds.has(event.id),
      );

      // Get clientIds from server data to de-duplicate
      const serverClientIds = new Set(
        filteredServerEvents.flatMap((e) => (e.clientId ? [e.clientId] : [])),
      );

      // Find optimistic items that are *not* yet present on the server
      const optimisticToAdd = optimisticEvents.filter(
        (optEvent) => !serverClientIds.has(optEvent.clientId!),
      );

      // Final list is filtered server items + new optimistic items
      return [...filteredServerEvents, ...optimisticToAdd, ...optimisticUpdates];
    },
    enabled,

    // Reduce auto-refetching
    refetchOnWindowFocus: false,
    refetchOnReconnect: true,
    refetchInterval: false,
    staleTime: 30_000,
    gcTime: 5 * 60_000,
  });

  return {
    events: data ?? [], // Always return an array for simpler UI
    isPending,
    error,
  };
}

// ---------- Create ----------

interface MutationFnReturn {
  created: EventDto | null;
  cancelled: boolean; // Flag to indicate if the API call was intentionally skipped
  institutionId: number;
  teamId: number;
  matchId: number;
}
export function useCreateEvent(
  onSuccess?: () => void,
  onError?: (e: Error) => void,
) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.createEvent,
    // Keep optimistic UI; don't roll back on transient failures
    networkMode: "offlineFirst",
    mutationFn: async ({
      institutionId,
      teamId,
      matchId,
      data: _data,
      clientId,
    }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      data: CreateEventRequest;
      clientId: number;
    }): Promise<MutationFnReturn> => {
      // Smart check: Before POSTing, check if the optimistic item
      // was already deleted by the user.
      const queryKey = QUERY_KEYS.matchEvents(institutionId, teamId, matchId);
      const currentCache = queryClient.getQueryData<EventDto[]>(queryKey) ?? [];
      const optimisticItem = currentCache.find((e) => e.clientId === clientId);

      if (!optimisticItem) {
        // The item is gone. This means useDeleteEvent's onMutate
        // already ran and removed it. We must abort the POST.
        // We return a "fake" successful value to stop the mutation.
        return {
          created: null,
          cancelled: true,
          institutionId,
          teamId,
          matchId,
        };
      }
      // --- PREPARE PAYLOAD ---
      // The optimisticItem *is* the source of truth.
      // We must construct the CreateEventRequest payload from it,
      // destructuring to remove fields that shouldn't be in the POST body.
      const {
        id, // a negative clientId
        url, // an empty string
        clientId: itemClientId,
        ...payload
      } = optimisticItem;

      // Item is still in cache, proceed with API call using the *current* data
      const created = await EventsService.createEvent(
        institutionId,
        teamId,
        matchId,
        // Send the payload from the cache, not the stale `data` variable
        { ...payload, clientId },
      );
      return { created, cancelled: false, institutionId, teamId, matchId };
    },

    retry: retryRequest,
    retryDelay: retryBackoff,

    onMutate: async ({ institutionId, teamId, matchId, data, clientId }) => {
      const queryKey = QUERY_KEYS.matchEvents(institutionId, teamId, matchId);
      await queryClient.cancelQueries({ queryKey });

      // Optimistic insert
      const previous = queryClient.getQueryData<EventDto[]>(queryKey);
      const optimistic = { ...data, clientId, id: clientId, url: "" };
      queryClient.setQueryData<EventDto[]>(queryKey, (old) => [
        ...(old ?? []),
        optimistic,
      ]);

      return { queryKey, previous };
    },

    onError: (error, _vars, ctx) => {
      // Rollback only on definitive failure (4xx or max retries)
      if (ctx?.previous) queryClient.setQueryData(ctx.queryKey, ctx.previous);
      onError?.(error as Error);
    },

    onSuccess: ({ created, cancelled , institutionId, teamId, matchId}, _vars, ctx) => {
      // Check for our "fake" success value from the mutationFn
      if (cancelled || !created) {
        // This was a cancelled-create. Do nothing.
        return;
      }

      // This was a real, successful API call
      if (!ctx) return;

      // Replace optimistic item with the real server item
      queryClient.setQueryData<EventDto[]>(ctx.queryKey, (old) =>
        (old ?? []).map((old) =>
          old.clientId === created.clientId ? created : old,
        ),
      );

      queryClient.invalidateQueries({
        queryKey: QUERY_KEYS.matchStats(institutionId, teamId, matchId),
      });
      queryClient.invalidateQueries({
        queryKey: QUERY_KEYS.matchAssignmentsStatsAll(institutionId, teamId, matchId),
      });

      // Refresh
      queryClient.invalidateQueries({
        queryKey: ctx.queryKey,
        refetchType: "active",
      });
      onSuccess?.();
    },
  });
}

// ---------- Update ----------

interface UpdateFnReturn {
  updated: EventDto | null;
  cancelled: boolean;
  institutionId: number;
  teamId: number;
  matchId: number;
  eventId: number;
}

export function useUpdateEvent(
  onSuccess?: () => void,
  onError?: (e: Error) => void,
) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.updateEvent,
    networkMode: "offlineFirst",
    mutationFn: async ({
      institutionId,
      teamId,
      matchId,
      eventId,
      data,
    }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      eventId: number;
      data: UpdateEventRequest;
    }): Promise<UpdateFnReturn> => {
      // If the eventId is negative, it's an optimistic-only item.
      // Abort the PUT request, as it's guaranteed to fail.
      if (eventId < 0) {
        return {
          updated: null,
          cancelled: true, // Signal to onSuccess to do nothing
          institutionId,
          teamId,
          matchId,
          eventId,
        };
      }

      const queryKey = QUERY_KEYS.matchEvents(institutionId, teamId, matchId);
      const currentCache = queryClient.getQueryData<EventDto[]>(queryKey) ?? [];
      const optimisticItem = currentCache.find((e) => e.id === eventId);

      if (!optimisticItem) {
        // The item is gone. This means useDeleteEvent's onMutate
        // already ran and removed it. We must abort the PUT.
        // We return a "fake" successful value to stop the mutation.
        return {
          updated: null,
          cancelled: true,
          institutionId,
          teamId,
          matchId,
          eventId
        };
      }

      // --- REAL UPDATE ---
      // eventId is positive, proceed with the API call
      const updated = await EventsService.updateEvent(
        institutionId,
        teamId,
        matchId,
        eventId,
        data,
      );
      return { updated, cancelled: false, institutionId, teamId, matchId, eventId };
    },
    retry: retryRequest,
    retryDelay: retryBackoff,

    onMutate: async ({ institutionId, teamId, matchId, eventId, data }) => {
      // Apply the edit to the cache optimistically
      const queryKey = getEventsKey(institutionId, teamId, matchId);
      await queryClient.cancelQueries({ queryKey });
      const previous = queryClient.getQueryData<EventDto[]>(queryKey);

      queryClient.setQueryData<EventDto[]>(queryKey, (old) =>
        (old ?? []).map((e) => (e.id === eventId ? { ...e, ...data } : e)),
      );

      return { queryKey, previous, eventId };
    },

    onError: (error, _vars, ctx) => {
      if (!ctx) return;

      // If it's NOT a network error (e.g., 4xx or 5xx),
      // then we roll back the optimistic update.
      if (!isNetworkError(error)) {
        queryClient.setQueryData(ctx.queryKey, ctx.previous);
      }
      
      onError?.(error as Error);
    },

    onSuccess: (
      { updated, cancelled, institutionId, teamId, matchId, eventId },
      _vars,
      ctx,
    ) => {
      if (!ctx) return;

      // --- CHECK FOR ABORT ---
      if (cancelled) {
        // This was an optimistic-only edit. Cache is already correct.
        onSuccess?.();
        return;
      }

      // --- REAL SUCCESS ---
      if (!updated) return;
      
      const queryKey =
        ctx.queryKey ?? getEventsKey(institutionId, teamId, matchId);
      
      // Replace optimistic data with server data
      queryClient.setQueryData<EventDto[]>(queryKey, (old) =>
        (old ?? []).map((e) => (e.id === eventId ? updated : e)),
      );

      queryClient.invalidateQueries({
        queryKey: QUERY_KEYS.matchStats(institutionId, teamId, matchId),
      });
      queryClient.invalidateQueries({
        queryKey: QUERY_KEYS.matchAssignmentsStatsAll(institutionId, teamId, matchId),
      });

      queryClient.invalidateQueries({ queryKey, refetchType: "active" });
      onSuccess?.();
    },
  });
}

// ---------- Delete ----------

// Used to stop the mutation chain when an optimistic create is cancelled
const OPTIMISTIC_CANCEL_ERROR = "OPTIMISTIC_CANCEL";

export function useDeleteEvent(
  onSuccess?: () => void,
  onError?: (e: Error) => void,
) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.deleteEvent,
    networkMode: "offlineFirst",
    mutationFn: async ({
      institutionId,
      teamId,
      matchId,
      eventId,
      clientId, // Used for optimistic item matching
    }: {
      institutionId: number;
      teamId: number;
      matchId: number;
      eventId: number;
      clientId?: number;
    }) => {
      // We only call the API if the event has a real ID (not optimistic)
      if (eventId > 0) {
        await EventsService.deleteEvent(institutionId, teamId, matchId, eventId);
      }
      return { institutionId, teamId, matchId, eventId, clientId };
    },
    retry: retryRequest,
    retryDelay: retryBackoff,
    
    onMutate: async ({ institutionId, teamId, matchId, eventId, clientId }) => {
      const queryKey = getEventsKey(institutionId, teamId, matchId);
      await queryClient.cancelQueries({ queryKey });
      const previous = queryClient.getQueryData<EventDto[]>(queryKey);

      // Handle optimistic delete (item not yet on server)
      if (clientId && eventId < 0) {
        // Find and remove the corresponding 'createEvent' mutation
        const mutationCache = queryClient.getMutationCache();
        const pendingCreate = mutationCache
          .findAll({
            mutationKey: MUTATION_KEYS.createEvent,
            status: "pending",
          })
          .find((m) => (m.state.variables as any).clientId === clientId);

        if (pendingCreate) {
          // Found it. Remove the pending create mutation.
          mutationCache.remove(pendingCreate);
          
          // Remove the optimistic item from the cache.
          queryClient.setQueryData<EventDto[]>(queryKey, (old) =>
            (old ?? []).filter((e) => e.clientId !== clientId),
          );

          // Throw a special error to stop the mutationFn from running
          // and to signal a "successful" cancellation in onError.
          throw new Error(OPTIMISTIC_CANCEL_ERROR);
        } else {
          // Could not find the pending create.
          // This can happen if the create *just* succeeded.
          logger.warn(
            `useDeleteEvent: Could not find pending create mutation for clientId ${clientId}. Proceeding with standard delete.`,
          );
          // Fall-through to standard delete logic.
        }
      }

      // Standard delete (for items that exist on the server)
      queryClient.setQueryData<EventDto[]>(queryKey, (old) =>
        (old ?? []).filter((e) => e.id !== eventId),
      );

      return { queryKey, previous, eventId };
    },

    onError: (error, _vars, ctx) => {
      if ((error as Error)?.message === OPTIMISTIC_CANCEL_ERROR) {
        // This isn't a real error. It's our "successful" cancellation
        // of an optimistic create. The cache is already correct. Do nothing.
        onSuccess?.(); // We can even call onSuccess here if desired
        return;
      }

      // This is a *real* error. Rollback.
      if (ctx?.previous) queryClient.setQueryData(ctx.queryKey, ctx.previous);
      onError?.(error as Error);
    },

    onSuccess: (_res, _vars, ctx) => {
      // This will only be called for "real" server deletes.
      // The cancelled-delete case is handled in onError.
      if (!ctx) return;

      const { institutionId, teamId, matchId } = _res;
      queryClient.invalidateQueries({
        queryKey: QUERY_KEYS.matchStats(institutionId, teamId, matchId),
      });
      queryClient.invalidateQueries({
        queryKey: QUERY_KEYS.matchAssignmentsStatsAll(institutionId, teamId, matchId),
      });

      queryClient.invalidateQueries({
        queryKey: ctx.queryKey,
        refetchType: "active",
      });
      onSuccess?.();
    },
  });
}
