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

// Mock data for development
const mockMatchStats: MatchStatsDto = {
  homeGoals: 28,
  awayGoals: 24,
  shotZoneStats: [
    { shotZone: 'LEFT', goals: 4, misses: 3 },
    { shotZone: 'CENTER_LEFT', goals: 6, misses: 2 },
    { shotZone: 'CENTER', goals: 3, misses: 4 },
    { shotZone: 'CENTER_RIGHT', goals: 5, misses: 1 },
    { shotZone: 'RIGHT', goals: 3, misses: 2 },
    { shotZone: 'PENALTY_POINT', goals: 7, misses: 1 }
  ],
  shotResultStats: [
    { shotResult: 'TOP_LEFT', goals: 3, misses: 1 },
    { shotResult: 'TOP_CENTER', goals: 2, misses: 2 },
    { shotResult: 'TOP_RIGHT', goals: 4, misses: 0 },
    { shotResult: 'CENTER_LEFT', goals: 5, misses: 1 },
    { shotResult: 'CENTER', goals: 1, misses: 3 },
    { shotResult: 'CENTER_RIGHT', goals: 6, misses: 2 },
    { shotResult: 'BOTTOM_LEFT', goals: 3, misses: 2 },
    { shotResult: 'BOTTOM_CENTER', goals: 2, misses: 1 },
    { shotResult: 'BOTTOM_RIGHT', goals: 2, misses: 1 },
    { shotResult: 'OUTSIDE', goals: 0, misses: 8 },
    { shotResult: 'CLANK', goals: 0, misses: 4 }
  ],
  goalkeeperSavesPerShotZone: [
    { shotZone: 'LEFT', saves: 3, goalsAllowed: 4 },
    { shotZone: 'CENTER_LEFT', saves: 5, goalsAllowed: 3 },
    { shotZone: 'CENTER', saves: 2, goalsAllowed: 5 },
    { shotZone: 'CENTER_RIGHT', saves: 4, goalsAllowed: 2 },
    { shotZone: 'RIGHT', saves: 3, goalsAllowed: 2 },
    { shotZone: 'PENALTY_POINT', saves: 2, goalsAllowed: 6 }
  ],
  goalkeeperSavesPerShotResult: [
    { shotResult: 'TOP_LEFT', saves: 2, goalsAllowed: 2 },
    { shotResult: 'TOP_CENTER', saves: 1, goalsAllowed: 3 },
    { shotResult: 'TOP_RIGHT', saves: 3, goalsAllowed: 1 },
    { shotResult: 'CENTER_LEFT', saves: 4, goalsAllowed: 2 },
    { shotResult: 'CENTER', saves: 1, goalsAllowed: 3 },
    { shotResult: 'CENTER_RIGHT', saves: 5, goalsAllowed: 3 },
    { shotResult: 'BOTTOM_LEFT', saves: 2, goalsAllowed: 3 },
    { shotResult: 'BOTTOM_CENTER', saves: 1, goalsAllowed: 2 },
    { shotResult: 'BOTTOM_RIGHT', saves: 2, goalsAllowed: 1 }
  ],
  foulCount: [
    { foulType: 'WALKING', count: 3 },
    { foulType: 'DOUBLE_DRIBBLE', count: 2 },
    { foulType: 'FOUL', count: 5 },
    { foulType: 'PENALTY', count: 2 },
    { foulType: 'PASSIVE', count: 1 }
  ],
  turnovers: [
    { reason: 'BAD_PASS', count: 8 },
    { reason: 'BAD_CONTROL', count: 4 }
  ]
};

