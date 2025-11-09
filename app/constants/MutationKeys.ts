/**
 * Standardized Mutation Keys for TanStack Query
 * This ensures consistency across the entire application
 */

export const MUTATION_KEYS = {
  // User mutations
  createUser: ['users', 'create'] as const,

  // Invitation mutations
  createInvitation: ['invitations', 'create'] as const,
  acceptInvitation: ['invitations', 'accept'] as const,
  declineInvitation: ['invitations', 'decline'] as const,
  deleteInvitation: ['invitations', 'delete'] as const,

  // Institution mutations
  createInstitution: ['institutions', 'create'] as const,
  updateInstitution: ['institutions', 'update'] as const,

  // Team mutations
  createTeam: ['teams', 'create'] as const,
  updateTeam: ['teams', 'update'] as const,
  deleteTeam: ['teams', 'delete'] as const,

  // Team member mutations
  addTeamMember: ['team-members', 'add'] as const,
  updateTeamMember: ['team-members', 'update'] as const,
  deleteTeamMember: ['team-members', 'delete'] as const,

  // Institution member mutations
  updateInstitutionMember: ['institution-members', 'update'] as const,
  deleteInstitutionMember: ['institution-members', 'delete'] as const,

  // Training absences mutations
  createTrainingAbsence: ['training-absences', 'create'] as const,
  deleteTrainingAbsence: ['training-absences', 'delete'] as const,

  // Training template mutations
  createTrainingTemplate: ['training-templates', 'create'] as const,
  deleteTrainingTemplate: ['training-templates', 'delete'] as const,

  // Match mutations
  createMatch: ['matches', 'create'] as const,
  updateMatch: ['matches', 'update'] as const,
  deleteMatch: ['matches', 'delete'] as const,
  assignPlayerToMatch: ['matches', 'assign-player'] as const,
  removePlayerFromMatch: ['matches', 'remove-player'] as const,

  // Event mutations
  createEvent: ['events', 'create'] as const,
  updateEvent: ['events', 'update'] as const,
  deleteEvent: ['events', 'delete'] as const,
} as const;

export type MutationKeys = typeof MUTATION_KEYS;