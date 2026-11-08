import {
  Modal,
  View,
  Text,
  Pressable,
  ScrollView,
} from "react-native";
import { Feather } from "@expo/vector-icons";
import { colors } from "@/constants/colors";

import {
  ConsideredAccount,
  ConsideredAccountItem,
} from "./ConsideredAccountItem";

import { ConsideredBalanceSummary } from "./ConsideredBalanceSummary";

type Props = {
  visible: boolean;
  onClose: () => void;
  onManageAccounts: () => void;
  accounts: ConsideredAccount[];
  totalBalance: number;
};

export function ConsideredAccountsSheet({
  visible,
  onClose,
  onManageAccounts,
  accounts,
  totalBalance,
}: Props) {
  return (
    <Modal
      visible={visible}
      transparent
      animationType="slide"
      onRequestClose={onClose}
    >
      <View className="flex-1 justify-end bg-black/40">
        <Pressable
          className="flex-1"
          onPress={onClose}
        />

        <View className="max-h-[85%] rounded-t-[28px] bg-appSurface px-6 pt-3 pb-8">

          {/* INDICADOR */}
          <View className="mb-5 items-center">
            <View className="h-1 w-10 rounded-full bg-appBorder" />
          </View>

          {/* HEADER */}
          <View className="mb-5 flex-row items-center justify-between">
            <View>
              <Text className="text-lg font-bold text-appText">
                Contas consideradas
              </Text>

              <Text className="mt-1 text-xs text-appTextSecondary">
                Composição do seu saldo atual
              </Text>
            </View>

            <Pressable onPress={onClose} hitSlop={12}>
              <Feather
                name="x"
                size={22}
                color={colors.textSecondary}
              />
            </Pressable>
          </View>

          {/* RESUMO */}
          <ConsideredBalanceSummary
            totalBalance={totalBalance}
            accountsCount={accounts.length}
          />

          {/* LISTAGEM */}
          <Text className="mt-6 mb-2 text-sm font-semibold text-appText">
            Contas incluídas
          </Text>

          <ScrollView
            showsVerticalScrollIndicator={false}
            style={{ flexGrow: 0 }}
          >
            {accounts.map((account) => (
              <ConsideredAccountItem
                key={account.id}
                account={account}
              />
            ))}
          </ScrollView>

          <Pressable
  onPress={onManageAccounts}
  
  className="mt-6 flex-row items-center justify-center rounded-2xl py-4"
  style={{ backgroundColor: colors.primary }}
>
  <Text className="mr-2 text-sm font-semibold text-white">
    Gerenciar contas
  </Text>

  <Feather
    name="arrow-up-right"
    size={17}
    color={colors.surface}
  />
</Pressable>
        </View>
      </View>
    </Modal>
  );
}
