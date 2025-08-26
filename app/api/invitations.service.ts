import api from '@/lib/axios';
import { logger } from '@/utils/logger';
import {
  InvitationDto,
  CreateInvitationRequest,
  UpdateInvitationRequest,
  Slice,
  UserFilterParams
} from './types';
import { fetchAllPages } from '@/lib/pagination';

/**
 * Invitations API service
 */
export class InvitationsService {
  /**
   * Get invitations
   * GET /invitations
   */
  static async getInvitations(params?: UserFilterParams): Promise<InvitationDto[]> {
    const url = '/invitations';
    logger.debug(`API Call: GET ${url}`, params ? { params } : '');

    return fetchAllPages(
      async (pageParams) => {
        try {
          const response = await api.get<Slice<InvitationDto>>(url, {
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
   * Create invitation
   * POST /invitations
   */
  static async createInvitation(data: CreateInvitationRequest): Promise<InvitationDto> {
    const url = '/invitations';
    logger.debug(`API Call: POST ${url}`);
    try {
      const response = await api.post<InvitationDto>(url, data);
      logger.debug(`API Call successful: POST ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: POST ${url}`, error);
      throw error;
    }
  }

  /**
   * Get invitation by ID
   * GET /invitations/{id}
   */
  static async getInvitation(id: number): Promise<InvitationDto> {
    const url = `/invitations/${id}`;
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<InvitationDto>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  /**
   * Delete invitation
   * DELETE /invitations/{id}
   */
  static async deleteInvitation(id: number): Promise<void> {
    const url = `/invitations/${id}`;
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
   * Accept or decline invitation
   * PATCH /invitations/{id}
   */
  static async updateInvitation(id: number, data: UpdateInvitationRequest): Promise<InvitationDto> {
    const url = `/invitations/${id}`;
    logger.debug(`API Call: PATCH ${url}`);
    try {
      const response = await api.patch<InvitationDto>(url, data);
      logger.debug(`API Call successful: PATCH ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: PATCH ${url}`, error);
      throw error;
    }
  }
}


