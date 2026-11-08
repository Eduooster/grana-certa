import { router } from 'expo-router';
import {
  ActivityIndicator,
  View,
  Text,
} from 'react-native';

import { CreateGoalScreen } from '@/features/goals/components/CreateGoalScreen';
import { useCategories } from '@/features/categories/hooks/useCategories';



export default function CreateGoalPage() {
  const {
    categories,
    loading,
    error,
    refetch,
  } = useCategories();

  const expenseCategories = categories.filter(
    (category) =>
      category.type === 'EXPENSE' &&
      category.status === 'ACTIVE'
  );

  if (loading) {
    return (
      <View className="flex-1 items-center justify-center bg-appBackground">
        <ActivityIndicator
          size="large"
          color="#1E3A47"
        />
      </View>
    );
  }

  if (error) {
    return (
      <View className="flex-1 items-center justify-center px-6 bg-appBackground">
        <Text className="mb-4 text-center text-appText">
          {error}
        </Text>

        <Text
          className="font-semibold text-appPrimary"
          onPress={() => void refetch()}
        >
          Tentar novamente
        </Text>
      </View>
    );
  }

  return (
    <CreateGoalScreen
      categories={expenseCategories}
      onBack={() => router.replace("/(tabs)/goals")}
    />
  );
}