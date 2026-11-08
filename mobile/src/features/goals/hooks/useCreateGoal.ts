import { useCallback, useState } from 'react';

import { goalService } from '../services/goal.service';

import {
  CreateGoalRequest,
  GoalResponse,
} from '../types/goal.types';

export function useCreateGoal() {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const createGoal = useCallback(
    async (
      request: CreateGoalRequest
    ): Promise<GoalResponse | null> => {
      setLoading(true);
      setError(null);

      try {
        return await goalService.create(request);
      } catch (err) {
        setError(
          err instanceof Error
            ? err.message
            : 'Erro ao criar meta.'
        );

        return null;
      } finally {
        setLoading(false);
      }
    },
    []
  );

  return {
    createGoal,
    loading,
    error,
  };
}