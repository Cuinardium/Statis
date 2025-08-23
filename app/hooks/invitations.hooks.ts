import {
  getUserInvitations,
  acceptInvitation,
  declineInvitation
} from '@/api/invitations.service';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

export function useUserInvitations() {
  return useQuery({
    queryKey: ['user-invitations'],
    queryFn: getUserInvitations,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useAcceptInvitation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: acceptInvitation,
    onSuccess: () => {
      // Invalidate and refetch invitations
      queryClient.invalidateQueries({ queryKey: ['user-invitations'] });
      // Also invalidate user data since accepting invitation changes user state
      queryClient.invalidateQueries({ queryKey: ['self'] });
    },
  });
}

export function useDeclineInvitation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: declineInvitation,
    onSuccess: () => {
      // Invalidate and refetch invitations
      queryClient.invalidateQueries({ queryKey: ['user-invitations'] });
    },
  });
}