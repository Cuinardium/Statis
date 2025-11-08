// hooks/events.ts
import { EventsService } from "@/api/events.service";
import { CreateEventRequest, EventDto, UpdateEventRequest } from "@/api/types";
import { MUTATION_KEYS } from "@/constants/MutationKeys";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";

export type OptimisticEventDto = {
  id?: number;                // server id (undefined for optimistic)
  clientId?: string;          // client-side id to reconcile
  __optimistic?: boolean;     // UI flag
  __status?: "pending" | "pendingSync" | "synced";
  // ... your real event fields
  [k: string]: any;
};

// ---------- Helpers ----------
const isNetworkError = (err: any) => {
  if (err?.code === "ERR_NETWORK") return true;               // axios
  if (err?.name === "TypeError" && !err?.response) return true; // fetch
  if (err?.name === "AbortError") return true;
  return false;
};

const getEventsKey = (institutionId: number, teamId: number, matchId: number) =>
  QUERY_KEYS.matchEvents(institutionId, teamId, matchId);

// ---------- Read ----------
export function useMatchEvents(institutionId: number, teamId: number, matchId: number) {
  const enabled = !!institutionId && !!teamId && !!matchId;

  const { data, isPending, error } = useQuery<OptimisticEventDto[]>({
    queryKey: getEventsKey(institutionId, teamId, matchId),
    queryFn: () => EventsService.getMatchEvents(institutionId, teamId, matchId),
    enabled,

    // reduce auto refetch surprises (tune to taste)
    refetchOnWindowFocus: false,
    refetchOnReconnect: true,
    refetchInterval: false,
    staleTime: 30_000,
    gcTime: 5 * 60_000,
  });

  return {
    events: data ?? [],   // always an array for simpler UI
    isPending,
    error,
  };
}

// ---------- Create ----------
export function useCreateEvent(onSuccess?: () => void, onError?: (e: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.createEvent,
    // keep optimistic UI; don't roll back on transient failures
    mutationFn: async ({ institutionId, teamId, matchId, data }: {
      institutionId: number; teamId: number; matchId: number; data: CreateEventRequest;
    }) => {
      const created = await EventsService.createEvent(institutionId, teamId, matchId, data);
      return { created, institutionId, teamId, matchId };
    },

    // 🔁 Retry on network errors and 5xx; stop on 4xx
    retry: (failureCount, error: any) => {
      const status = error?.response?.status as number | undefined;
      const isNetwork = error?.code === "ERR_NETWORK" || (error?.name === "TypeError" && !error?.response);
      if (isNetwork) return failureCount < 50;           // retry up to 50 times (tune)
      if (status === undefined) return failureCount < 50; // unknown => retry
      if (status >= 500) return failureCount < 50;        // 5xx => retry
      return false;                                       // 4xx => no retry
    },
    retryDelay: (attempt) => Math.min(30_000, 1000 * 2 ** attempt), // exp backoff up to 30s

    // --- optimistic insert ---
    onMutate: async ({ institutionId, teamId, matchId, data }) => {
      const queryKey = QUERY_KEYS.matchEvents(institutionId, teamId, matchId);
      await queryClient.cancelQueries({ queryKey });

      const previous = queryClient.getQueryData<any[]>(queryKey);
      const optimistic = { ...data, __optimistic: true, __status: "pending" };
      queryClient.setQueryData<any[]>(queryKey, (old) => ([...(old ?? []), optimistic]));

      return { queryKey, previous };
    },

    // Only fires after all retries are exhausted
    onError: (error, _vars, ctx) => {
      // rollback only on definitive failure (4xx or max retries)
      if (ctx?.previous) queryClient.setQueryData(ctx.queryKey, ctx.previous);
      onError?.(error as Error);
    },

    onSuccess: ({ created }, _vars, ctx) => {
      if (!ctx) return;
      const serverItem =  created;
      const clockSeconds = serverItem.clockSeconds;

      // replace optimistic with server item
      queryClient.setQueryData<any[]>(ctx.queryKey, (old) =>
        (old ?? []).map((e) =>
          e.clockSeconds === clockSeconds ? { ...serverItem, __optimistic: false, __status: "synced" } : e
        )
      );

      // refresh only if the screen is active
      queryClient.invalidateQueries({ queryKey: ctx.queryKey, refetchType: "active" });
      onSuccess?.();
    },
  });
}

