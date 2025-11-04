import api from "@/lib/axios";
import { TrainingDto } from "./schemas/training.schemas";
import { logger } from "@/utils/logger";
import { PaginationParams, Slice } from "./types";
import { fetchAllPages } from "@/lib/pagination";

export class TrainingsService {
  /**
   * Get trainings
   * GET /trainings
   */
  static async getTrainings(institutionId: number, teamIds?: number[], params?: PaginationParams): Promise<TrainingDto[]> {
    const url = `/institutions/${institutionId}/trainings`;
    logger.debug(`API Call: GET ${url}`);
    return fetchAllPages(
        async (pageParams) => {
          try {
            const response = await api.get<Slice<TrainingDto>>(url, {
              params: { ...params, ...pageParams, teamIds }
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
}