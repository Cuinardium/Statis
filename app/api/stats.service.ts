import axiosInstance from '@/lib/axios';
import { MatchStatsDto, matchStatsDtoSchema } from './schemas/stats.schemas';

export class StatsService {
  private static readonly BASE_PATH = '/institutions';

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
    matchId: number
  ): Promise<MatchStatsDto> {
    const response = await axiosInstance.get(
      `${this.BASE_PATH}/${institutionId}/teams/${teamId}/matches/${matchId}/stats`
    );
    return matchStatsDtoSchema.parse(response.data);
  }
}

