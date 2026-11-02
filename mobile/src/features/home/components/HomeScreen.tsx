import { ScreenContainer } from '@/app/components/layouts/ScreenContainer';
import { homeHeaderMock, balanceMock, mockInvoices, mockCommitments, mockMonthOverview, mockCategoryGoals } from '../mock/home.mock';
import { BalanceCard } from './BalanceCard';
import { FinancialSummary } from './FinancialSummary';
import { HomeHeader } from './HomeHeader';
import { InsightCard } from './InsightCard';
import { RecentTransactions } from './RecentTransactions';
import { UpcomingTransactions } from '@/features/planning/components/UpcomingTransactions';
import { upcomingTransactions } from '@/features/planning/beforeSpend.mock';
import { UpcomingCommitments } from './UpcomingCommitments';
import { MonthOverview } from './MonthOverview';
import { View } from 'react-native';
import { HomeQuickActions } from './HomeQuickActions';

export function HomeScreen() {
  return (
    <View style={{ flex: 1, position: 'relative' }}>
      <ScreenContainer flowBackground>
        <HomeHeader data={homeHeaderMock} />
        <BalanceCard data={balanceMock} />
        <UpcomingCommitments
          invoices={mockInvoices}
          commitments={mockCommitments}
          onInvoicePress={(invoice) => {
            console.log('Abrir detalhes da fatura:', invoice.id);
          }}
        />
        <MonthOverview
          {...mockMonthOverview}
          goals={mockCategoryGoals}
          onViewAllGoalsPress={() => {}}
          onGoalPress={(goal) => {
            console.log('Abrir detalhes da meta:', goal.id);
          }}
        />
        <RecentTransactions />
        
      </ScreenContainer>
      <HomeQuickActions/>
      
    </View>
  );
}
