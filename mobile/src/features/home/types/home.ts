
export type HomeHeaderType = {
  userName: string;
  lastSyncAt: string;
  isSynced: boolean;
};

export type FinancialInsight = {
  title: string;
  description: string;
  type: "positive" | "warning" | "info";
};

export type {
  DashboardTransactionType,
  CommitmentType,
  FinancialSummary,
  UpcomingCommitment,
  MonthlyOverview,
  HighlightedGoal,
  RecentTransaction,
  DashboardResponse,
} from "./dashboard.types";