const mockTeamStats: TeamStatsDto = {
  wins: 12,
  losses: 8,
  draws: 3,
  matchesPlayed: 23,
  shotZoneStats: [
    { shotZone: "LEFT", goals: 45, misses: 28 },
    { shotZone: "CENTER_LEFT", goals: 67, misses: 19 },
    { shotZone: "CENTER", goals: 38, misses: 41 },
    { shotZone: "CENTER_RIGHT", goals: 52, misses: 15 },
    { shotZone: "RIGHT", goals: 41, misses: 23 },
    { shotZone: "PENALTY_POINT", goals: 78, misses: 12 },
  ],
  shotResultStats: [
    { shotResult: "TOP_LEFT", goals: 28, misses: 12 },
    { shotResult: "TOP_CENTER", goals: 19, misses: 18 },
    { shotResult: "TOP_RIGHT", goals: 35, misses: 8 },
    { shotResult: "CENTER_LEFT", goals: 48, misses: 15 },
    { shotResult: "CENTER", goals: 15, misses: 32 },
    { shotResult: "CENTER_RIGHT", goals: 58, misses: 21 },
    { shotResult: "BOTTOM_LEFT", goals: 31, misses: 19 },
    { shotResult: "BOTTOM_CENTER", goals: 22, misses: 14 },
    { shotResult: "BOTTOM_RIGHT", goals: 25, misses: 11 },
    { shotResult: "OUTSIDE", goals: 0, misses: 89 },
    { shotResult: "CLANK", goals: 0, misses: 47 },
  ],
  goalkeeperSavesPerShotZone: [
    { shotZone: "LEFT", saves: 34, goalsAllowed: 28 },
    { shotZone: "CENTER_LEFT", saves: 52, goalsAllowed: 19 },
    { shotZone: "CENTER", saves: 25, goalsAllowed: 41 },
    { shotZone: "CENTER_RIGHT", saves: 41, goalsAllowed: 15 },
    { shotZone: "RIGHT", saves: 31, goalsAllowed: 23 },
    { shotZone: "PENALTY_POINT", saves: 18, goalsAllowed: 12 },
  ],
  goalkeeperSavesPerShotResult: [
    { shotResult: "TOP_LEFT", saves: 22, goalsAllowed: 12 },
    { shotResult: "TOP_CENTER", saves: 14, goalsAllowed: 18 },
    { shotResult: "TOP_RIGHT", saves: 28, goalsAllowed: 8 },
    { shotResult: "CENTER_LEFT", saves: 38, goalsAllowed: 15 },
    { shotResult: "CENTER", saves: 12, goalsAllowed: 32 },
    { shotResult: "CENTER_RIGHT", saves: 45, goalsAllowed: 21 },
    { shotResult: "BOTTOM_LEFT", saves: 24, goalsAllowed: 19 },
    { shotResult: "BOTTOM_CENTER", saves: 17, goalsAllowed: 14 },
    { shotResult: "BOTTOM_RIGHT", saves: 19, goalsAllowed: 11 },
  ],
  foulCount: [
    { foulType: "WALKING", count: 34 },
    { foulType: "DOUBLE_DRIBBLE", count: 21 },
    { foulType: "FOUL", count: 58 },
    { foulType: "PENALTY", count: 19 },
    { foulType: "PASSIVE", count: 12 },
  ],
  turnoverPerMatch: 8.7,
};