// ---------- Update ----------
export function useUpdateEvent(onSuccess?: () => void, onError?: (e: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.updateEvent,
    networkMode: "offlineFirst",
    mutationFn: async ({
      institutionId, teamId, matchId, eventId, data,
    }: {
      institutionId: number; teamId: number; matchId: number; eventId: number; data: UpdateEventRequest;
    }) => {
      const updated = await EventsService.updateEvent(institutionId, teamId, matchId, eventId, data);
      return { updated, institutionId, teamId, matchId, eventId };
    },
    retry: false,

    onMutate: async ({ institutionId, teamId, matchId, eventId, data }) => {
      const queryKey = getEventsKey(institutionId, teamId, matchId);
      await queryClient.cancelQueries({ queryKey });
      const previous = queryClient.getQueryData<OptimisticEventDto[]>(queryKey);

      queryClient.setQueryData<OptimisticEventDto[]>(queryKey, (old) =>
        (old ?? []).map(e => (e.id === eventId ? { ...e, ...data } : e))
      );

      return { queryKey, previous, eventId };
    },

    onError: (error, _vars, ctx) => {
      if (!ctx) return;
      if (isNetworkError(error)) {
        // keep optimistic edit; mark as pendingSync
        queryClient.setQueryData<OptimisticEventDto[]>(ctx.queryKey, (old) =>
          (old ?? []).map(e => (e.id === ctx.eventId ? { ...e, __status: "pendingSync" } : e))
        );
      } else {
        queryClient.setQueryData(ctx.queryKey, ctx.previous);
      }
      onError?.(error);
    },

    onSuccess: ({ updated, institutionId, teamId, matchId, eventId }, _vars, ctx) => {
      if (!ctx) return;
      const queryKey = ctx.queryKey ?? getEventsKey(institutionId, teamId, matchId);
      const serverItem: OptimisticEventDto = { ...( updated), __optimistic: false, __status: "synced" };
      queryClient.setQueryData<OptimisticEventDto[]>(queryKey, (old) =>
        (old ?? []).map(e => (e.id === eventId ? serverItem : e))
      );

      queryClient.invalidateQueries({ queryKey, refetchType: "active" });
      onSuccess?.();
    },
  });
}

// ---------- Delete ----------
export function useDeleteEvent(onSuccess?: () => void, onError?: (e: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.deleteEvent,
    networkMode: "offlineFirst",
    mutationFn: async ({
      institutionId, teamId, matchId, eventId,
    }: { institutionId: number; teamId: number; matchId: number; eventId: number; }) => {
      await EventsService.deleteEvent(institutionId, teamId, matchId, eventId);
      return { institutionId, teamId, matchId, eventId };
    },
    retry: false,

    onMutate: async ({ institutionId, teamId, matchId, eventId }) => {
      const queryKey = getEventsKey(institutionId, teamId, matchId);
      await queryClient.cancelQueries({ queryKey });
      const previous = queryClient.getQueryData<OptimisticEventDto[]>(queryKey);

      queryClient.setQueryData<OptimisticEventDto[]>(queryKey, (old) =>
        (old ?? []).filter(e => e.id !== eventId)
      );

      return { queryKey, previous, eventId };
    },

    onError: (error, _vars, ctx) => {
      if (!ctx) return;
      if (isNetworkError(error)) {
        // restore item visually (can't keep a deleted item optimistically if server didn't confirm)
        queryClient.setQueryData(ctx.queryKey, ctx.previous);
      } else {
        queryClient.setQueryData(ctx.queryKey, ctx.previous);
      }
      onError?.(error);
    },

    onSuccess: (_res, _vars, ctx) => {
      if (!ctx) return;
      queryClient.invalidateQueries({ queryKey: ctx.queryKey, refetchType: "active" });
      onSuccess?.();
    },
  });
}
