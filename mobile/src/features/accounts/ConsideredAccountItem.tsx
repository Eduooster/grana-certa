import { View, Text } from "react-native";
import { Feather } from "@expo/vector-icons";
import { colors } from "@/constants/colors";

export type ConsideredAccount = {
  id: string;
  name: string;
  type: "BANK" | "WALLET";
  balance: number;
};

type Props = {
  account: ConsideredAccount;
};

export function ConsideredAccountItem({ account }: Props) {
  return (
    <View className="flex-row items-center py-3">
      <View className="h-11 w-11 items-center justify-center rounded-xl bg-appBackground">
        <Feather
          name={account.type === "BANK" ? "credit-card" : "dollar-sign"}
          size={20}
          color={colors.primary}
        />
      </View>

      <View className="ml-3 flex-1">
        <Text className="text-sm font-semibold text-appText">
          {account.name}
        </Text>

        <Text className="mt-1 text-xs text-appTextSecondary">
          {account.type === "BANK" ? "Conta bancária" : "Carteira"}
        </Text>
      </View>

      <Text className="text-sm font-semibold text-appText">
        {account.balance.toLocaleString("pt-BR", {
          style: "currency",
          currency: "BRL",
        })}
      </Text>
    </View>
  );
}