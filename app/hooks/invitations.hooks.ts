import { InvitationsService } from '@/api/invitations.service';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

export function useUserInvitations(userId: number | undefined) {
  return useQuery({
    queryKey: ['user-invitations'],
    queryFn: async () => await InvitationsService.getInvitations({userId}),
    staleTime: 1000 * 60 * 5, // 5 minutes
    enabled: !!userId
  });
}

export function useAcceptInvitation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (invitationId: number) => InvitationsService.updateInvitation(invitationId, { status: 'ACCEPTED' }),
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
    mutationFn: (invitationId: number) => InvitationsService.updateInvitation(invitationId, { status: 'DECLINED' }),
    onSuccess: () => {
      // Invalidate and refetch invitations
      queryClient.invalidateQueries({ queryKey: ['user-invitations'] });
    },
  });
}
