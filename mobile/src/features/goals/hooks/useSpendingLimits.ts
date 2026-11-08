
import { useCallback, useState } from 'react';

import { goalService } from '../services/goal.service';

import type { SpendingLimit } from '../types/spending-limit.types';
import { colors } from '@/constants/colors';
import { categoryService } from '@/features/categories/service/categoryService';


function getProgressColor(percentage: number): string {
  if (percentage >= 100) return colors.danger;
  if (percentage >= 80) return colors.warning;
  return colors.success;
}

export function useSpendingLimits() {
  const [limits, setLimits] = useState<SpendingLimit[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchLimits = useCallback(async () => {
    setLoading(true);
    setError(null);

    try {
      const [progressList, categories] = await Promise.all([
        goalService.listProgress(),
        categoryService.getAll(),
      ]);

      const categoryMap = new Map(
        categories.map((category) => [category.id, category])
      );

      const mappedLimits: SpendingLimit[] = progressList.map(
        (progress) => {
          const category = categoryMap.get(progress.categoryId);

          const percentage = Number(progress.percentageUsed);

          return {
            id: progress.goalId,
            icon: 'wallet-outline',
            title: category?.name ?? 'Categoria não encontrada',
            spent: Number(progress.spentAmount),
            limit: Number(progress.limitAmount),
            percentage,
            progressColor: getProgressColor(percentage),
          };
        }
      );

      setLimits(mappedLimits);
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Não foi possível carregar as metas.'
      );
    } finally {
      setLoading(false);
    }
  }, []);

  return {
    limits,
    loading,
    error,
    refetch: fetchLimits,
  };
}
