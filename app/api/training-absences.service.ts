import api from "@/lib/axios";
import axios from "axios";
import { logger } from "@/utils/logger";
import {
  CreateTrainingAbsenceRequest,
  TrainingAbsenceDto,
} from "./types";

const baseUrl = (institutionId: number, trainingId: number) =>
  `/institutions/${institutionId}/trainings/${trainingId}/absences`;

export class TrainingAbsencesService {
  static async getTrainingAbsences(
    institutionId: number,
    trainingId: number,
  ): Promise<TrainingAbsenceDto[]> {
    const url = baseUrl(institutionId, trainingId);
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<TrainingAbsenceDto[]>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      if (axios.isAxiosError(error) && error.response?.status === 404) {
        logger.debug(`No absences found for ${url}; returning empty list`);
        return [];
      }
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  static async createTrainingAbsence(
    institutionId: number,
    trainingId: number,
    data: CreateTrainingAbsenceRequest,
  ): Promise<TrainingAbsenceDto> {
    const url = baseUrl(institutionId, trainingId);
    logger.debug(`API Call: POST ${url}`);
    try {
      const response = await api.post<TrainingAbsenceDto>(url, data);
      logger.debug(`API Call successful: POST ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: POST ${url}`, error);
      throw error;
    }
  }

  static async deleteTrainingAbsence(
    institutionId: number,
    trainingId: number,
    userId: number,
  ): Promise<void> {
    const url = `${baseUrl(institutionId, trainingId)}/${userId}`;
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

