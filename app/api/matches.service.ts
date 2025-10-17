import api from '@/lib/axios';
import { logger } from '@/utils/logger';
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
import { fetchAllPages } from '@/lib/pagination';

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
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}`;
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<MatchDto>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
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
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}`;
    logger.debug(`API Call: PUT ${url}`);
    try {
      const response = await api.put<MatchDto>(url, data);
      logger.debug(`API Call successful: PUT ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: PUT ${url}`, error);
      throw error;
    }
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
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}`;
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
   * Get all matches for an institution (across all teams)
   */
  static async getMatchesByInstitution(
      institutionId: number,
      teamIds: number[],
      params?: MatchFilterParams
  ): Promise<MatchDto[]> {
    if (!teamIds || teamIds.length === 0) {
      return [];
    }

    const allMatches: MatchDto[][] = await Promise.all(
        teamIds.map((teamId) =>
            MatchesService.getMatchesByTeam(institutionId, teamId, params)
        )
    );

    // Flatten and sort by datetime
    return allMatches
        .flat()
        .sort((a, b) => new Date(a.datetime).getTime() - new Date(b.datetime).getTime());
  }


  /**
   * Get matches by team
   * GET /institutions/{institutionId}/teams/{teamId}/matches
   */
  static async getMatchesByTeam(
    institutionId: number,
    teamId: number,
    params?: MatchFilterParams
  ): Promise<MatchDto[]> {
    const url = `/institutions/${institutionId}/teams/${teamId}/matches`;
    logger.debug(`API Call: GET ${url}`, params ? { params } : '');

    return fetchAllPages(
      async (pageParams) => {
        try {
          const response = await api.get<Slice<MatchDto>>(url, {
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
   * Create a new match
   * POST /institutions/{institutionId}/teams/{teamId}/matches
   */
  static async createMatch(
    institutionId: number,
    teamId: number,
    data: CreateMatchRequest
  ): Promise<MatchDto> {
    const url = `/institutions/${institutionId}/teams/${teamId}/matches`;
    logger.debug(`API Call: POST ${url}`);
    try {
      const response = await api.post<MatchDto>(url, data);
      logger.debug(`API Call successful: POST ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: POST ${url}`, error);
      throw error;
    }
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
  ): Promise<AssignmentDto[]> {
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/players`;
    logger.debug(`API Call: GET ${url}`, params ? { params } : '');

    return fetchAllPages(
      async (pageParams) => {
        try {
          const response = await api.get<Slice<AssignmentDto>>(url, {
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
   * Assign player to match
   * POST /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/players
   */
  static async assignPlayerToMatch(
    institutionId: number,
    teamId: number,
    matchId: number,
    data: AssignPlayerRequest
  ): Promise<AssignmentDto> {
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/players`;
    logger.debug(`API Call: POST ${url}`);
    try {
      const response = await api.post<AssignmentDto>(url, data);
      logger.debug(`API Call successful: POST ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: POST ${url}`, error);
      throw error;
    }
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
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/players/${playerId}`;
    logger.debug(`API Call: DELETE ${url}`);
    try {
      await api.delete(url);
      logger.debug(`API Call successful: DELETE ${url}`);
    } catch (error) {
      logger.error(`API Call failed: DELETE ${url}`, error);
      throw error;
    }
  }
}