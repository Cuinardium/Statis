// API DTOs and Types for Statis App

// User
export type { CreateUserRequest, UserDto } from './schemas/user.schemas';
export { createUserRequestSchema, userDtoSchema } from './schemas/user.schemas';

// Institution
export type {
  CreateInstitutionRequest,
  UpdateInstitutionRequest,
  UpdateInstitutionMemberRequest,
  InstitutionDto,
  InstitutionMemberDto
} from './schemas/institution.schemas';
export {
  createInstitutionRequestSchema,
  updateInstitutionRequestSchema,
  updateInstitutionMemberRequestSchema,
  institutionDtoSchema,
  institutionMemberDtoSchema
} from './schemas/institution.schemas';

// Team
export type {
  CreateTeamRequest,
  UpdateTeamRequest,
  CreateTeamMemberRequest,
  UpdateTeamMemberRequest,
  TeamDto,
  TeamMemberDto
} from './schemas/team.schemas';
export {
  createTeamRequestSchema,
  updateTeamRequestSchema,
  createTeamMemberRequestSchema,
  updateTeamMemberRequestSchema,
  teamDtoSchema,
  teamMemberDtoSchema
} from './schemas/team.schemas';

// Training absences
export type {
  TrainingAbsenceDto,
  CreateTrainingAbsenceRequest,
} from './schemas/training-absence.schemas';
export {
  trainingAbsenceDtoSchema,
  createTrainingAbsenceRequestSchema,
} from './schemas/training-absence.schemas';

// Training templates
export type {
  TrainingTemplateDto,
  CreateTrainingTemplateRequest,
} from './schemas/training-template.schemas';
export {
  trainingTemplateDtoSchema,
  createTrainingTemplateRequestSchema,
} from './schemas/training-template.schemas';

// Match
export type {
  CreateMatchRequest,
  UpdateMatchRequest,
  AssignPlayerRequest,
  MatchDto,
  AssignmentDto
} from './schemas/match.schemas';
export {
  createMatchRequestSchema,
  updateMatchRequestSchema,
  assignPlayerRequestSchema,
  matchDtoSchema,
  assignmentDtoSchema
} from './schemas/match.schemas';

// Invitation
export type {
  CreateInvitationRequest,
  UpdateInvitationRequest,
  InvitationDto
} from './schemas/invitation.schemas';
export {
  createInvitationRequestSchema,
  updateInvitationRequestSchema,
  invitationDtoSchema
} from './schemas/invitation.schemas';

// Event
export type {
  EventKind,
  ShotResult,
  Zone,
  Sanction,
  FoulType,
  TurnoverReason,
  Side,
  ParticipantRole,
  CreateEventParticipantRequest,
  EventParticipantDto,
  CreateEventRequest,
  UpdateEventRequest,
  EventDto
} from './schemas/event.schemas';
export {
  eventKindSchema,
  shotResultSchema,
  zoneSchema,
  sanctionSchema,
  foulTypeSchema,
  turnoverReasonSchema,
  sideSchema,
  participantRoleSchema,
  createEventParticipantRequestSchema,
  eventParticipantDtoSchema,
  createEventRequestSchema,
  updateEventRequestSchema,
  eventDtoSchema
} from './schemas/event.schemas';

// Common enums
export type { UserRole, TeamRole, InvitationStatus } from './schemas/common.schemas';
export {
  userRoleSchema,
  teamRoleSchema,
  invitationStatusSchema
} from './schemas/common.schemas';

// Utility types (pagination, errors, etc.)
export interface PageableObject {
  paged: boolean;
  pageNumber: number;
  pageSize: number;
  offset: number;
  unpaged: boolean;
  sort: SortObject;
}

export interface SortObject {
  sorted: boolean;
  empty: boolean;
  unsorted: boolean;
}

export interface Slice<T> {
  pageable: PageableObject;
  size: number;
  content: T[];
  number: number;
  numberOfElements: number;
  sort: SortObject;
  first: boolean;
  last: boolean;
  empty: boolean;
}

export interface ErrorDto {
  code?: string;
  message?: string;
  details?: Record<string, string>;
}

export type ApiResponse<T> = T;
export type PaginatedResponse<T> = Slice<T>;

export interface PaginationParams {
  page?: number;
  size?: number;
  sort?: string[];
}

export interface UserFilterParams extends PaginationParams {
  userId?: number;
  institutionId?: number;
}

export interface MatchFilterParams extends PaginationParams {
  date?: string;
}

export class ApiError extends Error {
  constructor(
    public status: number,
    public code?: string,
    public details?: Record<string, string>
  ) {
    super(code || `HTTP ${status}`);
    this.name = 'ApiError';
  }
}

export class AuthenticationError extends ApiError {
  constructor() {
    super(401, 'UNAUTHORIZED');
  }
}

export class ForbiddenError extends ApiError {
  constructor() {
    super(403, 'FORBIDDEN');
  }
}

export class NotFoundError extends ApiError {
  constructor(resource?: string) {
    super(404, 'NOT_FOUND', resource ? { resource } : undefined);
  }
}

export class ValidationError extends ApiError {
  constructor(details?: Record<string, string>) {
    super(400, 'VALIDATION_ERROR', details);
  }
}

export class ConflictError extends ApiError {
  constructor(details?: Record<string, string>) {
    super(409, 'CONFLICT', details);
  }
}

// Stats
export type {
  ShotZoneStats,
  ShotResultStats,
  GoalkeeperSavesPerShotZone,
  GoalkeeperSavesPerShotResult,
  FoulCount,
  TurnoverCount,
  MatchStatsDto
} from './schemas/stats.schemas';
export {
  shotZoneStatsSchema,
  shotResultStatsSchema,
  goalkeeperSavesPerShotZoneSchema,
  goalkeeperSavesPerShotResultSchema,
  foulCountSchema,
  turnoverCountSchema,
  matchStatsDtoSchema
} from './schemas/stats.schemas';
