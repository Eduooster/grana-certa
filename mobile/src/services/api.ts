import axios from "axios";
import { tokenStorage } from "storage/tokenStorage";
import { notifyUnauthorized } from "./auth-events";




const BASE_URL =
  `${process.env.EXPO_PUBLIC_API_URL}/api/v1`;

export const publicApi = axios.create({
  baseURL: BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const api = axios.create({
  baseURL: BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use(async (config) => {
  const session = await tokenStorage.get();

  if (!session) {
    return config;
  }

  if (tokenStorage.isExpired(session)) {
    notifyUnauthorized();
    throw new Error('Sessão expirada');
  }

  config.headers.set(
    'Authorization',
    `Bearer ${session.accessToken}`
  );

  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      notifyUnauthorized();
    }

    return Promise.reject(error);
  }
);
