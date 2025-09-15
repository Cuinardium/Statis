import AsyncStorage from '@react-native-async-storage/async-storage';

export interface CachedRegistrationData {
  name: string;
  birthDate: string; // ISO format
  timestamp: number;
}

const REGISTRATION_DATA_KEY = '@registration_data';
const REGISTRATION_EXPIRY = 30 * 24 * 60 * 60 * 1000; // 1 mes

export class RegistrationStorage {
  static async cacheRegistrationData(data: Omit<CachedRegistrationData, 'timestamp'>): Promise<void> {
    const cachedData: CachedRegistrationData = {
      ...data,
      timestamp: Date.now(),
    };
    try {
      await AsyncStorage.setItem(REGISTRATION_DATA_KEY, JSON.stringify(cachedData));
    } catch (error) {
      // Silent fail
    }
  }

  static async getCachedRegistrationData(): Promise<CachedRegistrationData | null> {
    try {
      const data = await AsyncStorage.getItem(REGISTRATION_DATA_KEY);
      if (!data) return null;
      const parsed: CachedRegistrationData = JSON.parse(data);
      if (Date.now() - parsed.timestamp > REGISTRATION_EXPIRY) {
        await this.clearCachedData();
        return null;
      }
      return parsed;
    } catch (error) {
      return null;
    }
  }

  static async clearCachedData(): Promise<void> {
    try {
      await AsyncStorage.removeItem(REGISTRATION_DATA_KEY);
    } catch (error) {
      // Silent fail
    }
  }
}
