import { api } from "@/services/api";
import { CreateTransactionRequest, CreateTransactionResponse } from "../type/transaction.types";



export const transactionService = {
  async create(
    request: CreateTransactionRequest
  ): Promise<CreateTransactionResponse> {
    const { data } = await api.post<CreateTransactionResponse>(
      '/transactions',
      request
    );

    return data;
  },
};