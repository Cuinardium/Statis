import axiosInstance from "@/lib/axios";
import {
  MatchStatsDto,
  matchStatsDtoSchema,
  TeamStatsDto,
  teamStatsDtoSchema,
  TeamMemberStatsDto,
  teamMemberStatsDtoSchema,
  MatchAssignmentStatsDto,
  matchAssignmentStatsDtoSchema,
} from "./schemas/stats.schemas";
import { logger } from "@/utils/logger";

export class StatsService {
  /**
   * Get match statistics
   * @param institutionId - The institution ID
   * @param teamId - The team ID
   * @param matchId - The match ID
   * @returns Promise with match statistics
   */
  static async getMatchStats(
    institutionId: number,
    teamId: number,
    matchId: number,
  ): Promise<MatchStatsDto> {
    const url = `institutions/${institutionId}/teams/${teamId}/matches/${matchId}/stats`;
    logger.debug(`API Call: GET ${url} - MOCKED`);

    try {
      const response = await axiosInstance.get(
        `institutions/${institutionId}/teams/${teamId}/matches/${matchId}/stats`,
      );
      logger.debug(`API Call successful: GET ${url}`);
      return matchStatsDtoSchema.parse(response.data);
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

/**
    * Get team statistics
    * @param institutionId - The institution ID
    * @param teamId - The team ID
    * @returns Promise with team statistics
    */
  static async getTeamStats(
    institutionId: number,
    teamId: number,
  ): Promise<TeamStatsDto> {
    const url = `institutions/${institutionId}/teams/${teamId}/stats`;
    logger.debug(`API Call: GET ${url} - MOCKED`);

    try {
      const response = await axiosInstance.get(url);
      logger.debug(`API Call successful: GET ${url}`);
      return teamStatsDtoSchema.parse(response.data);
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  /**
   * Get team member statistics
   * @param institutionId - The institution ID
   * @param teamId - The team ID
   * @param memberId - The member ID
   * @returns Promise with team member statistics
   */
  static async getTeamMemberStats(
    institutionId: number,
    teamId: number,
    memberId: number,
  ): Promise<TeamMemberStatsDto> {
    const url = `institutions/${institutionId}/teams/${teamId}/members/${memberId}/stats`;
    logger.debug(`API Call: GET ${url} - MOCKED`);

    try {
      const response = await axiosInstance.get(url);
      logger.debug(`API Call successful: GET ${url}`);
      return teamMemberStatsDtoSchema.parse(response.data);
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  /**
   * Get match assignment statistics
   * @param institutionId - The institution ID
   * @param teamId - The team ID
   * @param matchId - The match ID
   * @param playerId - The player ID
   * @returns Promise with match assignment statistics
   */
  static async getMatchAssignmentStats(
    institutionId: number,
    teamId: number,
    matchId: number,
    playerId: number,
  ): Promise<MatchAssignmentStatsDto> {
    const url = `institutions/${institutionId}/teams/${teamId}/matches/${matchId}/players/${playerId}/stats`;
    logger.debug(`API Call: GET ${url} - MOCKED`);

    try {
      const response = await axiosInstance.get(url);
      logger.debug(`API Call successful: GET ${url}`);
      return matchAssignmentStatsDtoSchema.parse(response.data);
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }
}
