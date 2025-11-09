import { z } from "zod";
import { positiveNumberSchema } from "./common.schemas";

export const trainingAbsenceDtoSchema = z.object({
  trainingId: positiveNumberSchema,
  userId: positiveNumberSchema,
  reason: z.string().optional(),
  url: z.string(),
});

export const createTrainingAbsenceRequestSchema = z.object({
  userId: positiveNumberSchema,
  reason: z
    .string()
    .min(1, "La razón no puede estar vacía")
    .max(1000, "La razón no puede superar los 1000 caracteres")
    .optional(),
});

export type TrainingAbsenceDto = z.infer<typeof trainingAbsenceDtoSchema>;
export type CreateTrainingAbsenceRequest = z.infer<typeof createTrainingAbsenceRequestSchema>;

