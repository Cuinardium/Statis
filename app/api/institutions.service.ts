import api from '@/lib/axios';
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
    const response = await api.post<InstitutionDto>('/institutions', data);
    return response.data;
  }

  /**
   * Get institution by ID
   * GET /institutions/{id}
   */
  static async getInstitution(id: number): Promise<InstitutionDto> {
    const response = await api.get<InstitutionDto>(`/institutions/${id}`);
    return response.data;
  }

  /**
   * Update institution by ID
   * PUT /institutions/{id}
   */
  static async updateInstitution(id: number, data: UpdateInstitutionRequest): Promise<InstitutionDto> {
    const response = await api.put<InstitutionDto>(`/institutions/${id}`, data);
    return response.data;
  }
}

// Legacy exports for backward compatibility
export const createInstitution = InstitutionsService.createInstitution;
export const getInstitution = InstitutionsService.getInstitution;