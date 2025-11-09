import { z } from 'zod';
import { userRoleSchema } from './common.schemas';

export const createInstitutionRequestSchema = z.object({
  name: z.string()
    .min(1, 'El nombre no puede estar vacío')
    .max(100, 'El nombre no puede tener más de 100 caracteres')
});

export const updateInstitutionRequestSchema = z.object({
  name: z.string()
    .min(1, 'El nombre no puede estar vacío')
    .max(100, 'El nombre no puede tener más de 100 caracteres')
});

export const updateInstitutionMemberRequestSchema = z.object({
  role: userRoleSchema
});

export const institutionDtoSchema = z.object({
  id: z.number(),
  name: z.string(),
  url: z.string()
});

export const institutionMemberDtoSchema = z.object({
  institutionId: z.number(),
  userId: z.number(),
  name: z.string(),
  birthDate: z.string(),
  role: userRoleSchema
});

export type CreateInstitutionRequest = z.infer<typeof createInstitutionRequestSchema>;
export type UpdateInstitutionRequest = z.infer<typeof updateInstitutionRequestSchema>;
export type UpdateInstitutionMemberRequest = z.infer<typeof updateInstitutionMemberRequestSchema>;
export type InstitutionDto = z.infer<typeof institutionDtoSchema>;
export type InstitutionMemberDto = z.infer<typeof institutionMemberDtoSchema>;
