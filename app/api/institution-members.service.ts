import api from '@/lib/axios';
import { logger } from '@/utils/logger';
import {
  InstitutionMemberDto,
  UpdateInstitutionMemberRequest,
  Slice,
  PaginationParams
} from './types';
import { fetchAllPages } from '@/lib/pagination';

/**
 * Institution Members API service
 */
export class InstitutionMembersService {
  /**
   * Get institution member
   * GET /institutions/{institutionId}/members/{userId}
   */
  static async getMember(institutionId: number, userId: number): Promise<InstitutionMemberDto> {
    const url = `/institutions/${institutionId}/members/${userId}`;
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<InstitutionMemberDto>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  /**
   * Delete institution member
   * DELETE /institutions/{institutionId}/members/{userId}
   */
  static async deleteMember(institutionId: number, userId: number): Promise<void> {
    const url = `/institutions/${institutionId}/members/${userId}`;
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
   * Update institution member
   * PATCH /institutions/{institutionId}/members/{userId}
   */
  static async updateMember(
    institutionId: number,
    userId: number,
    data: UpdateInstitutionMemberRequest
  ): Promise<InstitutionMemberDto> {
    const url = `/institutions/${institutionId}/members/${userId}`;
    logger.debug(`API Call: PATCH ${url}`);
    try {
      const response = await api.patch<InstitutionMemberDto>(url, data);
      logger.debug(`API Call successful: PATCH ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: PATCH ${url}`, error);
      throw error;
    }
  }

  /**
   * Get institution members
   * GET /institutions/{institutionId}/members
   */
  static async getMembers(
    institutionId: number,
    params?: PaginationParams
  ): Promise<InstitutionMemberDto[]> {
    const url = `/institutions/${institutionId}/members`;
    logger.debug(`API Call: GET ${url}`, params ? { params } : '');

    return fetchAllPages(
      async (pageParams) => {
        try {
          const response = await api.get<Slice<InstitutionMemberDto>>(url, {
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
}