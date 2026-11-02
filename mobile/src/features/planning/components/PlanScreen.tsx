import { ScreenContainer } from '@/app/components/layouts/ScreenContainer';
import AvailableBalanceCard from './AvailableBalanceCard';
import { BeforeSpend } from './BeforeSpend';
import { Feather } from '@expo/vector-icons';
import { Text, View } from 'react-native';

import { colors } from '@/constants/colors';
import { ScreenHeader } from '@/app/components/ScreenHeader';
export function PlanScreen() {
  return (
    <ScreenContainer flowBackground>
      <ScreenHeader title='Planejamento' />
      <View className="mb-2 flex-row items-center justify-between">
        <View className="flex-1 pr-3">
          
          <Text className="mt-1 text-[26px] font-bold leading-8 tracking-tight text-textPrimary">
            Seu dinheiro, com direção
          </Text>
          <Text className="mt-1 text-sm leading-5 text-textSecondary">
            Organize os próximos passos com clareza.
          </Text>
        </View>
        
      </View>
      <AvailableBalanceCard />
      <BeforeSpend />
    </ScreenContainer>
  );
}
