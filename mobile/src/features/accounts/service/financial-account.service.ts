import { api } from "@/services/api";

import {
  CreateFinancialAccountRequest,
  CreateFinancialAccountResponse,
  FinancialAccount,
  ListFinancialAccountsResponse,
} from "../types/financial-account.types";

export const financialAccountService = {
  async create(
    request: CreateFinancialAccountRequest
  ): Promise<CreateFinancialAccountResponse> {
    const { data } = await api.post<CreateFinancialAccountResponse>(
      '/accounts',
      request
    );

    return data;
  },
};




export const accountService = {
  async getAll(): Promise<FinancialAccount[]> {
    const { data } =
      await api.get<ListFinancialAccountsResponse>('/accounts');

    return data.accounts;
  },
};