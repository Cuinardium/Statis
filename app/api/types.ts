// API DTOs and Types for Statis App
// Generated from OpenAPI specification

// Base types
export type UserRole = 'CREATOR' | 'ADMIN' | 'MEMBER';
export type TeamRole = 'PLAYER' | 'GOALKEEPER';
export type InvitationStatus = 'PENDING' | 'ACCEPTED' | 'DECLINED';

// Pagination types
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

// Error handling
export interface ErrorDto {
  code?: string;
  message?: string;
  details?: Record<string, string>;
}

// User DTOs
export interface UserDto {
  id: number;
  sub: string;
  name: string;
  email: string;
  birthDate: string;
  url: string;
  institutionUrl?: string;
  teamUrls: string[];
}

export interface CreateUserRequest {
  name: string;
  birthDate: string;
}

// Institution DTOs
export interface InstitutionDto {
  id: number;
  name: string;
  url: string;
}

export interface CreateInstitutionRequest {
  name: string;
}

export interface UpdateInstitutionRequest {
  name: string;
}

// Team DTOs
export interface TeamDto {
  id: number;
  name: string;
  url: string;
}

export interface CreateTeamRequest {
  name: string;
}

export interface UpdateTeamRequest {
  name: string;
}

// Team Member DTOs
export interface TeamMemberDto {
  userId: number;
  teamId: number;
  shirtNumber: number;
  teamRole: TeamRole;
  url: string;
}

export interface CreateTeamMemberRequest {
  userId: number;
  shirtNumber: number;
  role: TeamRole;
}

export interface UpdateTeamMemberRequest {
  shirtNumber: number;
}

// Match DTOs
export interface MatchDto {
  id: number;
  opponent: string;
  datetime: string;
  location: string;
  teamId: number;
  url: string;
}

export interface CreateMatchRequest {
  opponent: string;
  datetime: string;
  location: string;
}

export interface UpdateMatchRequest {
  opponent: string;
  datetime: string;
  location: string;
}

// Invitation DTOs
export interface InvitationDto {
  id: number;
  inviteeId: number;
  institutionId: number;
  status: InvitationStatus;
  institutionName: string;
  url: string;
}

export interface CreateInvitationRequest {
  inviteeEmail: string;
  institutionId?: number;
}

export interface UpdateInvitationRequest {
  status: InvitationStatus;
}

// Institution Member DTOs
export interface InstitutionMemberDto {
  institutionId: number;
  userId: number;
  role: UserRole;
}

export interface UpdateInstitutionMemberRequest {
  role: UserRole;
}

// Match Assignment DTOs
export interface AssignmentDto {
  matchId: number;
  userId: number;
  url: string;
}

export interface AssignPlayerRequest {
  playerId: number;
}

// API Response types
export type ApiResponse<T> = T;
export type PaginatedResponse<T> = Slice<T>;

// Query parameter types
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

// Error types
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
