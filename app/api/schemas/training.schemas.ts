import { z } from "zod";
import { positiveNumberSchema } from "./common.schemas";

export const trainingDtoSchema = z.object({
  id: positiveNumberSchema,
  date: z.string(),
  time: z.string(),
  trainingTemplateId: positiveNumberSchema,
  teamIds: z.array(positiveNumberSchema),
  url: z.string(),
});

export type TrainingDto = z.infer<typeof trainingDtoSchema>;