import api from '@/lib/axios';
import {
  InstitutionMemberDto,
  UpdateInstitutionMemberRequest,
  Slice,
  PaginationParams
} from './types';

/**
 * Institution Members API service
 */
export class InstitutionMembersService {
  /**
   * Get institution member
   * GET /institutions/{institutionId}/members/{userId}
   */
  static async getMember(institutionId: number, userId: number): Promise<InstitutionMemberDto> {
    const response = await api.get<InstitutionMemberDto>(
      `/institutions/${institutionId}/members/${userId}`
    );
    return response.data;
  }

  /**
   * Delete institution member
   * DELETE /institutions/{institutionId}/members/{userId}
   */
  static async deleteMember(institutionId: number, userId: number): Promise<void> {
    await api.delete(`/institutions/${institutionId}/members/${userId}`);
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
    const response = await api.patch<InstitutionMemberDto>(
      `/institutions/${institutionId}/members/${userId}`,
      data
    );
    return response.data;
  }

  /**
   * Get institution members
   * GET /institutions/{institutionId}/members
   */
  static async getMembers(
    institutionId: number,
    params?: PaginationParams
  ): Promise<Slice<InstitutionMemberDto>> {
    const response = await api.get<Slice<InstitutionMemberDto>>(
      `/institutions/${institutionId}/members`,
      { params }
    );
    return response.data;
  }
}