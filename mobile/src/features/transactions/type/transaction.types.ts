export type TransactionType = "INCOME" | "EXPENSE";

export type RecurrenceFrequency =
  | "DAILY"
  | "WEEKLY"
  | "MONTHLY"
  | "YEARLY";

export interface CreateTransactionRecurrence {
  frequency: RecurrenceFrequency;
  intervalValue: number;
  startDate: string;
  endDate?: string | null;
}

export interface CreateTransactionRequest {
  accountId: string;
  categoryId: string;
  type: TransactionType;
  amount: number;
  transactionDate: string;
  description: string;
  recurrence?: CreateTransactionRecurrence | null;
  idempotencyKey: string;
}

export type TransactionSource =
  | "MANUAL"
  | "OPEN_FINANCE"
  | "RECURRENCE";

export interface CreateTransactionResponse {
  id: string;
  accountId: string;
  categoryId: string;
  type: TransactionType;
  amount: number;
  transactionDate: string;
  description: string;
  source: TransactionSource;
  createdAt: string;
}