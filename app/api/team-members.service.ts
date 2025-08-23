import api from '@/lib/axios';
import { TeamMemberDto, CreateTeamMemberRequest, UpdateTeamMemberRequest, Slice, PaginationParams } from './types';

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
    const response = await api.get<TeamMemberDto>(
      `/institutions/${institutionId}/teams/${teamId}/members/${memberId}`
    );
    return response.data;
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
    const response = await api.put<TeamMemberDto>(
      `/institutions/${institutionId}/teams/${teamId}/members/${memberId}`,
      data
    );
    return response.data;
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
    await api.delete(`/institutions/${institutionId}/teams/${teamId}/members/${memberId}`);
  }

  /**
   * Get team members
   * GET /institutions/{institutionId}/teams/{teamId}/members
   */
  static async getTeamMembers(
    institutionId: number,
    teamId: number,
    params?: PaginationParams
  ): Promise<Slice<TeamMemberDto>> {
    const response = await api.get<Slice<TeamMemberDto>>(
      `/institutions/${institutionId}/teams/${teamId}/members`,
      { params }
    );
    return response.data;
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
    const response = await api.post<TeamMemberDto>(
      `/institutions/${institutionId}/teams/${teamId}/members`,
      data
    );
    return response.data;
  }
}