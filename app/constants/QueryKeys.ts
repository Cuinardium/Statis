/**
 * Standardized Query Keys for TanStack Query
 * This ensures consistency across the entire application
 */

export const QUERY_KEYS = {
  // User queries
  currentUser: ['current-user'] as const,
  user: (id: number) => ['user', id] as const,

  // Invitation queries
  userInvitations: ['user-invitations'] as const,

  // Institution queries
  institution: (id: number) => ['institution', id] as const,

  // Team queries
  teams: (institutionId: number) => ['teams', institutionId] as const,
  team: (institutionId: number, teamId: number) => ['team', institutionId, teamId] as const,

  // Team member queries
  teamMembers: (institutionId: number, teamId: number) => ['team-members', institutionId, teamId] as const,
  teamMember: (institutionId: number, teamId: number, memberId: number) => ['team-member', institutionId, teamId, memberId] as const,

  // Institution member queries
  institutionMembers: (institutionId: number) => ['institution-members', institutionId] as const,
  institutionMember: (institutionId: number | undefined, userId: number | undefined) => ['institution-member', institutionId, userId] as const,

  // Training absences
  trainingAbsences: (institutionId: number, trainingId: number) =>
    ['training-absences', institutionId, trainingId] as const,
  trainingMembers: (institutionId: number, trainingId: number, teamIds: number[]) => [
    "trainingMembers",
    institutionId,
    trainingId,
    ...teamIds,
  ],

  trainingTemplates: (institutionId: number) => ['training-templates', institutionId] as const,

  // Match queries
  matches: (institutionId: number, teamId: number) => ['matches', institutionId, teamId] as const,
  match: (institutionId: number, teamId: number, matchId: number) => ['match', institutionId, teamId, matchId] as const,
  matchPlayers: (institutionId: number, teamId: number, matchId: number) => ['match-players', institutionId, teamId, matchId] as const,
  
  // Event queries
  matchEvents: (institutionId: number, teamId: number, matchId: number) => ['match-events', institutionId, teamId, matchId] as const,
  
  // Stats queries
  matchStats: (institutionId: number, teamId: number, matchId: number) => ['match-stats', institutionId, teamId, matchId] as const,
  teamStats: (institutionId: number, teamId: number) => ['team-stats', institutionId, teamId] as const,
  teamMemberStats: (institutionId: number, teamId: number, memberId: number) => ['team-member-stats', institutionId, teamId, memberId] as const,
  matchAssignmentStats: (institutionId: number, teamId: number, matchId: number, playerId: number) => ['match-assignment-stats', institutionId, teamId, matchId, playerId] as const,
  matchAssignmentsStatsAll: (institutionId: number, teamId: number, matchId: number) => ['match-assignment-stats', institutionId, teamId, matchId] as const,
} as const;

export type QueryKeys = typeof QUERY_KEYS;
