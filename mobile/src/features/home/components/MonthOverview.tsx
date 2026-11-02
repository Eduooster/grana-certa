
import { Text, View } from "react-native";
import Feather from "@expo/vector-icons/Feather";
import { colors } from "@/constants/colors";


export type CategoryGoalProgress = {
  id: string;
  categoryName: string;
  icon: React.ComponentProps<typeof Feather>["name"];
  spentAmount: number;
  limitAmount: number;
  trackedByUser?: boolean;
};

type MonthOverviewProps = {
  monthLabel: string;
  income: number;
  expenses: number;
  goals: CategoryGoalProgress[];
  onGoalPress?: (goal: CategoryGoalProgress) => void;
  onViewAllGoalsPress?: () => void;
};

const currencyFormatter = new Intl.NumberFormat("pt-BR", {
  style: "currency",
  currency: "BRL",
});

function formatCurrency(value: number) {
  return currencyFormatter.format(value);
}

function getGoalPercentage(goal: CategoryGoalProgress) {
  if (goal.limitAmount <= 0) {
    return goal.spentAmount > 0 ? 100 : 0;
  }

  return (goal.spentAmount / goal.limitAmount) * 100;
}

function getProgressColor(percentage: number) {
  if (percentage >= 100) return "#1E3A47";
  if (percentage >= 80) return "#1E3A47";
  return colors.primary;
}

export function MonthOverview({
  monthLabel,
  income,
  expenses,
  goals,
  onGoalPress,
  onViewAllGoalsPress,
}: MonthOverviewProps) {
  const monthlyResult = income - expenses;

  // Prioriza metas próximas ou acima do limite.
  // Em caso de empate, prioriza as escolhidas pelo usuário.
  const prioritizedGoals = [...goals]
    .sort((a, b) => {
      const percentageDifference =
        getGoalPercentage(b) - getGoalPercentage(a);

      if (percentageDifference !== 0) {
        return percentageDifference;
      }

      return Number(b.trackedByUser ?? false) -
        Number(a.trackedByUser ?? false);
    })
    .slice(0, 3);

  return (
    <View className="mt-2">
      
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
            {monthLabel}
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
                color="#16A34A"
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
              {formatCurrency(income)}
            </Text>
          </View>

          <View className="mx-2 w-px bg-appBorder" />

          <View className="flex-1 pl-2">
            <View className="mb-2 flex-row items-center">
              <Feather
                name="arrow-up-right"
                size={15}
                color="#EF4444"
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
              {formatCurrency(expenses)}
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
              color: monthlyResult >= 0 ? "#16A34A" : "#EF4444",
            }}
          >
            {monthlyResult > 0 ? "+" : ""}
            {formatCurrency(monthlyResult)}
          </Text>

          <Text className="mt-1 text-xs text-textSecondary">
            {monthlyResult >= 0
              ? "Suas receitas superam suas despesas."
              : "Suas despesas superam suas receitas."}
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
              <Text
                onPress={onViewAllGoalsPress}
                className="text-xs font-semibold"
                style={{ color: colors.primary }}
              >
                Ver todas
              </Text>
            )}
          </View>

          {prioritizedGoals.length > 0 ? (
            <View>
              {prioritizedGoals.map((goal, index) => {
                const percentage = getGoalPercentage(goal);
                const progressWidth = Math.min(percentage, 100);
                const progressColor = getProgressColor(percentage);

                return (
                  <View
                    key={goal.id}
                    className={`${
                      index > 0
                        ? "mt-4 border-t border-appBorder pt-4"
                        : ""
                    }`}
                  >
                    <View className="flex-row items-center">
                      <View className="mr-3 h-10 w-10 items-center justify-center rounded-xl bg-appBackground">
                        <Feather
                          name={goal.icon}
                          size={18}
                          color={colors.primary}
                        />
                      </View>

                      <View className="flex-1">
                        <Text className="text-sm font-semibold text-textPrimary">
                          {goal.categoryName}
                        </Text>

                        <Text className="mt-0.5 text-xs text-textSecondary">
                          {formatCurrency(goal.spentAmount)} de{" "}
                          {formatCurrency(goal.limitAmount)}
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
                      <Text
                        onPress={() => onGoalPress(goal)}
                        className="mt-2 text-xs font-medium"
                        style={{ color: colors.primary }}
                      >
                        Ver detalhes
                      </Text>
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
                Nenhuma meta cadastrada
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