const mockTeamMemberStats: TeamMemberStatsDto = {
  goals: 12,
  shotZoneStats: [
    { shotZone: 'LEFT', goals: 2, misses: 1 },
    { shotZone: 'CENTER_LEFT', goals: 3, misses: 1 },
    { shotZone: 'CENTER', goals: 1, misses: 2 },
    { shotZone: 'CENTER_RIGHT', goals: 3, misses: 0 },
    { shotZone: 'RIGHT', goals: 2, misses: 1 },
    { shotZone: 'PENALTY_POINT', goals: 1, misses: 0 }
  ],
  shotResultStats: [
    { shotResult: 'TOP_LEFT', goals: 1, misses: 0 },
    { shotResult: 'TOP_CENTER', goals: 1, misses: 1 },
    { shotResult: 'TOP_RIGHT', goals: 2, misses: 0 },
    { shotResult: 'CENTER_LEFT', goals: 2, misses: 0 },
    { shotResult: 'CENTER', goals: 0, misses: 1 },
    { shotResult: 'CENTER_RIGHT', goals: 3, misses: 1 },
    { shotResult: 'BOTTOM_LEFT', goals: 1, misses: 1 },
    { shotResult: 'BOTTOM_CENTER', goals: 1, misses: 0 },
    { shotResult: 'BOTTOM_RIGHT', goals: 1, misses: 0 },
    { shotResult: 'OUTSIDE', goals: 0, misses: 3 },
    { shotResult: 'CLANK', goals: 0, misses: 2 }
  ],
  goalkeeperSavesPerShotZone: [
    { shotZone: 'LEFT', saves: 1, goalsAllowed: 2 },
    { shotZone: 'CENTER_LEFT', saves: 2, goalsAllowed: 1 },
    { shotZone: 'CENTER', saves: 1, goalsAllowed: 2 },
    { shotZone: 'CENTER_RIGHT', saves: 2, goalsAllowed: 3 },
    { shotZone: 'RIGHT', saves: 1, goalsAllowed: 2 },
    { shotZone: 'PENALTY_POINT', saves: 0, goalsAllowed: 1 }
  ],
  goalkeeperSavesPerShotResult: [
    { shotResult: 'TOP_LEFT', saves: 1, goalsAllowed: 1 },
    { shotResult: 'TOP_CENTER', saves: 0, goalsAllowed: 1 },
    { shotResult: 'TOP_RIGHT', saves: 1, goalsAllowed: 2 },
    { shotResult: 'CENTER_LEFT', saves: 1, goalsAllowed: 2 },
    { shotResult: 'CENTER', saves: 0, goalsAllowed: 1 },
    { shotResult: 'CENTER_RIGHT', saves: 2, goalsAllowed: 3 },
    { shotResult: 'BOTTOM_LEFT', saves: 1, goalsAllowed: 1 },
    { shotResult: 'BOTTOM_CENTER', saves: 0, goalsAllowed: 1 },
    { shotResult: 'BOTTOM_RIGHT', saves: 1, goalsAllowed: 0 }
  ],
  matchesPlayed: 8,
  foulCount: [
    { foulType: 'WALKING', count: 2 },
    { foulType: 'DOUBLE_DRIBBLE', count: 1 },
    { foulType: 'FOUL', count: 3 },
    { foulType: 'PENALTY', count: 1 },
    { foulType: 'PASSIVE', count: 0 }
  ]
};

