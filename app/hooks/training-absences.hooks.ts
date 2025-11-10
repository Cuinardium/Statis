import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { TrainingAbsencesService } from "@/api/training-absences.service";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { MUTATION_KEYS } from "@/constants/MutationKeys";
import { useUserInstitution } from "./institutions.hooks";
import { CreateTrainingAbsenceRequest } from "@/api/types";
import {TeamMembersService} from "@/api/team-members.service";
import {UsersService} from "@/api/users.service";

export function useTrainingAbsences(trainingId: number | undefined) {
  const { institutionId, isPending: isPendingInstitution } = useUserInstitution();

  return useQuery({
    queryKey: QUERY_KEYS.trainingAbsences(institutionId!, trainingId!),
    queryFn: () => TrainingAbsencesService.getTrainingAbsences(institutionId!, trainingId!),
    enabled: !!institutionId && !isPendingInstitution && !!trainingId,
    staleTime: 1000 * 60 * 5,
  });
}

export type PlayerInfo = {
    userId: number;
    name: string;
    number?: number;
    role: "PLAYER" | "GOALKEEPER" | string;
};

export function useTrainingMembers(institutionId: number | null, trainingId: number, teamIds:number[]) {

return  useQuery({
    queryKey: QUERY_KEYS.trainingMembers(institutionId!, trainingId, teamIds),
    enabled: Boolean(institutionId) && Boolean(trainingId) && teamIds.length > 0,
    queryFn: async (): Promise<PlayerInfo[]> => {
        if (!institutionId) {
            throw new Error("Falta el ID de la institución");
        }

        const membersPerTeam = await Promise.all(
            teamIds.map(async (teamId) => {
                const members = await TeamMembersService.getTeamMembers(institutionId, teamId);
                return members.map((member) => ({
                    userId: member.userId,
                    role: member.teamRole,
                    number: member.shirtNumber,
                }));
            })
        );

        const flattened = membersPerTeam.flat();
        const uniqueMembers = new Map<number, PlayerInfo>();

        for (const member of flattened) {
            if (!uniqueMembers.has(member.userId)) {
                try {
                    const user = await UsersService.getUser(member.userId);
                    uniqueMembers.set(member.userId, {
                        userId: member.userId,
                        name: user.name ?? `Jugador #${member.number ?? ""}`,
                        number: member.number,
                        role: member.role,
                    });
                } catch {
                    uniqueMembers.set(member.userId, {
                        userId: member.userId,
                        name: `Jugador #${member.number ?? ""}`,
                        number: member.number,
                        role: member.role,
                    });
                }
            }
        }

        return Array.from(uniqueMembers.values());
    },
})
}

export function useCreateTrainingAbsence(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();
  const { institutionId } = useUserInstitution();

  return useMutation({
    mutationKey: MUTATION_KEYS.createTrainingAbsence,
    mutationFn: ({ trainingId, data }: { trainingId: number; data: CreateTrainingAbsenceRequest }) => {
      if (!institutionId) {
        throw new Error("Institution ID is required");
      }
      return TrainingAbsencesService.createTrainingAbsence(institutionId, trainingId, data);
    },
    onSuccess: (_, variables) => {
      if (institutionId) {
        queryClient.invalidateQueries({
          queryKey: QUERY_KEYS.trainingAbsences(institutionId, variables.trainingId),
        });
      }
      onSuccess?.();
    },
    onError: (error) => {
      onError?.(error as Error);
    },
  });
}

export function useDeleteTrainingAbsence(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();
  const { institutionId } = useUserInstitution();

  return useMutation({
    mutationKey: MUTATION_KEYS.deleteTrainingAbsence,
    mutationFn: ({ trainingId, userId }: { trainingId: number; userId: number }) => {
      if (!institutionId) {
        throw new Error("Institution ID is required");
      }
      return TrainingAbsencesService.deleteTrainingAbsence(institutionId, trainingId, userId);
    },
    onSuccess: (_, variables) => {
      if (institutionId) {
        queryClient.invalidateQueries({
          queryKey: QUERY_KEYS.trainingAbsences(institutionId, variables.trainingId),
        });
      }
      onSuccess?.();
    },
    onError: (error) => {
      onError?.(error as Error);
    },
  });
}

