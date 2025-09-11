import { InvitationsService } from '@/api/invitations.service';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { QUERY_KEYS } from '@/constants/QueryKeys';
import { MUTATION_KEYS } from '@/constants/MutationKeys';

export function useUserInvitations(userId: number | undefined) {
  return useQuery({
    queryKey: QUERY_KEYS.userInvitations,
    queryFn: async () => await InvitationsService.getInvitations({userId}),
    staleTime: 1000 * 60 * 5, // 5 minutes
    enabled: !!userId
  });
}

export function useInstitutionInvitations(institutionId: number | undefined) {
  return useQuery({
    queryKey: [...QUERY_KEYS.userInvitations, 'institution', institutionId],
    queryFn: async () => await InvitationsService.getInvitations({institutionId}),
    staleTime: 1000 * 60 * 5, // 5 minutes
    enabled: !!institutionId
  });
}

export function useAcceptInvitation(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.acceptInvitation,
    mutationFn: (invitationId: number) => InvitationsService.updateInvitation(invitationId, { status: 'ACCEPTED' }),
    onSuccess: () => {
      // Invalidate and refetch invitations
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.userInvitations });
      // Also invalidate user data since accepting invitation changes user state
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.currentUser });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useDeclineInvitation(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.declineInvitation,
    mutationFn: (invitationId: number) => InvitationsService.updateInvitation(invitationId, { status: 'DECLINED' }),
    onSuccess: () => {
      // Invalidate and refetch invitations
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.userInvitations });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useDeleteInvitation(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.deleteInvitation,
    mutationFn: (invitationId: number) => InvitationsService.deleteInvitation(invitationId),
    onSuccess: () => {
      // Invalidate and refetch invitations
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.userInvitations });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useCreateInvitation(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.createInvitation,
    mutationFn: (data: { inviteeEmail: string; institutionId: number }) => InvitationsService.createInvitation(data),
    onSuccess: () => {
      // Invalidate and refetch invitations
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.userInvitations });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}
