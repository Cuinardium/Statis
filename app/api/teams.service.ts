import api from '@/lib/axios';
import { logger } from '@/utils/logger';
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
    const url = `/institutions/${institutionId}/teams`;
    logger.debug(`API Call: POST ${url}`);
    try {
      const response = await api.post<TeamDto>(url, data);
      logger.debug(`API Call successful: POST ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: POST ${url}`, error);
      throw error;
    }
  }

  /**
   * Get team by ID
   * GET /institutions/{institutionId}/teams/{id}
   */
  static async getTeam(institutionId: number, teamId: number): Promise<TeamDto> {
    const url = `/institutions/${institutionId}/teams/${teamId}`;
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<TeamDto>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  /**
   * Update team by ID
   * PUT /institutions/{institutionId}/teams/{id}
   */
  static async updateTeam(institutionId: number, teamId: number, data: UpdateTeamRequest): Promise<TeamDto> {
    const url = `/institutions/${institutionId}/teams/${teamId}`;
    logger.debug(`API Call: PUT ${url}`);
    try {
      const response = await api.put<TeamDto>(url, data);
      logger.debug(`API Call successful: PUT ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: PUT ${url}`, error);
      throw error;
    }
  }

  /**
   * Delete team by ID
   * DELETE /institutions/{institutionId}/teams/{id}
   */
  static async deleteTeam(institutionId: number, teamId: number): Promise<void> {
    const url = `/institutions/${institutionId}/teams/${teamId}`;
    logger.debug(`API Call: DELETE ${url}`);
    try {
      await api.delete(url);
      logger.debug(`API Call successful: DELETE ${url}`);
    } catch (error) {
      logger.error(`API Call failed: DELETE ${url}`, error);
      throw error;
    }
  }

  /**
   * Get teams by institution
   * GET /institutions/{institutionId}/teams
   */
  static async getTeamsByInstitution(
    institutionId: number,
    params?: PaginationParams & { userId?: number }
  ): Promise<Slice<TeamDto>> {
    const url = `/institutions/${institutionId}/teams`;
    logger.debug(`API Call: GET ${url}`, params ? { params } : '');
    try {
      const response = await api.get<Slice<TeamDto>>(url, { params });
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }
}

// Legacy exports for backward compatibility
export const createTeam = (params: { name: string; institutionId: number }) =>
  TeamsService.createTeam(params.institutionId, { name: params.name });

export const getTeam = (params: { teamId: number; institutionId: number }) =>
  TeamsService.getTeam(params.institutionId, params.teamId);
