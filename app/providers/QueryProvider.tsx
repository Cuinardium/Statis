import { QueryClient } from "@tanstack/react-query";
import { PersistQueryClientProvider } from "@tanstack/react-query-persist-client";
import { createAsyncStoragePersister } from "@tanstack/query-async-storage-persister";
import AsyncStorage from "@react-native-async-storage/async-storage";
import React from "react";

const asyncStoragePersister = createAsyncStoragePersister({
  storage: AsyncStorage,
});

// 24 hours in milliseconds
const GC_TIME = 1000 * 60 * 60 * 24;

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      // React query borra despues de 24 hs
      gcTime: GC_TIME,
    },
  },
});

export function QueryProvider({ children }: { children: React.ReactNode }) {
  return (
    <PersistQueryClientProvider
      client={queryClient}
      persistOptions={{
        persister: asyncStoragePersister,
        maxAge: GC_TIME,
        dehydrateOptions: { shouldDehydrateMutation: () => true },
      }}
    >
      {children}
    </PersistQueryClientProvider>
  );
}
