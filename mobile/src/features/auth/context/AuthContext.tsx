import { subscribeUnauthorized } from "@/services/auth-events";
import { createContext, useState, useCallback, useEffect } from "react";
import { AppState } from "react-native";
import { tokenStorage } from "storage/tokenStorage";
import { AuthService } from "../services/AuthService";
import { AuthContextData, AuthSession, LoginRequest } from "../types/auth.types";

export const AuthContext =
  createContext<AuthContextData | null>(null);

interface AuthProviderProps {
  children: React.ReactNode;
}

export function AuthProvider({
  children,
}: AuthProviderProps) {
  const [session, setSession] =
    useState<AuthSession | null>(null);

  const [isLoading, setIsLoading] = useState(true);

  const logout = useCallback(async () => {
    await tokenStorage.clear();
    setSession(null);
  }, []);

  const restoreSession = useCallback(async () => {
    try {
      const storedSession = await tokenStorage.get();

      if (
        !storedSession ||
        tokenStorage.isExpired(storedSession)
      ) {
        if (storedSession) {
          await tokenStorage.clear();
        }

        setSession(null);
        return;
      }

      setSession(storedSession);
    } catch {
      setSession(null);
    } finally {
      setIsLoading(false);
    }
  }, []);

  const login = useCallback(
    async (request: LoginRequest) => {
      const response = await AuthService.login(request);
          console.log('[AUTH] Resposta recebida:', {
      hasToken: Boolean(response.accessToken),
      expiresAt: response.expiresAt,
    });

      const newSession: AuthSession = {
        accessToken: response.accessToken,
        expiresAt: response.expiresAt,
      };
         console.log(
      '[AUTH] Token expirado?',
      tokenStorage.isExpired(newSession)
    );

      if (
        !newSession.accessToken ||
        tokenStorage.isExpired(newSession)
      ) {
        throw new Error(
          'O servidor retornou uma sessão inválida.'
        );
      }

      await tokenStorage.save(newSession);

      setSession(newSession);
    },
    []
  );

  useEffect(() => {
    void restoreSession();
  }, [restoreSession]);

  useEffect(() => {
    return subscribeUnauthorized(() => {
      void logout();
    });
  }, [logout]);

  useEffect(() => {
    const subscription = AppState.addEventListener(
      'change',
      (nextState) => {
        if (nextState === 'active') {
          void restoreSession();
        }
      }
    );

    return () => subscription.remove();
  }, [restoreSession]);

  const isAuthenticated =
    session !== null &&
    !tokenStorage.isExpired(session);

  const value: AuthContextData = {
    session,
    isAuthenticated,
    isLoading,
    login,
    logout,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}
