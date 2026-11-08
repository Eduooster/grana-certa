
import { useCallback, useState } from 'react';



import type {
  CategoryResponse,
  CreateCategoryRequest,
} from '../types/category.types';
import { categoryService } from '../service/categoryService';

export function useCreateCategory() {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const createCategory = useCallback(
    async (
      request: CreateCategoryRequest
    ): Promise<CategoryResponse | null> => {
      setLoading(true);
      setError(null);

      try {
        return await categoryService.create(request);
      } catch (err) {
        setError(
          err instanceof Error
            ? err.message
            : 'Não foi possível criar a categoria.'
        );

        return null;
      } finally {
        setLoading(false);
      }
    },
    []
  );

  return {
    createCategory,
    loading,
    error,
  };
}
