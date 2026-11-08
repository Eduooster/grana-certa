
import { View, Text, Pressable, ScrollView } from 'react-native';
import { Feather } from '@expo/vector-icons';
import { colors } from '@/constants/colors';

import type { FinancialAccount } from './types/financial-account.types';

type AccountsScreenProps = {
  accounts: FinancialAccount[];
  onBack: () => void;
  onAddAccount: () => void;
  onSelectAccount: (account: FinancialAccount) => void;
};

const formatCurrency = (value: number) =>
  new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  }).format(value);

const accountConfig = {
  BANK: {
    label: 'Conta bancária',
    icon: 'home',
  },
  WALLET: {
    label: 'Carteira',
    icon: 'dollar-sign',
  },
  CREDIT: {
    label: 'Cartão de crédito',
    icon: 'credit-card',
  },
  DEBIT: {
    label: 'Cartão de débito',
    icon: 'credit-card',
  },
} as const;

export function AccountsScreen({
  accounts,
  onBack,
  onAddAccount,
  onSelectAccount,
}: AccountsScreenProps) {
  const activeCount = accounts.filter(
    (account) => account.status === 'ACTIVE'
  ).length;

  const inactiveCount = accounts.length - activeCount;

  return (
    <View className="flex-1 bg-appBackground">
      {/* HEADER */}
      <View className="flex-row items-center px-6 pt-6 pb-5">
        <Pressable
          onPress={onBack}
          hitSlop={12}
          className="mr-4"
        >
          <Feather
            name="arrow-left"
            size={22}
            color={colors.primary}
          />
        </Pressable>

        <View>
          <Text className="text-xl font-bold text-appText">
            Minhas contas
          </Text>

          <Text className="mt-1 text-xs text-appTextSecondary">
            Gerencie suas contas financeiras
          </Text>
        </View>
      </View>

      <ScrollView
        className="flex-1"
        showsVerticalScrollIndicator={false}
        contentContainerStyle={{
          paddingHorizontal: 24,
          paddingBottom: 32,
          gap: 16,
        }}
      >
        {/* RESUMO */}
        <View
          className="rounded-[30px] p-6"
          style={{ backgroundColor: colors.cardSecondary }}
        >
          <Text className="text-sm font-medium text-white">
            Contas cadastradas
          </Text>

          <Text className="mt-2 text-[30px] font-bold text-white">
            {accounts.length}{' '}
            {accounts.length === 1 ? 'conta' : 'contas'}
          </Text>

          <View className="mt-3 flex-row items-center gap-2">
            <Text className="text-xs text-white">
              {activeCount} ativas
            </Text>

            <Text className="text-xs text-white">•</Text>

            <Text className="text-xs text-white">
              {inactiveCount} inativas
            </Text>
          </View>
        </View>

        {/* TÍTULO */}
        <View className="mt-2 flex-row items-center justify-between">
          <Text className="text-base font-semibold text-appText">
            Suas contas
          </Text>

          <View className="rounded-full bg-appBorder px-3 py-1">
            <Text className="text-xs text-appTextSecondary">
              {accounts.length} no total
            </Text>
          </View>
        </View>

        {/* LISTAGEM */}
        {accounts.length === 0 ? (
          <View className="items-center rounded-2xl border border-appBorder bg-appSurface p-8">
            <Feather
              name="credit-card"
              size={32}
              color={colors.textSecondary}
            />

            <Text className="mt-4 text-sm font-semibold text-appText">
              Nenhuma conta cadastrada
            </Text>

            <Text className="mt-2 text-center text-xs text-appTextSecondary">
              Adicione uma conta bancária, carteira ou cartão
              para começar a organizar suas finanças.
            </Text>
          </View>
        ) : (
          accounts.map((account) => {
            const config = accountConfig[account.type];
            const isActive = account.status === 'ACTIVE';

            const accountIcon: keyof typeof Feather.glyphMap =
              config.icon;

            return (
              <Pressable
                key={account.id}
                onPress={() => onSelectAccount(account)}
                className="flex-row items-center rounded-2xl border border-appBorder bg-appSurface p-4 active:opacity-70"
              >
                {/* ÍCONE */}
                <View
                  className="h-12 w-12 items-center justify-center rounded-xl"
                  style={{ backgroundColor: '#E8EFF2' }}
                >
                  <Feather
                    name={accountIcon}
                    size={21}
                    color={colors.primary}
                  />
                </View>

                {/* INFORMAÇÕES */}
                <View className="ml-3 flex-1">
                  <Text className="text-sm font-semibold text-appText">
                    {account.name}
                  </Text>

                  <Text className="mt-1 text-xs text-appTextSecondary">
                    {config.label}
                  </Text>

                  {account.type === 'CREDIT' ? (
                    account.creditLimit != null ? (
                      <Text className="mt-2 text-sm font-semibold text-appText">
                        Limite: {formatCurrency(account.creditLimit)}
                      </Text>
                    ) : (
                      <Text className="mt-2 text-xs text-appTextSecondary">
                        Limite não informado
                      </Text>
                    )
                  ) : (
                    <Text className="mt-2 text-sm font-semibold text-appText">
                      {formatCurrency(account.balance)}
                    </Text>
                  )}
                </View>

                {/* STATUS */}
                <View className="items-end gap-3">
                  <View
                    className="rounded-full px-2 py-1"
                    style={{
                      backgroundColor: isActive
                        ? '#E7F8F0'
                        : colors.background,
                    }}
                  >
                    <Text
                      className="text-[10px] font-semibold"
                      style={{
                        color: isActive
                          ? '#15803D'
                          : colors.textSecondary,
                      }}
                    >
                      {isActive ? 'Ativa' : 'Inativa'}
                    </Text>
                  </View>

                  <Feather
                    name="chevron-right"
                    size={18}
                    color={colors.textSecondary}
                  />
                </View>
              </Pressable>
            );
          })
        )}

        {/* ADICIONAR CONTA */}
        <Pressable
          onPress={onAddAccount}
          className="mt-2 flex-row items-center justify-center rounded-2xl py-4 active:opacity-80"
          style={{ backgroundColor: colors.primary }}
        >
          <Feather
            name="plus"
            size={20}
            color={colors.surface}
          />

          <Text className="ml-2 text-sm font-semibold text-white">
            Adicionar conta
          </Text>
        </Pressable>
      </ScrollView>
    </View>
  );
}
