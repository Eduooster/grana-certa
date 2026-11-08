
export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthenticationResponse {
  accessToken: string;
  expiresAt: string;
}

export interface AuthSession {
  accessToken: string;
  expiresAt: string;
}

export interface AuthContextData {
  session: AuthSession | null;
  isAuthenticated: boolean;
  isLoading: boolean;

  login: (request: LoginRequest) => Promise<void>;
  logout: () => Promise<void>;
}
