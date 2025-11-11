import {useMutation, useQueries, useQuery, useQueryClient} from "@tanstack/react-query";
import {TrainingAbsencesService} from "@/api/training-absences.service";
import {QUERY_KEYS} from "@/constants/QueryKeys";
import {MUTATION_KEYS} from "@/constants/MutationKeys";
import {useUserInstitution} from "./institutions.hooks";
import {CreateTrainingAbsenceRequest, TeamMemberDto} from "@/api/types";
import {TeamMembersService} from "@/api/team-members.service";
import {UsersService} from "@/api/users.service";

export function useTrainingAbsences(trainingId: number | undefined) {
    const {institutionId, isPending: isPendingInstitution} = useUserInstitution();

    return useQuery({
        queryKey: QUERY_KEYS.trainingAbsences(institutionId!, trainingId!),
        queryFn: () => TrainingAbsencesService.getTrainingAbsences(institutionId!, trainingId!),
        enabled: !!institutionId && !isPendingInstitution && !!trainingId,
        staleTime: 1000 * 60 * 5,
    });
}

export function useTrainingMembers(trainingId: number, teamIds: number[]) {
    const {institutionId, isPending: isPendingInstitution} = useUserInstitution();

    const safeTeamIds = Array.isArray(teamIds) ? teamIds : [];

    const queries = useQueries({
        queries: safeTeamIds.map((teamId) => ({
            queryKey: QUERY_KEYS.teamMembers(institutionId!, teamId),
            queryFn: () => TeamMembersService.getTeamMembers(institutionId!, teamId),
            enabled: !!institutionId && !isPendingInstitution && !!teamId,
            staleTime: 1000 * 60 * 5, // 5 minutes
        })),
    });

    const isLoading = queries.some((q) => q.isLoading);
    const isError = queries.some((q) => q.isError);
    const data = queries
        .map((q) => q.data || [])
        .flat()
        // remove duplicate userIds
        .filter((v, i, arr) => arr.findIndex((u) => u.userId === v.userId) === i);

    return {
        data,
        isLoading,
        isError,
    };
}

export function useCreateTrainingAbsence(onSuccess?: () => void, onError?: (error: Error) => void) {
    const queryClient = useQueryClient();
    const {institutionId} = useUserInstitution();

    return useMutation({
        mutationKey: MUTATION_KEYS.createTrainingAbsence,
        mutationFn: ({trainingId, data}: { trainingId: number; data: CreateTrainingAbsenceRequest }) => {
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
    const {institutionId} = useUserInstitution();

    return useMutation({
        mutationKey: MUTATION_KEYS.deleteTrainingAbsence,
        mutationFn: ({trainingId, userId}: { trainingId: number; userId: number }) => {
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

