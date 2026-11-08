import { View, Text } from "react-native";
import { colors } from "@/constants/colors";

type Props = {
  totalBalance: number;
  accountsCount: number;
};

export function ConsideredBalanceSummary({
  totalBalance,
  accountsCount,
}: Props) {
  return (
    <View
      className="rounded-2xl p-4"
      style={{ backgroundColor: colors.background }}
    >
      <Text className="text-xs font-medium text-appTextSecondary">
        Saldo total considerado
      </Text>

      <Text
        className="mt-2 text-2xl font-bold"
        style={{ color: colors.primary }}
      >
        {totalBalance.toLocaleString("pt-BR", {
          style: "currency",
          currency: "BRL",
        })}
      </Text>

      <Text className="mt-1 text-xs text-appTextSecondary">
        {accountsCount} contas consideradas
      </Text>
    </View>
  );
}