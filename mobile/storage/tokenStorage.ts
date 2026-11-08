import { AuthSession } from '@/features/auth/types/auth.types';
import * as SecureStore from 'expo-secure-store';
import { Platform } from 'react-native';

const SESSION_KEY = 'grana_certa_session';

export const tokenStorage = {
  async save(session: AuthSession): Promise<void> {
    if (Platform.OS === 'web') {
      window.localStorage.setItem(SESSION_KEY, JSON.stringify(session));
      return;
    }

    await SecureStore.setItemAsync(
      SESSION_KEY,
      JSON.stringify(session)
    );
  },

  async get(): Promise<AuthSession | null> {
    const stored = Platform.OS === 'web'
      ? (typeof window === 'undefined' ? null : window.localStorage.getItem(SESSION_KEY))
      : await SecureStore.getItemAsync(SESSION_KEY);

    if (!stored) {
      return null;
    }

    try {
      const session: unknown = JSON.parse(stored);

      if (
        typeof session !== 'object' ||
        session === null ||
        !('accessToken' in session) ||
        !('expiresAt' in session) ||
        typeof session.accessToken !== 'string' ||
        typeof session.expiresAt !== 'string'
      ) {
        await this.clear();
        return null;
      }

      return {
        accessToken: session.accessToken,
        expiresAt: session.expiresAt,
      };
    } catch {
      await this.clear();
      return null;
    }
  },

  async clear(): Promise<void> {
    if (Platform.OS === 'web') {
      if (typeof window !== 'undefined') {
        window.localStorage.removeItem(SESSION_KEY);
      }
      return;
    }

    await SecureStore.deleteItemAsync(SESSION_KEY);
  },

  isExpired(session: AuthSession): boolean {
    const expiration = Date.parse(session.expiresAt);

    return (
      !Number.isFinite(expiration) ||
      expiration <= Date.now()
    );
  },
};
