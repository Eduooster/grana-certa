

import { api } from '@/services/api';
import {
  CreateRecurrenceRequest,
  CreateRecurrenceResponse,
} from '../types/recurrence.types';

export const recurrenceService = {
  async create(
    data: CreateRecurrenceRequest
  ): Promise<CreateRecurrenceResponse> {
    const response = await api.post<CreateRecurrenceResponse>(
      '/recurrences',
      data
    );

    return response.data;
  },
};