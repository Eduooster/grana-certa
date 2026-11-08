import { Text, Pressable } from 'react-native';
import { Ionicons } from '@expo/vector-icons';

import { colors } from '@/constants/colors';
import { ScreenContainer } from '@/components/layouts/ScreenContainer';
import { ScreenHeader } from '@/components/ScreenHeader';

import { SavingGoalCard } from './SavingGoalCard';
import { SpendingLimitsCard } from './SpendingLimitsCard';
import { router } from 'expo-router';
import { CreateGoalScreen } from './CreateGoalScreen';

export function GoalsScreen() {
  return (
    <ScreenContainer>
      <ScreenHeader title="Metas" />

      

      <SavingGoalCard currentAmount={650} targetAmount={1000} percentage={65} />

      <Pressable
  onPress={() => router.push('/goals/create')}
  className="flex-row items-center justify-center rounded-2xl px-5 py-4"
  style={{ backgroundColor: colors.primary }}
>
  <Ionicons
    name="add-circle-outline"
    size={21}
    color="#FFFFFF"
  />

  <Text className="ml-2 text-sm font-semibold text-white">
    Criar nova meta
  </Text>
</Pressable>
      

      <SpendingLimitsCard />

     
    </ScreenContainer>
  );
}
