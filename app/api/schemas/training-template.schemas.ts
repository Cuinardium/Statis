import { z } from "zod";
import { positiveNumberSchema } from "./common.schemas";

export const trainingTemplateDtoSchema = z.object({
  id: positiveNumberSchema,
  day: z.string(),
  time: z.string(),
  institutionId: positiveNumberSchema,
  teamIds: z.array(positiveNumberSchema),
  url: z.string(),
});

export const createTrainingTemplateRequestSchema = z.object({
  day: z.string(),
  time: z.string(),
  teams: z.array(positiveNumberSchema).min(1, "Debe seleccionar al menos un equipo"),
});

export type TrainingTemplateDto = z.infer<typeof trainingTemplateDtoSchema>;
export type CreateTrainingTemplateRequest = z.infer<typeof createTrainingTemplateRequestSchema>;

