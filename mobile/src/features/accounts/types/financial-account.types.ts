export type FinancialAccountType =
  | 'WALLET'
  | 'BANK'
  | 'CREDIT'
  | 'DEBIT';

export type FinancialAccountStatus =
  | "ACTIVE"
  | "INACTIVE";

export interface CreateFinancialAccountRequest {
  name: string;
  type: FinancialAccountType;
  balance: number;
  closingDay?: number | null;
  dueDay?: number | null;
  creditLimit?: number | null;
}
export interface CreateFinancialAccountResponse {
  id: string;
  userId: string;
  name: string;
  type: FinancialAccountType;
  active: FinancialAccountStatus;
  createdAt: string;
}


export interface FinancialAccount {
  id: string;
  name: string;
  type: FinancialAccountType;
  status: FinancialAccountStatus;
  balance: number;
  creditLimit?: number | null;
  availableCreditLimit?: number | null;
}
export interface ListFinancialAccountsResponse {
  accounts: FinancialAccount[];
}