export type RecurrenceFrequency =
  | 'DAILY'
  | 'WEEKLY'
  | 'MONTHLY'
  | 'YEARLY';

export type RecurrenceTransactionType =
  | 'INCOME'
  | 'EXPENSE';

export type RecurrenceStatus =
  | 'ACTIVE'
  | 'CANCELLED'
  | 'COMPLETED';

export interface CreateRecurrenceRequest {
  accountId: string;
  categoryId?: string | null;
  type: RecurrenceTransactionType;
  amount: number;
  startDate: string; // YYYY-MM-DD
  frequency: RecurrenceFrequency;
  interval: number;
  endDate?: string | null;
  description?: string | null;
  idempotencyKey: string;
}

export interface CreateRecurrenceResponse {
  id: string;
  userId: string;
  accountId: string;
  categoryId: string | null;
  type: 'INCOME' | 'EXPENSE';
  amount: number;
  startDate: string;
  endDate: string | null;
  frequency: RecurrenceFrequency;
  interval: number;
  description: string | null;
  status: RecurrenceStatus;
  createdAt: string;
  idempotencyKey: string;
}