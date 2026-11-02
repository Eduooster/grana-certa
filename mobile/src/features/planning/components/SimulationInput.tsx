import { View, Text, TextInput, Pressable } from 'react-native';
import { Feather } from '@expo/vector-icons';

import { colors } from '@/constants/colors';




type SimulationInputProps = {
  amount: string;
  onChangeAmount: (amount: string) => void;
  onSimulate: () => void;
};

const QUICK_AMOUNTS = [200, 500, 1000];

export function SimulationInput({
  amount,
  onChangeAmount,
  onSimulate,
}: SimulationInputProps) {
  const formatAmount = (value: number) =>
    value.toLocaleString("pt-BR");

  const handleQuickAmount = (value: number) => {
    onChangeAmount(formatAmount(value));
  };

  return (
    <View className="mb-5">
      {/* Campo de valor */}
      <View
        className="flex-row items-center rounded-[20px] border border-appBorder bg-appSurface px-4"
        style={{
          shadowColor: colors.primary,
          shadowOffset: { width: 0, height: 5 },
          shadowOpacity: 0.055,
          shadowRadius: 13,
          elevation: 2,
        }}
      >
        <Text className="mr-2 text-base font-semibold text-appPrimary">
          R$
        </Text>

        <TextInput
          value={amount}
          onChangeText={onChangeAmount}
          placeholder="0,00"
          placeholderTextColor={colors.textSecondary}
          keyboardType="decimal-pad"
          className="h-14 flex-1 text-lg font-semibold tracking-tight text-textPrimary"
        />

        <Pressable
          onPress={onSimulate}
          disabled={!amount.trim()}
          accessibilityRole="button"
          accessibilityLabel="Analisar compra"
          className="h-10 w-10 items-center justify-center rounded-xl bg-appPrimary active:opacity-80 disabled:opacity-40"
        >
          <Feather
            name="arrow-up-right"
            size={19}
            color="white"
          />
        </Pressable>
      </View>

      {/* Valores rápidos */}
      <View className="mt-4">
        <Text className="mb-3 text-xs font-medium text-textSecondary">
          Ou escolha um valor
        </Text>

        <View className="flex-row gap-3">
          {QUICK_AMOUNTS.map((value) => {
            const selected = amount === formatAmount(value);

            return (
              <Pressable
                key={value}
                onPress={() => handleQuickAmount(value)}
                accessibilityRole="button"
                accessibilityState={{ selected }}
                className={`flex-1 items-center justify-center rounded-xl border px-2 py-3 ${
                  selected
                    ? "border-appPrimary bg-appBackground"
                    : "border-appBorder bg-appSurface"
                }`}
              >
                <Text
                  className={`text-sm font-semibold ${
                    selected
                      ? "text-appPrimary"
                      : "text-textPrimary"
                  }`}
                >
                  R$ {formatAmount(value)}
                </Text>
              </Pressable>
            );
          })}
        </View>
      </View>
    </View>
  );
}
