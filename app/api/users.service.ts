import api from '@/lib/axios';
import { logger } from '@/utils/logger';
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
    const url = '/users';
    logger.debug(`API Call: POST ${url}`);
    try {
      const response = await api.post<UserDto>(url, data);
      logger.debug(`API Call successful: POST ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: POST ${url}`, error);
      throw error;
    }
  }

  /**
   * Get current user
   * GET /users/me
   */
  static async getCurrentUser(): Promise<UserDto> {
    const url = '/users/me';
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<UserDto>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  /**
   * Get user by ID
   * GET /users/{id}
   */
  static async getUser(id: number): Promise<UserDto> {
    const url = `/users/${id}`;
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<UserDto>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }
}

// Legacy exports for backward compatibility
export const registerUser = UsersService.createUser;
export const getSelf = UsersService.getCurrentUser;
export const getUser = UsersService.getUser;