const mockMatchAssignmentStats: MatchAssignmentStatsDto = {
  goals: 3,
  shotZoneGoalPercentage: [
    { shotZone: 'LEFT', goals: 1, misses: 0 },
    { shotZone: 'CENTER_LEFT', goals: 1, misses: 1 },
    { shotZone: 'CENTER', goals: 0, misses: 2 },
    { shotZone: 'CENTER_RIGHT', goals: 1, misses: 0 },
    { shotZone: 'RIGHT', goals: 0, misses: 1 },
    { shotZone: 'PENALTY_POINT', goals: 0, misses: 0 }
  ],
  shotResultGoalPercentage: [
    { shotResult: 'TOP_LEFT', goals: 1, misses: 0 },
    { shotResult: 'TOP_CENTER', goals: 0, misses: 1 },
    { shotResult: 'TOP_RIGHT', goals: 1, misses: 0 },
    { shotResult: 'CENTER_LEFT', goals: 0, misses: 1 },
    { shotResult: 'CENTER', goals: 0, misses: 1 },
    { shotResult: 'CENTER_RIGHT', goals: 1, misses: 0 },
    { shotResult: 'BOTTOM_LEFT', goals: 0, misses: 0 },
    { shotResult: 'BOTTOM_CENTER', goals: 0, misses: 0 },
    { shotResult: 'BOTTOM_RIGHT', goals: 0, misses: 0 },
    { shotResult: 'OUTSIDE', goals: 0, misses: 2 },
    { shotResult: 'CLANK', goals: 0, misses: 1 }
  ],
  goalkeeperSavesPerShotZone: [
    { shotZone: 'LEFT', saves: 2, goalsAllowed: 1 },
    { shotZone: 'CENTER_LEFT', saves: 3, goalsAllowed: 1 },
    { shotZone: 'CENTER', saves: 1, goalsAllowed: 2 },
    { shotZone: 'CENTER_RIGHT', saves: 2, goalsAllowed: 1 },
    { shotZone: 'RIGHT', saves: 1, goalsAllowed: 0 },
    { shotZone: 'PENALTY_POINT', saves: 0, goalsAllowed: 0 }
  ],
  goalkeeperSavesPerShotResult: [
    { shotResult: 'TOP_LEFT', saves: 1, goalsAllowed: 0 },
    { shotResult: 'TOP_CENTER', saves: 0, goalsAllowed: 1 },
    { shotResult: 'TOP_RIGHT', saves: 1, goalsAllowed: 0 },
    { shotResult: 'CENTER_LEFT', saves: 1, goalsAllowed: 1 },
    { shotResult: 'CENTER', saves: 0, goalsAllowed: 1 },
    { shotResult: 'CENTER_RIGHT', saves: 2, goalsAllowed: 0 },
    { shotResult: 'BOTTOM_LEFT', saves: 1, goalsAllowed: 0 },
    { shotResult: 'BOTTOM_CENTER', saves: 0, goalsAllowed: 0 },
    { shotResult: 'BOTTOM_RIGHT', saves: 1, goalsAllowed: 0 }
  ],
  foulCount: [
    { foulType: 'WALKING', count: 1 },
    { foulType: 'DOUBLE_DRIBBLE', count: 0 },
    { foulType: 'FOUL', count: 2 },
    { foulType: 'PENALTY', count: 0 },
    { foulType: 'PASSIVE', count: 0 }
  ],
  turnovers: [
    { reason: 'BAD_PASS', count: 2 },
    { reason: 'BAD_CONTROL', count: 1 }
  ]
};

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

    // TODO: Uncomment when API is ready
    // try {
    //   const response = await axiosInstance.get(
    //     `institutions/${institutionId}/teams/${teamId}/matches/${matchId}/stats`,
    //   );
    //   logger.debug(`API Call successful: GET ${url}`);
    //   return matchStatsDtoSchema.parse(response.data);
    // } catch (error) {
    //   logger.error(`API Call failed: GET ${url}`, error);
    //   throw error;
    // }

    // Return mock data for now
    return mockMatchStats;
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

    // TODO: Uncomment when API is ready
    // try {
    //   const response = await axiosInstance.get(url);
    //   logger.debug(`API Call successful: GET ${url}`);
    //   return teamStatsDtoSchema.parse(response.data);
    // } catch (error) {
    //   logger.error(`API Call failed: GET ${url}`, error);
    //   throw error;
    // }

    // Return mock data for now
    return mockTeamStats;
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

    // TODO: Uncomment when API is ready
    // try {
    //   const response = await axiosInstance.get(url);
    //   logger.debug(`API Call successful: GET ${url}`);
    //   return teamMemberStatsDtoSchema.parse(response.data);
    // } catch (error) {
    //   logger.error(`API Call failed: GET ${url}`, error);
    //   throw error;
    // }

    // Return mock data for now
    return mockTeamMemberStats;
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

    // TODO: Uncomment when API is ready
    // try {
    //   const response = await axiosInstance.get(url);
    //   logger.debug(`API Call successful: GET ${url}`);
    //   return matchAssignmentStatsDtoSchema.parse(response.data);
    // } catch (error) {
    //   logger.error(`API Call failed: GET ${url}`, error);
    //   throw error;
    // }

    // Return mock data for now
    return mockMatchAssignmentStats;
  }
}
