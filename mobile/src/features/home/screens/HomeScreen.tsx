import { ScreenContainer } from '@/components/layouts/ScreenContainer';

import { BalanceCard } from '../components/BalanceCard';
import { FinancialSummary } from '../components/FinancialSummary';
import { HomeHeader } from '../components/HomeHeader';
import { InsightCard } from '../components/InsightCard';
import { RecentTransactions } from '../components/RecentTransactions';
import { UpcomingTransactions } from '@/features/planning/components/UpcomingTransactions';
import { upcomingTransactions } from '@/features/planning/beforeSpend.mock';

import { MonthOverview } from '../components/MonthOverview';
import type { UpcomingCommitment } from "@/features/home/types/dashboard.types";
import { View } from 'react-native';
import { HomeQuickActions } from '../components/HomeQuickActions';
import { useDashboard } from '../hooks/useDashboard';
import { accountService } from '@/features/accounts/service/financial-account.service';
import { FinancialAccount } from '@/features/accounts/types/financial-account.types';
import { router, useFocusEffect } from 'expo-router';
import { useState, useCallback } from 'react';
import { UpcomingCommitments } from '../components/UpcomingCommitments';

export function HomeScreen() {
   const { dashboard, isLoading, error } = useDashboard();
   

const [accounts, setAccounts] = useState<FinancialAccount[]>([]);

useFocusEffect(
  useCallback(() => {
    let active = true;

    async function loadAccounts() {
      try {
        const data = await accountService.getAll();

        if (active) {
          setAccounts(data);
        }
      } catch (error) {
        console.error('[Home] Erro ao carregar contas:', error);
      }
    }

    loadAccounts();

    return () => {
      active = false;
    };
  }, [])
);
  return (
    <View style={{ flex: 1, position: 'relative' }}>
      <ScreenContainer flowBackground>
        <HomeHeader userName="Eduardo" />
        {dashboard && (
          <BalanceCard
            data={dashboard.financialSummary}
            accounts={accounts}
          />
        )}
        {dashboard && (
          <UpcomingCommitments
        commitments={dashboard.upcomingCommitments}
      />
  )}
          {dashboard && (

  <MonthOverview
    data={dashboard.monthlyOverview}
    goals={dashboard.highlightedGoals}
    onViewAllGoalsPress={() => router.push("/(tabs)/goals")}
    onGoalPress={(goal) => {
      console.log("Abrir detalhes da meta:", goal.goalId);
    }}
  />
)}
            {dashboard && (
      <RecentTransactions
        transactions={dashboard.recentTransactions}
      />
    )}
        
      </ScreenContainer>
      <HomeQuickActions/>
      
    </View>
  );
}
