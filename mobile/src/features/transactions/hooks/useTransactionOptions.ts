
import { accountService } from '@/features/accounts/service/financial-account.service';
import { FinancialAccount } from '@/features/accounts/types/financial-account.types';

import { categoryService } from '@/features/categories/service/categoryService';
import { CategoryResponse } from '@/features/categories/types/category.types';
import { useEffect, useState } from 'react';





export function useTransactionOptions() {
  const [accounts, setAccounts] = useState<FinancialAccount[]>([]);
  const [categories, setCategories] = useState<CategoryResponse[]>([]);

  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    async function loadOptions() {
      try {
        setIsLoading(true);
        setError(null);

        const [accountsData, categoriesData] = await Promise.all([
          accountService.getAll(),
          categoryService.getAll(),
        ]);

        if (!active) return;

        setAccounts(
          accountsData.filter(
            account => account.status === 'ACTIVE'
          )
        );

        setCategories(
          categoriesData.filter(
            category => category.status === 'ACTIVE'
          )
        );

      } catch (error) {
        if (active) {
          console.error('[TransactionOptions] Erro:', error);

          setError('Não foi possível carregar contas e categorias.');
        }
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    }

    loadOptions();

    return () => {
      active = false;
    };
  }, []);

  return {
    accounts,
    categories,
    isLoading,
    error,
  };
}