/**
 * Utility functions for translating enum values from English to Spanish
 */

import { UserRole, TeamRole, InvitationStatus } from '@/api/schemas/common.schemas';

/**
 * Maps user roles to Spanish capitalized words
 */
export const translateUserRole = (role: UserRole): string => {
  const roleMap: Record<UserRole, string> = {
    CREATOR: 'Creador',
    ADMIN: 'Administrador',
    MEMBER: 'Miembro'
  };
  return roleMap[role] || role;
};

/**
 * Maps team roles to Spanish capitalized words
 */
export const translateTeamRole = (role: TeamRole): string => {
  const roleMap: Record<TeamRole, string> = {
    PLAYER: 'Jugador',
    GOALKEEPER: 'Portero'
  };
  return roleMap[role] || role;
};

/**
 * Maps invitation statuses to Spanish capitalized words
 */
export const translateInvitationStatus = (status: InvitationStatus): string => {
  const statusMap: Record<InvitationStatus, string> = {
    PENDING: 'Pendiente',
    ACCEPTED: 'Aceptada',
    DECLINED: 'Rechazada'
  };
  return statusMap[status] || status;
};

/**
 * Generic function to translate any enum value using a provided mapping
 */
export const translateEnum = <T extends string>(
  value: T,
  mapping: Record<T, string>
): string => {
  return mapping[value] || value;
};

/**
 * All enum translations in one object for easy access
 */
export const enumTranslations = {
  userRole: translateUserRole,
  teamRole: translateTeamRole,
  invitationStatus: translateInvitationStatus
} as const;
