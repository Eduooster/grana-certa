
import { useCallback, useState } from 'react';
import { useFocusEffect } from 'expo-router';

import type {
  DashboardResponse,
} from '../types/dashboard.types';
import { dashboardService } from '../services/dashboard.service';

export function useDashboard() {
  const [dashboard, setDashboard] =
    useState<DashboardResponse | null>(null);

  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useFocusEffect(
    useCallback(() => {
      let active = true;

      async function loadDashboard() {
        try {
          setIsLoading(true);
          setError(null);

          const data = await dashboardService.getDashboard();

          if (active) {
            setDashboard(data);
          }
        } catch (err) {
          console.error('[Dashboard] Erro ao carregar:', err);

          if (active) {
            setError('Não foi possível carregar o dashboard.');
          }
        } finally {
          if (active) {
            setIsLoading(false);
          }
        }
      }

      loadDashboard();

      return () => {
        active = false;
      };
    }, [])
  );

  return {
    dashboard,
    isLoading,
    error,
  };
}
