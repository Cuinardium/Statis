import api from '@/lib/axios';
import {
  MatchDto,
  CreateMatchRequest,
  UpdateMatchRequest,
  AssignmentDto,
  AssignPlayerRequest,
  Slice,
  PaginationParams,
  MatchFilterParams
} from './types';

/**
 * Matches API service
 */
export class MatchesService {
  /**
   * Get match by ID
   * GET /institutions/{institutionId}/teams/{teamId}/matches/{matchId}
   */
  static async getMatch(
    institutionId: number,
    teamId: number,
    matchId: number
  ): Promise<MatchDto> {
    const response = await api.get<MatchDto>(
      `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}`
    );
    return response.data;
  }

  /**
   * Update match by ID
   * PUT /institutions/{institutionId}/teams/{teamId}/matches/{matchId}
   */
  static async updateMatch(
    institutionId: number,
    teamId: number,
    matchId: number,
    data: UpdateMatchRequest
  ): Promise<MatchDto> {
    const response = await api.put<MatchDto>(
      `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}`,
      data
    );
    return response.data;
  }

  /**
   * Delete match by ID
   * DELETE /institutions/{institutionId}/teams/{teamId}/matches/{matchId}
   */
  static async deleteMatch(
    institutionId: number,
    teamId: number,
    matchId: number
  ): Promise<void> {
    await api.delete(`/institutions/${institutionId}/teams/${teamId}/matches/${matchId}`);
  }

  /**
   * Get matches by team
   * GET /institutions/{institutionId}/teams/{teamId}/matches
   */
  static async getMatchesByTeam(
    institutionId: number,
    teamId: number,
    params?: MatchFilterParams
  ): Promise<Slice<MatchDto>> {
    const response = await api.get<Slice<MatchDto>>(
      `/institutions/${institutionId}/teams/${teamId}/matches`,
      { params }
    );
    return response.data;
  }

  /**
   * Create a new match
   * POST /institutions/{institutionId}/teams/{teamId}/matches
   */
  static async createMatch(
    institutionId: number,
    teamId: number,
    data: CreateMatchRequest
  ): Promise<MatchDto> {
    const response = await api.post<MatchDto>(
      `/institutions/${institutionId}/teams/${teamId}/matches`,
      data
    );
    return response.data;
  }

  /**
   * Get players assigned to match
   * GET /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/players
   */
  static async getMatchPlayers(
    institutionId: number,
    teamId: number,
    matchId: number,
    params?: PaginationParams & { userId?: number }
  ): Promise<Slice<AssignmentDto>> {
    const response = await api.get<Slice<AssignmentDto>>(
      `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/players`,
      { params }
    );
    return response.data;
  }

  /**
   * Assign player to match
   * POST /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/players
   */
  static async assignPlayerToMatch(
    institutionId: number,
    teamId: number,
    matchId: number,
    data: AssignPlayerRequest
  ): Promise<AssignmentDto> {
    const response = await api.post<AssignmentDto>(
      `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/players`,
      data
    );
    return response.data;
  }

  /**
   * Remove player from match
   * DELETE /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/players/{playerId}
   */
  static async removePlayerFromMatch(
    institutionId: number,
    teamId: number,
    matchId: number,
    playerId: number
  ): Promise<void> {
    await api.delete(
      `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/players/${playerId}`
    );
  }
}