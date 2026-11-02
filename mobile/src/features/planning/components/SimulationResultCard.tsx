import { View, Text, Pressable } from 'react-native';
import { Feather } from '@expo/vector-icons';

import { colors } from '@/constants/colors';
import { SimulationResult } from '../beforeSpend.mock';

type SimulationResultCardProps = {
  result: SimulationResult;
  onViewDetails: () => void;
};

export function SimulationResultCard({ result, onViewDetails }: SimulationResultCardProps) {
  const getStatusConfig = () => {
    switch (result.status) {
      case 'safe':
        return {
          icon: 'check-circle' as const,
          title: 'Esse gasto cabe no orçamento',
          iconColor: colors.success,
          background: 'bg-appBackground',
        };

      case 'attention':
        return {
          icon: 'alert-circle' as const,
          title: 'Atenção ao impacto',
          iconColor: colors.warning,
          background: 'bg-appBackground',
        };

      case 'danger':
        return {
          icon: 'x-circle' as const,
          title: 'Esse gasto não é recomendado',
          iconColor: colors.danger,
          background: 'bg-appBackground',
        };
    }
  };

  const statusConfig = getStatusConfig();

  return (
    <View
      className="mb-4 overflow-hidden rounded-[22px] border border-white bg-appSurface"
      style={{
        shadowColor: colors.primary,
        shadowOffset: { width: 0, height: 7 },
        shadowOpacity: 0.06,
        shadowRadius: 16,
        elevation: 2,
      }}>
      <View className={`px-4 py-4 ${statusConfig.background}`}>
        <View className="flex-row items-center">
          <Feather
            name={statusConfig.icon as any}
            size={21}
            color={statusConfig.iconColor}
            strokeWidth={1.8}
          />

          <Text className="ml-2 flex-1 text-sm font-bold text-textPrimary">{statusConfig.title}</Text>
        </View>
      </View>

      <View className="px-4 py-4">
        <View className="flex-row">
          <View className="flex-1">
            <Text className="text-xs text-textSecondary">Disponível após o gasto</Text>

            <Text className="mt-1 text-lg font-bold text-textPrimary">{result.availableAfter}</Text>
          </View>

          <View className="w-[1px] bg-appBorder" />

          <View className="flex-1 pl-4">
            <Text className="text-xs text-textSecondary">Impacto na margem</Text>

            <Text className="mt-1 text-lg font-bold text-textPrimary">{result.marginImpact}</Text>
          </View>
        </View>

        <View className="mt-4 border-t border-appBorder pt-4">
          <View className="mb-2 flex-row items-center">
            <Feather name="zap" size={16} color={colors.primary} strokeWidth={1.8} />

            <Text className="ml-2 text-xs font-semibold text-textSecondary">Análise</Text>
          </View>

          <Text className="text-sm leading-5 text-textSecondary">{result.analysis}</Text>

          <Pressable
            onPress={onViewDetails}
            className="mt-4 flex-row items-center justify-center rounded-xl border border-appBorder py-3 active:opacity-70">
            <Text className="text-sm font-semibold text-textSecondary">Ver detalhes</Text>

            <Feather
              name="chevron-right"
              size={16}
              color={colors.textSecondary}
              style={{ marginLeft: 4 }}
              strokeWidth={1.8}
            />
          </Pressable>
        </View>
      </View>
    </View>
  );
}
