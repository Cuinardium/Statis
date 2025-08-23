import api from '@/lib/axios';
import {
  InvitationDto,
  CreateInvitationRequest,
  UpdateInvitationRequest,
  Slice,
  UserFilterParams
} from './types';

/**
 * Invitations API service
 */
export class InvitationsService {
  /**
   * Get invitations
   * GET /invitations
   */
  static async getInvitations(params?: UserFilterParams): Promise<Slice<InvitationDto>> {
    const response = await api.get<Slice<InvitationDto>>('/invitations', { params });
    return response.data;
  }

  /**
   * Create invitation
   * POST /invitations
   */
  static async createInvitation(data: CreateInvitationRequest): Promise<InvitationDto> {
    const response = await api.post<InvitationDto>('/invitations', data);
    return response.data;
  }

  /**
   * Get invitation by ID
   * GET /invitations/{id}
   */
  static async getInvitation(id: number): Promise<InvitationDto> {
    const response = await api.get<InvitationDto>(`/invitations/${id}`);
    return response.data;
  }

  /**
   * Delete invitation
   * DELETE /invitations/{id}
   */
  static async deleteInvitation(id: number): Promise<void> {
    await api.delete(`/invitations/${id}`);
  }

  /**
   * Accept or decline invitation
   * PATCH /invitations/{id}
   */
  static async updateInvitation(id: number, data: UpdateInvitationRequest): Promise<InvitationDto> {
    const response = await api.patch<InvitationDto>(`/invitations/${id}`, data);
    return response.data;
  }
}

// Legacy interface for backward compatibility
export interface Invitation {
  id: number;
  institutionId: number;
  institutionName: string;
  status: 'PENDING' | 'ACCEPTED' | 'DECLINED';
  createdAt: string;
}

// Legacy exports for backward compatibility
export const getUserInvitations = async (): Promise<Invitation[]> => {
  const result = await InvitationsService.getInvitations();
  // Transform to legacy format - this would need proper mapping based on actual API response
  return result.content.map(item => ({
    id: item.id,
    institutionId: item.institutionId,
    institutionName: '', // Would need to fetch institution details
    status: item.status,
    createdAt: '' // Would need to be added to API response
  }));
};

export const acceptInvitation = async (invitationId: number): Promise<void> => {
  await InvitationsService.updateInvitation(invitationId, { status: 'ACCEPTED' });
};

export const declineInvitation = async (invitationId: number): Promise<void> => {
  await InvitationsService.updateInvitation(invitationId, { status: 'DECLINED' });
};