import { z } from 'zod';
import { invitationStatusSchema, positiveNumberSchema, emailSchema } from './common.schemas';

export const createInvitationRequestSchema = z.object({
  inviteeEmail: emailSchema,
  institutionId: positiveNumberSchema
});

export const updateInvitationRequestSchema = z.object({
  status: invitationStatusSchema
});

export const invitationDtoSchema = z.object({
  id: z.number(),
  inviteeId: z.number(),
  inviteeEmail: z.string(),
  institutionId: z.number(),
  status: invitationStatusSchema,
  institutionName: z.string(),
  url: z.string()
});

export type CreateInvitationRequest = z.infer<typeof createInvitationRequestSchema>;
export type UpdateInvitationRequest = z.infer<typeof updateInvitationRequestSchema>;
export type InvitationDto = z.infer<typeof invitationDtoSchema>;
