import { TeamMembersService } from "@/api/team-members.service";
import { MatchesService } from "@/api/matches.service";
import {useMutation, useQuery, useQueryClient, UseQueryResult} from "@tanstack/react-query";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { MUTATION_KEYS } from "@/constants/MutationKeys";
import {useUserInstitution} from "@/hooks/institutions.hooks";

export function useTeamMember(teamId: number, memberId: number) {
  const {institutionId, isPending: isPendingInstitution} = useUserInstitution();

  return useQuery({
    queryKey: QUERY_KEYS.teamMember(institutionId!, teamId, memberId),
    queryFn: () => TeamMembersService.getTeamMember(institutionId!, teamId, memberId),
    enabled: !!institutionId && !isPendingInstitution && !!teamId && !!memberId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useTeamMembers(teamId: number, params?: { page?: number; size?: number }) {
  const {institutionId, isPending: isPendingInstitution} = useUserInstitution();

  return useQuery({
    queryKey: QUERY_KEYS.teamMembers(institutionId!, teamId),
    queryFn: () => TeamMembersService.getTeamMembers(institutionId!, teamId, params),
    enabled: !!institutionId && !isPendingInstitution && !!teamId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export type PlayerDetailed = {
  userId: number;
  shirtNumber: number;
  name: string;
  birthDate: string;
  teamRole: "PLAYER" | "GOALKEEPER";
}

export function useMatchAssignedPlayersWithDetails(teamId: number | undefined | null, matchId: number | undefined | null) : UseQueryResult<PlayerDetailed[], Error> {
  const {institutionId, isPending: isPendingInstitution} = useUserInstitution();

  return useQuery({
    queryKey: ['match-assigned-players-with-details', institutionId, teamId, matchId],
    queryFn: async () => {
      if (!institutionId) throw new Error('Institution ID required');
      
      // Get players assigned to the match
      const matchAssignments = await MatchesService.getMatchPlayers(institutionId, teamId!, matchId!);
      const assignedUserIds = matchAssignments.map((assignment: any) => assignment.userId);
      
      // Get team members to get shirt numbers
      const teamMembers = await TeamMembersService.getTeamMembers(institutionId, teamId!);
      
      // Filter team members to only those assigned to the match
      const assignedTeamMembers = teamMembers.filter(member => 
        assignedUserIds.includes(member.userId)
      );
      
      return assignedTeamMembers;
    },
    enabled: !!institutionId && !isPendingInstitution && !!teamId && !!matchId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export function useAddTeamMember(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.addTeamMember,
    mutationFn: ({ institutionId, teamId, data }: {
      institutionId: number;
      teamId: number;
      data: { userId: number; shirtNumber: number; role: 'PLAYER' | 'GOALKEEPER' }
    }) => TeamMembersService.addTeamMember(institutionId, teamId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['team-members'] });
      queryClient.invalidateQueries({ queryKey: ['team-member'] });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useUpdateTeamMember(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.updateTeamMember,
    mutationFn: ({ institutionId, teamId, memberId, data }: {
      institutionId: number;
      teamId: number;
      memberId: number;
      data: { shirtNumber: number }
    }) => TeamMembersService.updateTeamMember(institutionId, teamId, memberId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['team-members'] });
      queryClient.invalidateQueries({ queryKey: ['team-member'] });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}

export function useDeleteTeamMember(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationKey: MUTATION_KEYS.deleteTeamMember,
    mutationFn: ({ institutionId, teamId, memberId }: {
      institutionId: number;
      teamId: number;
      memberId: number
    }) => TeamMembersService.deleteTeamMember(institutionId, teamId, memberId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['team-members'] });
      queryClient.invalidateQueries({ queryKey: ['team-member'] });
      // Call the custom success callback if provided
      onSuccess?.();
    },
    onError: (error: Error) => {
      // Call the custom error callback if provided
      onError?.(error);
    },
  });
}
