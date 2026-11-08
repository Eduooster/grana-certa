
export type DashboardTransactionType = "INCOME" | "EXPENSE";

export type CommitmentType = "INVOICE" | "RECURRENCE";

export interface FinancialSummary {
  totalBalance: number;
  committedBalance: number;
  estimatedAvailableBalance: number;
  consideredAccountsCount: number;
}

export interface UpcomingCommitment {
  referenceId: string | null;
  type: CommitmentType;
  name: string;
  amount: number;
  dueDate: string;
  categoryName: string | null;
}

export interface MonthlyOverview {
  referenceMonth: string; // YYYY-MM
  totalIncome: number;
  totalExpense: number;
  monthlyResult: number;
}

export interface HighlightedGoal {
  goalId: string;
  goalName: string;
  categoryName: string;
  targetAmount: number;
  currentAmount: number;
  consumedPercentage: number;
}

export interface RecentTransaction {
  transactionId: string;
  name: string;
  type: DashboardTransactionType;
  amount: number;
  transactionDate: string; // YYYY-MM-DD
  categoryName: string | null;
}

export interface DashboardResponse {
  financialSummary: FinancialSummary;
  upcomingCommitments: UpcomingCommitment[];
  monthlyOverview: MonthlyOverview;
  highlightedGoals: HighlightedGoal[];
  recentTransactions: RecentTransaction[];
}
