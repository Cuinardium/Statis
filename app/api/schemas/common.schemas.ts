import { z } from 'zod';

export const userRoleSchema = z.enum(['CREATOR', 'ADMIN', 'MEMBER']);
export const teamRoleSchema = z.enum(['PLAYER', 'GOALKEEPER']);
export const invitationStatusSchema = z.enum(['PENDING', 'ACCEPTED', 'DECLINED']);

export const positiveNumberSchema = z.number().positive();
export const requiredStringSchema = z.string().min(1);
export const emailSchema = z.email({ message: 'Por favor, ingresa un correo electrónico válido' });

export type UserRole = z.infer<typeof userRoleSchema>;
export type TeamRole = z.infer<typeof teamRoleSchema>;
export type InvitationStatus = z.infer<typeof invitationStatusSchema>;
