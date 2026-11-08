
import { Text, View, Pressable } from "react-native";
import Feather from "@expo/vector-icons/Feather";

import { colors } from "@/constants/colors";

import type {
  MonthlyOverview,
  HighlightedGoal,
} from "@/features/home/types/dashboard.types";

type MonthOverviewProps = {
  data: MonthlyOverview;
  goals: HighlightedGoal[];
  onGoalPress?: (goal: HighlightedGoal) => void;
  onViewAllGoalsPress?: () => void;
};

const currencyFormatter = new Intl.NumberFormat("pt-BR", {
  style: "currency",
  currency: "BRL",
});

function formatCurrency(value: number) {
  return currencyFormatter.format(value);
}

function formatReferenceMonth(referenceMonth: string): string {
  const [year, month] = referenceMonth.split("-").map(Number);

  if (
    !Number.isInteger(year) ||
    !Number.isInteger(month) ||
    month < 1 ||
    month > 12
  ) {
    return referenceMonth;
  }

  return new Intl.DateTimeFormat("pt-BR", {
    month: "long",
    year: "numeric",
    timeZone: "UTC",
  }).format(new Date(Date.UTC(year, month - 1, 1)));
}

function getProgressColor(percentage: number) {
  if (percentage >= 100) return colors.danger;
  if (percentage >= 80) return colors.warning;
  return colors.primary;
}

