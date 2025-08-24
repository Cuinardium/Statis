import api from '@/lib/axios';
import { logger } from '@/utils/logger';
import { InstitutionDto, CreateInstitutionRequest, UpdateInstitutionRequest } from './types';

/**
 * Institutions API service
 */
export class InstitutionsService {
  /**
   * Create a new institution
   * POST /institutions
   */
  static async createInstitution(data: CreateInstitutionRequest): Promise<InstitutionDto> {
    const url = '/institutions';
    logger.debug(`API Call: POST ${url}`);
    try {
      const response = await api.post<InstitutionDto>(url, data);
      logger.debug(`API Call successful: POST ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: POST ${url}`, error);
      throw error;
    }
  }

  /**
   * Get institution by ID
   * GET /institutions/{id}
   */
  static async getInstitution(id: number): Promise<InstitutionDto> {
    const url = `/institutions/${id}`;
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<InstitutionDto>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  /**
   * Update institution by ID
   * PUT /institutions/{id}
   */
  static async updateInstitution(id: number, data: UpdateInstitutionRequest): Promise<InstitutionDto> {
    const url = `/institutions/${id}`;
    logger.debug(`API Call: PUT ${url}`);
    try {
      const response = await api.put<InstitutionDto>(url, data);
      logger.debug(`API Call successful: PUT ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: PUT ${url}`, error);
      throw error;
    }
  }
}

// Legacy exports for backward compatibility
export const createInstitution = InstitutionsService.createInstitution;
export const getInstitution = InstitutionsService.getInstitution;