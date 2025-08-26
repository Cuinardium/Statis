import api from '@/lib/axios';
import { logger } from '@/utils/logger';
import { TeamMemberDto, CreateTeamMemberRequest, UpdateTeamMemberRequest, Slice, PaginationParams } from './types';
import { fetchAllPages } from '@/lib/pagination';

/**
 * Team Members API service
 */
export class TeamMembersService {
  /**
   * Get a specific team member
   * GET /institutions/{institutionId}/teams/{teamId}/members/{memberId}
   */
  static async getTeamMember(
    institutionId: number,
    teamId: number,
    memberId: number
  ): Promise<TeamMemberDto> {
    const url = `/institutions/${institutionId}/teams/${teamId}/members/${memberId}`;
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<TeamMemberDto>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  /**
   * Update a team member
   * PUT /institutions/{institutionId}/teams/{teamId}/members/{memberId}
   */
  static async updateTeamMember(
    institutionId: number,
    teamId: number,
    memberId: number,
    data: UpdateTeamMemberRequest
  ): Promise<TeamMemberDto> {
    const url = `/institutions/${institutionId}/teams/${teamId}/members/${memberId}`;
    logger.debug(`API Call: PUT ${url}`);
    try {
      const response = await api.put<TeamMemberDto>(url, data);
      logger.debug(`API Call successful: PUT ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: PUT ${url}`, error);
      throw error;
    }
  }

  /**
   * Delete a team member
   * DELETE /institutions/{institutionId}/teams/{teamId}/members/{memberId}
   */
  static async deleteTeamMember(
    institutionId: number,
    teamId: number,
    memberId: number
  ): Promise<void> {
    const url = `/institutions/${institutionId}/teams/${teamId}/members/${memberId}`;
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
   * Get team members
   * GET /institutions/{institutionId}/teams/{teamId}/members
   */
  static async getTeamMembers(
    institutionId: number,
    teamId: number,
    params?: PaginationParams
  ): Promise<TeamMemberDto[]> {
    const url = `/institutions/${institutionId}/teams/${teamId}/members`;
    logger.debug(`API Call: GET ${url}`, params ? { params } : '');

    return fetchAllPages(
      async (pageParams) => {
        try {
          const response = await api.get<Slice<TeamMemberDto>>(url, {
            params: { ...params, ...pageParams }
          });
          logger.debug(`API Call successful: GET ${url} (page ${pageParams.page})`);
          return response.data;
        } catch (error) {
          logger.error(`API Call failed: GET ${url}`, error);
          throw error;
        }
      },
      params
    );
  }

  /**
   * Add a member to a team
   * POST /institutions/{institutionId}/teams/{teamId}/members
   */
  static async addTeamMember(
    institutionId: number,
    teamId: number,
    data: CreateTeamMemberRequest
  ): Promise<TeamMemberDto> {
    const url = `/institutions/${institutionId}/teams/${teamId}/members`;
    logger.debug(`API Call: POST ${url}`);
    try {
      const response = await api.post<TeamMemberDto>(url, data);
      logger.debug(`API Call successful: POST ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: POST ${url}`, error);
      throw error;
    }
  }
}