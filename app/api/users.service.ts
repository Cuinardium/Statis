import api from '@/lib/axios';
import { UserDto, CreateUserRequest } from './types';

/**
 * Users API service
 */
export class UsersService {
  /**
   * Create a new user
   * POST /users
   */
  static async createUser(data: CreateUserRequest): Promise<UserDto> {
    const response = await api.post<UserDto>('/users', data);
    return response.data;
  }

  /**
   * Get current user
   * GET /users/me
   */
  static async getCurrentUser(): Promise<UserDto> {
    const response = await api.get<UserDto>('/users/me');
    return response.data;
  }

  /**
   * Get user by ID
   * GET /users/{id}
   */
  static async getUser(id: number): Promise<UserDto> {
    const response = await api.get<UserDto>(`/users/${id}`);
    return response.data;
  }
}

// Legacy exports for backward compatibility
export const registerUser = UsersService.createUser;
export const getSelf = UsersService.getCurrentUser;
export const getUser = UsersService.getUser;