import api from "@/lib/axios";
import { logger } from "@/utils/logger";
import {
  CreateTrainingTemplateRequest,
  TrainingTemplateDto,
} from "./types";

const baseUrl = (institutionId: number) => `/institutions/${institutionId}/training-templates`;

export class TrainingTemplatesService {
  static async getTrainingTemplates(institutionId: number): Promise<TrainingTemplateDto[]> {
    const url = baseUrl(institutionId);
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<TrainingTemplateDto[]>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  static async createTrainingTemplate(
    institutionId: number,
    data: CreateTrainingTemplateRequest,
  ): Promise<TrainingTemplateDto> {
    const url = baseUrl(institutionId);
    logger.debug(`API Call: POST ${url}`);
    try {
      const response = await api.post<TrainingTemplateDto>(url, data);
      logger.debug(`API Call successful: POST ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: POST ${url}`, error);
      throw error;
    }
  }

  static async deleteTrainingTemplate(
    institutionId: number,
    templateId: number,
  ): Promise<void> {
    const url = `${baseUrl(institutionId)}/${templateId}`;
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

