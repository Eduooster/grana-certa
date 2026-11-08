import { useCallback, useEffect, useState } from 'react';
import { categoryService } from '../service/categoryService';
import { CategoryResponse } from '../types/category.types';
import { useFocusEffect } from 'expo-router';



export function useCategories() {
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchCategories = useCallback(async () => {
    setLoading(true);
    setError(null);

    try {
      const response = await categoryService.getAll();
      setCategories(response);
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Erro ao carregar categorias.'
      );
    } finally {
      setLoading(false);
    }
  }, []);

  
  useFocusEffect(
    useCallback(() => {
      void fetchCategories();
    }, [fetchCategories])
  );

  return {
    categories,
    loading,
    error,
    refetch: fetchCategories,
  };
}