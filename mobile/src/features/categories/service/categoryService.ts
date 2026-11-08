import { api } from '@/services/api';
import { CategoryResponse, CreateCategoryRequest } from '../types/category.types';




export const categoryService = {
  async getAll(): Promise<CategoryResponse[]> {
    const { data } = await api.get<CategoryResponse[]>('/categories');

    return data;
  },
  async create(
    request: CreateCategoryRequest
  ): Promise<CategoryResponse> {
    const response = await api.post<CategoryResponse>(
      '/categories',
      request
    );

    return response.data;
  }
};