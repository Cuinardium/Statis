import api from '@/lib/axios';
import { logger } from '@/utils/logger';
import {
  EventDto,
  CreateEventRequest,
  UpdateEventRequest,
  Slice,
  PaginationParams
} from './types';
import { fetchAllPages } from '@/lib/pagination';

/**
 * Events API service
 */
export class EventsService {
  /**
   * Create a new event for a match
   * POST /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/events
   */
  static async createEvent(
    institutionId: number,
    teamId: number,
    matchId: number,
    data: CreateEventRequest
  ): Promise<EventDto> {
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/events`;
    logger.debug(`API Call: POST ${url}`, data);
    try {
      const response = await api.post<EventDto>(url, data);
      logger.debug(`API Call successful: POST ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: POST ${url}`, error);
      throw error;
    }
  }

  /**
   * Get all events for a match
   * GET /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/events
   */
  static async getMatchEvents(
    institutionId: number,
    teamId: number,
    matchId: number,
    params?: PaginationParams
  ): Promise<EventDto[]> {
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/events`;
    logger.debug(`API Call: GET ${url}`, params ? { params } : '');

    return fetchAllPages(
      async (pageParams) => {
        try {
          const response = await api.get<Slice<EventDto>>(url, {
            params: pageParams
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
   * Get event by ID
   * GET /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/events/{eventId}
   */
  static async getEvent(
    institutionId: number,
    teamId: number,
    matchId: number,
    eventId: number
  ): Promise<EventDto> {
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/events/${eventId}`;
    logger.debug(`API Call: GET ${url}`);
    try {
      const response = await api.get<EventDto>(url);
      logger.debug(`API Call successful: GET ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: GET ${url}`, error);
      throw error;
    }
  }

  /**
   * Update event by ID
   * PUT /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/events/{eventId}
   */
  static async updateEvent(
    institutionId: number,
    teamId: number,
    matchId: number,
    eventId: number,
    data: UpdateEventRequest
  ): Promise<EventDto> {
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/events/${eventId}`;
    logger.debug(`API Call: PUT ${url}`, data);
    try {
      const response = await api.put<EventDto>(url, data);
      logger.debug(`API Call successful: PUT ${url}`);
      return response.data;
    } catch (error) {
      logger.error(`API Call failed: PUT ${url}`, error);
      throw error;
    }
  }

  /**
   * Delete event by ID
   * DELETE /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/events/{eventId}
   */
  static async deleteEvent(
    institutionId: number,
    teamId: number,
    matchId: number,
    eventId: number
  ): Promise<void> {
    const url = `/institutions/${institutionId}/teams/${teamId}/matches/${matchId}/events/${eventId}`;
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

