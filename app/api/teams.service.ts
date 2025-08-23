import api from '@/lib/axios';
import { TeamDto, CreateTeamRequest, UpdateTeamRequest, Slice, PaginationParams } from './types';

/**
 * Teams API service
 */
export class TeamsService {
  /**
   * Create a new team
   * POST /institutions/{institutionId}/teams
   */
  static async createTeam(institutionId: number, data: CreateTeamRequest): Promise<TeamDto> {
    const response = await api.post<TeamDto>(`/institutions/${institutionId}/teams`, data);
    return response.data;
  }

  /**
   * Get team by ID
   * GET /institutions/{institutionId}/teams/{id}
   */
  static async getTeam(institutionId: number, teamId: number): Promise<TeamDto> {
    const response = await api.get<TeamDto>(`/institutions/${institutionId}/teams/${teamId}`);
    return response.data;
  }

  /**
   * Update team by ID
   * PUT /institutions/{institutionId}/teams/{id}
   */
  static async updateTeam(institutionId: number, teamId: number, data: UpdateTeamRequest): Promise<TeamDto> {
    const response = await api.put<TeamDto>(`/institutions/${institutionId}/teams/${teamId}`, data);
    return response.data;
  }

  /**
   * Delete team by ID
   * DELETE /institutions/{institutionId}/teams/{id}
   */
  static async deleteTeam(institutionId: number, teamId: number): Promise<void> {
    await api.delete(`/institutions/${institutionId}/teams/${teamId}`);
  }

  /**
   * Get teams by institution
   * GET /institutions/{institutionId}/teams
   */
  static async getTeamsByInstitution(
    institutionId: number,
    params?: PaginationParams & { userId?: number }
  ): Promise<Slice<TeamDto>> {
    const response = await api.get<Slice<TeamDto>>(`/institutions/${institutionId}/teams`, {
      params
    });
    return response.data;
  }
}

// Legacy exports for backward compatibility
export const createTeam = (params: { name: string; institutionId: number }) =>
  TeamsService.createTeam(params.institutionId, { name: params.name });

export const getTeam = (params: { teamId: number; institutionId: number }) =>
  TeamsService.getTeam(params.institutionId, params.teamId);
