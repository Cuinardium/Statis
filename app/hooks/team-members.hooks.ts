import { TeamMembersService } from "@/api/team-members.service";
import { UsersService } from "@/api/users.service";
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

export function useTeamMembersWithDetails(teamId: number) {
  const {institutionId, isPending: isPendingInstitution} = useUserInstitution();

  return useQuery({
    queryKey: ['team-members-with-details', institutionId, teamId],
    queryFn: async () => {
      if (!institutionId) throw new Error('Institution ID required');
      
      // Get team members (has shirtNumber)
      const teamMembers = await TeamMembersService.getTeamMembers(institutionId, teamId);
      
      // Get user details for each member
      const playersWithDetails = await Promise.all(
        teamMembers.map(async (member) => {
          try {
            const user = await UsersService.getUser(member.userId);
            return {
              id: member.userId,
              number: member.shirtNumber,
              name: user.name
            };
          } catch (error) {
            console.error(`Error loading user ${member.userId}:`, error);
            return {
              id: member.userId,
              number: member.shirtNumber,
              name: `Jugador #${member.shirtNumber}`
            };
          }
        })
      );

      return playersWithDetails;
    },
    enabled: !!institutionId && !isPendingInstitution && !!teamId,
    staleTime: 1000 * 60 * 5, // 5 minutes
  });
}

export type PlayerDetailed = {
  id: number;
  number: number;
  name: string;
  role: "PLAYER" | "GOALKEEPER";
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
      
      // Get user details for each assigned member
      const playersWithDetails = await Promise.all(
        assignedTeamMembers.map(async (member) => {
          try {
            const user = await UsersService.getUser(member.userId);
            return {
              id: member.userId,
              number: member.shirtNumber,
              name: user.name,
              role: member.teamRole
            };
          } catch (error) {
            console.error(`Error loading user ${member.userId}:`, error);
            return {
              id: member.userId,
              number: member.shirtNumber,
              name: `Jugador #${member.shirtNumber}`,
              role: member.teamRole
            };
          }
        })
      );

      return playersWithDetails;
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
