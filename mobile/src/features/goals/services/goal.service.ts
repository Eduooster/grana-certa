

import { api } from '@/services/api';
import {
  CreateGoalRequest,
  GoalResponse,
  GoalProgressResponse,
} from '../types/goal.types';

export const goalService = {
  async create(request: CreateGoalRequest): Promise<GoalResponse> {
    const response = await api.post<GoalResponse>(
      '/goals',
      request
    );

    return response.data;
  },

  async list(): Promise<GoalResponse[]> {
    const response = await api.get<GoalResponse[]>(
      '/goals'
    );

    return response.data;
  },

  async listProgress(): Promise<GoalProgressResponse[]> {
    const response = await api.get<GoalProgressResponse[]>(
      '/goals/progress'
    );

    return response.data;
  },
};

