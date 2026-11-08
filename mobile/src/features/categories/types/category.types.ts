export type CategoryType = 'INCOME' | 'EXPENSE';

export type CategoryStatus = 'ACTIVE' | 'INACTIVE';

export interface CategoryResponse {
  id: string;
  userId: string | null;
  parentCategoryId: string | null;
  name: string;
  type: CategoryType;
  status: CategoryStatus;
  createdAt: string;
  updatedAt: string;
}

export interface CreateCategoryRequest {
  parentCategoryId: string | null;
  name: string;
  type: CategoryType;
}