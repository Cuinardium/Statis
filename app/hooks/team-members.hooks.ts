import { TeamMembersService } from "@/api/team-members.service";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

export function useTeamMember(institutionId: number, teamId: number, memberId: number) {
  return useQuery({
    queryKey: ['team-member', institutionId, teamId, memberId],
    queryFn: () => TeamMembersService.getTeamMember(institutionId, teamId, memberId),
    enabled: !!institutionId && !!teamId && !!memberId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useTeamMembers(institutionId: number, teamId: number, params?: { page?: number; size?: number }) {
  return useQuery({
    queryKey: ['team-members', institutionId, teamId, params],
    queryFn: () => TeamMembersService.getTeamMembers(institutionId, teamId, params),
    enabled: !!institutionId && !!teamId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useAddTeamMember() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ institutionId, teamId, data }: {
      institutionId: number;
      teamId: number;
      data: { userId: number; shirtNumber: number; role: 'PLAYER' | 'GOALKEEPER' }
    }) => TeamMembersService.addTeamMember(institutionId, teamId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['team-members'] });
      queryClient.invalidateQueries({ queryKey: ['team-member'] });
    },
  });
}

export function useUpdateTeamMember() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ institutionId, teamId, memberId, data }: {
      institutionId: number;
      teamId: number;
      memberId: number;
      data: { shirtNumber: number }
    }) => TeamMembersService.updateTeamMember(institutionId, teamId, memberId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['team-members'] });
      queryClient.invalidateQueries({ queryKey: ['team-member'] });
    },
  });
}

export function useDeleteTeamMember() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ institutionId, teamId, memberId }: {
      institutionId: number;
      teamId: number;
      memberId: number
    }) => TeamMembersService.deleteTeamMember(institutionId, teamId, memberId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['team-members'] });
      queryClient.invalidateQueries({ queryKey: ['team-member'] });
    },
  });
}