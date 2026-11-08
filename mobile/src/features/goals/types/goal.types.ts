export type GoalStatus = 'ACTIVE' | 'INACTIVE' | 'COMPLETED';

export interface CreateGoalRequest {
  categoryId: string;
  limitAmount: number;
  startDate: string;
  endDate: string;
}

export interface GoalResponse {
  id: string;
  categoryId: string;
  limitAmount: number;
  startDate: string;
  endDate: string;
  status: GoalStatus;
}

export interface GoalProgressResponse {
  goalId: string;
  categoryId: string;
  limitAmount: number;
  spentAmount: number;
  remainingAmount: number;
  percentageUsed: number;
}