import { UsersService } from '@/api/users.service';
import { RegistrationStorage } from '@/utils/registrationStorage';

export class UserRecoveryService {
  /**
   * Attempts to recover user creation if /users/me returns 404
   * but user is authenticated in Firebase
   */
  static async attemptUserRecovery(): Promise<boolean> {
    const cachedData = await RegistrationStorage.getCachedRegistrationData();
    if (!cachedData) return false;
    try {
      await UsersService.createUser({
        name: cachedData.name,
        birthDate: cachedData.birthDate,
      });
      await RegistrationStorage.clearCachedData();
      return true;
    } catch {
      return false;
    }
  }

  /**
   * Checks if user recovery should be attempted
   * Call this when /users/me returns 404 but user is authenticated
   */
  static async shouldAttemptRecovery(): Promise<boolean> {
    const cachedData = await RegistrationStorage.getCachedRegistrationData();
    return cachedData !== null;
  }
}
