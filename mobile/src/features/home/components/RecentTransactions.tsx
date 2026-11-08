
import { colors } from "@/constants/colors";
import { cardShadow } from "@/constants/layout";
import { Feather } from "@expo/vector-icons";
import { Pressable, Text, View } from "react-native";

import type { RecentTransaction } from "@/features/home/types/dashboard.types";

type RecentTransactionsProps = {
  transactions: RecentTransaction[];
  onViewAllPress?: () => void;
  onTransactionPress?: (transaction: RecentTransaction) => void;
};

const currencyFormatter = new Intl.NumberFormat("pt-BR", {
  style: "currency",
  currency: "BRL",
});

const dateFormatter = new Intl.DateTimeFormat("pt-BR", {
  day: "2-digit",
  month: "short",
  year: "numeric",
  timeZone: "UTC",
});

function formatDate(date: string): string {
  const parsedDate = new Date(`${date}T00:00:00Z`);

  if (Number.isNaN(parsedDate.getTime())) {
    return date;
  }

  return dateFormatter.format(parsedDate);
}

export function RecentTransactions({
  transactions,
  onViewAllPress,
  onTransactionPress,
}: RecentTransactionsProps) {
  return (
    <View className="mb-8">
      <View className="mb-4 flex-row items-center justify-between px-1">
        <Text
          className="text-xl font-bold"
          style={{ color: colors.text }}
        >
          Últimas transações
        </Text>

        {onViewAllPress && (
          <Pressable
            onPress={onViewAllPress}
            hitSlop={12}
            accessibilityRole="button"
          >
            <Text
              className="text-sm font-bold"
              style={{ color: colors.primary }}
            >
              Ver todas
            </Text>
          </Pressable>
        )}
      </View>

      <View
        className="overflow-hidden rounded-[24px]"
        style={[
          { backgroundColor: colors.surface },
          cardShadow,
        ]}
      >
        {transactions.length > 0 ? (
          transactions.map((transaction, index) => {
            const isIncome = transaction.type === "INCOME";
            const isLast = index === transactions.length - 1;

            return (
              <Pressable
                key={transaction.transactionId}
                onPress={
                  onTransactionPress
                    ? () => onTransactionPress(transaction)
                    : undefined
                }
                disabled={!onTransactionPress}
                className={`flex-row items-center p-5 ${
                  !isLast ? "border-b" : ""
                }`}
                style={{ borderColor: colors.border }}
              >
                <View
                  className="mr-4 h-12 w-12 items-center justify-center rounded-2xl"
                  style={{ backgroundColor: colors.background }}
                >
                  <Feather
                    name={
                      isIncome
                        ? "arrow-down-left"
                        : "arrow-up-right"
                    }
                    size={20}
                    color={
                      isIncome
                        ? colors.success
                        : colors.danger
                    }
                  />
                </View>

                <View className="flex-1 justify-center">
                  <Text
                    className="text-base font-bold"
                    style={{ color: colors.text }}
                    numberOfLines={1}
                  >
                    {transaction.name}
                  </Text>

                  <Text
                    className="mt-1 text-xs font-medium"
                    style={{ color: colors.textSecondary }}
                    numberOfLines={1}
                  >
                    {transaction.categoryName ??
                      (isIncome ? "Receita" : "Despesa")}
                    {" • "}
                    {formatDate(transaction.transactionDate)}
                  </Text>
                </View>

                <Text
                  className="ml-2 text-base font-extrabold"
                  style={{
                    color: isIncome
                      ? colors.success
                      : colors.text,
                  }}
                >
                  {isIncome ? "+" : "-"}
                  {currencyFormatter.format(transaction.amount)}
                </Text>
              </Pressable>
            );
          })
        ) : (
          <View className="items-center px-5 py-8">
            <Feather
              name="inbox"
              size={28}
              color={colors.textSecondary}
            />

            <Text
              className="mt-3 text-sm font-semibold"
              style={{ color: colors.text }}
            >
              Nenhuma transação encontrada
            </Text>

            <Text
              className="mt-1 text-center text-xs"
              style={{ color: colors.textSecondary }}
            >
              Suas movimentações recentes aparecerão aqui.
            </Text>
          </View>
        )}
      </View>
    </View>
  );
}