export function MonthOverview({
  data,
  goals,
  onGoalPress,
  onViewAllGoalsPress,
}: MonthOverviewProps) {
  const {
    referenceMonth,
    totalIncome,
    totalExpense,
    monthlyResult,
  } = data;

  const prioritizedGoals = [...goals]
    .sort(
      (a, b) =>
        b.consumedPercentage - a.consumedPercentage
    )
    .slice(0, 3);

  return (
    <View className="mt-2">
      {/* Cabeçalho */}
      <View className="mb-3 flex-row items-center">
        <View className="mr-2 h-8 w-8 items-center justify-center rounded-xl bg-appBackground">
          <Feather
            name="bar-chart-2"
            size={16}
            color={colors.primary}
          />
        </View>

        <View className="flex-1">
          <Text className="text-base font-bold tracking-tight text-textPrimary">
            Visão do mês
          </Text>

          <Text className="mt-0.5 text-xs capitalize text-textSecondary">
            {formatReferenceMonth(referenceMonth)}
          </Text>
        </View>
      </View>

      <View
        className="overflow-hidden rounded-[22px] border border-appBorder bg-appSurface p-4"
        style={{
          shadowColor: colors.primary,
          shadowOffset: { width: 0, height: 5 },
          shadowOpacity: 0.05,
          shadowRadius: 12,
          elevation: 2,
        }}
      >
        {/* Receitas e despesas */}
        <View className="flex-row">
          <View className="flex-1 pr-2">
            <View className="mb-2 flex-row items-center">
              <Feather
                name="arrow-down-left"
                size={15}
                color={colors.success}
              />

              <Text className="ml-1.5 text-xs text-textSecondary">
                Receitas
              </Text>
            </View>

            <Text
              className="text-lg font-bold tracking-tight text-textPrimary"
              numberOfLines={1}
              adjustsFontSizeToFit
            >
              {formatCurrency(totalIncome)}
            </Text>
          </View>

          <View className="mx-2 w-px bg-appBorder" />

          <View className="flex-1 pl-2">
            <View className="mb-2 flex-row items-center">
              <Feather
                name="arrow-up-right"
                size={15}
                color={colors.danger}
              />

              <Text className="ml-1.5 text-xs text-textSecondary">
                Despesas
              </Text>
            </View>

            <Text
              className="text-lg font-bold tracking-tight text-textPrimary"
              numberOfLines={1}
              adjustsFontSizeToFit
            >
              {formatCurrency(totalExpense)}
            </Text>
          </View>
        </View>

        {/* Resultado do mês */}
        <View className="mt-4 rounded-2xl bg-appBackground p-3">
          <Text className="text-xs text-textSecondary">
            Resultado do mês
          </Text>

          <Text
            className="mt-1 text-xl font-bold tracking-tight"
            style={{
              color:
                monthlyResult >= 0
                  ? colors.success
                  : colors.danger,
            }}
          >
            {monthlyResult > 0 ? "+" : ""}
            {formatCurrency(monthlyResult)}
          </Text>

          <Text className="mt-1 text-xs text-textSecondary">
            {monthlyResult > 0
              ? "Suas receitas superam suas despesas."
              : monthlyResult < 0
                ? "Suas despesas superam suas receitas."
                : "Suas receitas e despesas estão equilibradas."}
          </Text>
        </View>

        {/* Metas prioritárias */}
        <View className="mt-5">
          <View className="mb-3 flex-row items-center justify-between">
            <View className="flex-1 flex-row items-center">
              <Feather
                name="target"
                size={16}
                color={colors.primary}
              />

              <Text className="ml-2 text-sm font-bold text-textPrimary">
                Metas em destaque
              </Text>
            </View>

            {onViewAllGoalsPress && (
              <Pressable
                onPress={onViewAllGoalsPress}
                hitSlop={8}
                accessibilityRole="button"
              >
                <Text
                  className="text-xs font-semibold"
                  style={{ color: colors.primary }}
                >
                  Ver todas
                </Text>
              </Pressable>
            )}
          </View>

          {prioritizedGoals.length > 0 ? (
            <View>
              {prioritizedGoals.map((goal, index) => {
                const percentage = goal.consumedPercentage;

                const progressWidth = Math.max(
                  0,
                  Math.min(percentage, 100)
                );

                const progressColor =
                  getProgressColor(percentage);

                return (
                  <View
                    key={goal.goalId}
                    className={
                      index > 0
                        ? "mt-4 border-t border-appBorder pt-4"
                        : ""
                    }
                  >
                    <View className="flex-row items-center">
                      <View className="mr-3 h-10 w-10 items-center justify-center rounded-xl bg-appBackground">
                        <Feather
                          name="target"
                          size={18}
                          color={colors.primary}
                        />
                      </View>

                      <View className="flex-1">
                        <Text
                          className="text-sm font-semibold text-textPrimary"
                          numberOfLines={1}
                        >
                          {goal.categoryName}
                        </Text>

                        <Text className="mt-0.5 text-xs text-textSecondary">
                          {formatCurrency(goal.currentAmount)} de{" "}
                          {formatCurrency(goal.targetAmount)}
                        </Text>
                      </View>

                      <Text
                        className="ml-2 text-sm font-bold"
                        style={{ color: progressColor }}
                      >
                        {Math.round(percentage)}%
                      </Text>
                    </View>

                    <View className="mt-3 h-1.5 overflow-hidden rounded-full bg-appBackground">
                      <View
                        className="h-full rounded-full"
                        style={{
                          width: `${progressWidth}%`,
                          backgroundColor: progressColor,
                        }}
                      />
                    </View>

                    {percentage >= 100 && (
                      <Text className="mt-2 text-xs font-medium text-red-500">
                        Limite atingido ou ultrapassado.
                      </Text>
                    )}

                    {onGoalPress && (
                      <Pressable
                        onPress={() => onGoalPress(goal)}
                        hitSlop={8}
                        accessibilityRole="button"
                        className="mt-2"
                      >
                        <Text
                          className="text-xs font-medium"
                          style={{ color: colors.primary }}
                        >
                          Ver detalhes
                        </Text>
                      </Pressable>
                    )}
                  </View>
                );
              })}
            </View>
          ) : (
            <View className="items-center rounded-xl bg-appBackground px-4 py-5">
              <Feather
                name="target"
                size={24}
                color={colors.primary}
              />

              <Text className="mt-2 text-sm font-semibold text-textPrimary">
                Nenhuma meta em destaque
              </Text>

              <Text className="mt-1 text-center text-xs text-textSecondary">
                Crie uma meta para acompanhar seus gastos por categoria.
              </Text>
            </View>
          )}
        </View>
      </View>
    </View>
  );
}
