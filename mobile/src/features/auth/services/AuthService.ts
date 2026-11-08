import { publicApi } from "@/services/api";
import { LoginRequest, AuthenticationResponse } from "../types/auth.types";

export class AuthService {
  static async login(
    request: LoginRequest
  ): Promise<AuthenticationResponse> {
    const { data } =
      await publicApi.post<AuthenticationResponse>(
        '/auth/login',
        request
      );

    return data;
  }
}
