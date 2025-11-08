import { z } from 'zod';
import { teamRoleSchema } from './common.schemas';

export const createMatchRequestSchema = z.object({
  opponent: z.string()
    .min(1, 'El oponente no puede estar vacío')
    .max(100, 'El nombre del oponente debe tener entre 1 y 100 caracteres'),
  datetime: z.string()
    .min(1, 'La fecha y hora del partido es obligatoria')
    .refine((date) => new Date(date) > new Date(), 'La fecha y hora del partido debe ser en el futuro'),
  location: z.string()
    .min(1, 'La ubicación no puede estar vacía')
    .max(200, 'La ubicación debe tener entre 1 y 200 caracteres')
});

export const updateMatchRequestSchema = z.object({
  opponent: z.string()
    .min(1, 'El oponente no puede estar vacío')
    .max(100, 'El nombre del oponente debe tener entre 1 y 100 caracteres'),
  datetime: z.string().min(1, 'La fecha y hora del partido es obligatoria'),
  location: z.string()
    .min(1, 'La ubicación no puede estar vacía')
    .max(200, 'La ubicación debe tener entre 1 y 200 caracteres')
});

export const assignPlayerRequestSchema = z.object({
  playerId: z.number().min(1, 'El ID del jugador es obligatorio')
});

export const matchDtoSchema = z.object({
  id: z.number(),
  opponent: z.string(),
  datetime: z.string(),
  location: z.string(),
  teamId: z.number(),
  url: z.string()
});

export const assignmentDtoSchema = z.object({
  matchId: z.number(),
  userId: z.number(),
  name: z.string(),
  birthDate: z.string(),
  shirtNumber: z.number(),
  teamRole: teamRoleSchema,
  url: z.string()
});

export type CreateMatchRequest = z.infer<typeof createMatchRequestSchema>;
export type UpdateMatchRequest = z.infer<typeof updateMatchRequestSchema>;
export type AssignPlayerRequest = z.infer<typeof assignPlayerRequestSchema>;
export type MatchDto = z.infer<typeof matchDtoSchema>;
export type AssignmentDto = z.infer<typeof assignmentDtoSchema>;
