import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { TrainingTemplatesService } from "@/api/training-templates.service";
import { QUERY_KEYS } from "@/constants/QueryKeys";
import { MUTATION_KEYS } from "@/constants/MutationKeys";
import { useUserInstitution } from "./institutions.hooks";
import { CreateTrainingTemplateRequest } from "@/api/types";

export function useTrainingTemplates(enabled: boolean = true) {
  const { institutionId, isPending: isPendingInstitution } = useUserInstitution();

  return useQuery({
    queryKey: institutionId ? QUERY_KEYS.trainingTemplates(institutionId) : ["training-templates"],
    queryFn: () => TrainingTemplatesService.getTrainingTemplates(institutionId!),
    enabled: enabled && !!institutionId && !isPendingInstitution,
    staleTime: 1000 * 60 * 5,
  });
}

export function useCreateTrainingTemplate(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();
  const { institutionId } = useUserInstitution();

  return useMutation({
    mutationKey: MUTATION_KEYS.createTrainingTemplate,
    mutationFn: (data: CreateTrainingTemplateRequest) => {
      if (!institutionId) {
        throw new Error("Institution ID is required");
      }
      return TrainingTemplatesService.createTrainingTemplate(institutionId, data);
    },
    onSuccess: (_, __) => {
      if (institutionId) {
        queryClient.invalidateQueries({ queryKey: QUERY_KEYS.trainingTemplates(institutionId) });
        queryClient.invalidateQueries({ queryKey: ['trainings'] });
      }
      onSuccess?.();
    },
    onError: (error) => {
      onError?.(error as Error);
    },
  });
}

export function useDeleteTrainingTemplate(onSuccess?: () => void, onError?: (error: Error) => void) {
  const queryClient = useQueryClient();
  const { institutionId } = useUserInstitution();

  return useMutation({
    mutationKey: MUTATION_KEYS.deleteTrainingTemplate,
    mutationFn: (templateId: number) => {
      if (!institutionId) {
        throw new Error("Institution ID is required");
      }
      return TrainingTemplatesService.deleteTrainingTemplate(institutionId, templateId);
    },
    onSuccess: (_, templateId) => {
      if (institutionId) {
        queryClient.invalidateQueries({ queryKey: QUERY_KEYS.trainingTemplates(institutionId) });
        queryClient.invalidateQueries({ queryKey: ['trainings'] });
        queryClient.invalidateQueries({ queryKey: ['trainings', undefined] });
      }
      onSuccess?.();
    },
    onError: (error) => {
      onError?.(error as Error);
    },
  });
}

