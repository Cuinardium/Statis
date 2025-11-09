import { z } from 'zod';
import { teamRoleSchema, positiveNumberSchema } from './common.schemas';

export const createTeamRequestSchema = z.object({
  name: z.string()
    .min(1, 'El nombre del equipo no puede estar vacío')
    .max(100, 'El nombre del equipo debe tener entre 1 y 100 caracteres')
});

export const updateTeamRequestSchema = z.object({
  name: z.string()
    .min(1, 'El nombre del equipo no puede estar vacío')
    .max(100, 'El nombre del equipo no puede tener más de 100 caracteres')
});

export const createTeamMemberRequestSchema = z.object({
  userId: positiveNumberSchema,
  shirtNumber: positiveNumberSchema,
  role: teamRoleSchema
});

export const updateTeamMemberRequestSchema = z.object({
  shirtNumber: positiveNumberSchema
});

export const teamDtoSchema = z.object({
  id: z.number(),
  name: z.string(),
  url: z.string()
});

export const teamMemberDtoSchema = z.object({
  userId: z.number(),
  teamId: z.number(),
  shirtNumber: z.number(),
  teamRole: teamRoleSchema,
  name: z.string(),
  birthDate: z.string(),
  url: z.string()
});

export type CreateTeamRequest = z.infer<typeof createTeamRequestSchema>;
export type UpdateTeamRequest = z.infer<typeof updateTeamRequestSchema>;
export type CreateTeamMemberRequest = z.infer<typeof createTeamMemberRequestSchema>;
export type UpdateTeamMemberRequest = z.infer<typeof updateTeamMemberRequestSchema>;
export type TeamDto = z.infer<typeof teamDtoSchema>;
export type TeamMemberDto = z.infer<typeof teamMemberDtoSchema>;
