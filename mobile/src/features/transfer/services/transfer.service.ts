import { api } from '@/services/api';
import {
  CreateTransferRequest,
  CreateTransferResponse,
} from '../types/transfer.types';



export const transferService = {
  async create(
    request: CreateTransferRequest
  ): Promise<CreateTransferResponse> {
    const response = await api.post<CreateTransferResponse>(
      '/transfers',
      request
    );

    return response.data;
  },
};