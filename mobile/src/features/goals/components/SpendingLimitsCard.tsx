import { colors } from "@/constants/colors";
import { Ionicons } from "@expo/vector-icons";
import { Text, View } from "react-native";




type LimitItemProps = {
  icon: keyof typeof Ionicons.glyphMap;
  title: string;
  spent: number;
  limit: number;
  percentage: number;
  progressColor: string;
};

function LimitItem({
  icon,
  title,
  spent,
  limit,
  percentage,
  progressColor,
}: LimitItemProps) {
  const formatCurrency = (value: number) =>
    value.toLocaleString("pt-BR", {
      style: "currency",
      currency: "BRL",
    });

  const remaining = limit - spent;
  const progressWidth = Math.min(Math.max(percentage, 0), 100);

  return (
    <View className="mb-5 last:mb-0">
      {/* Categoria e percentual */}
      <View className="mb-3 flex-row items-center">
        <View className="mr-3 h-11 w-11 items-center justify-center rounded-xl bg-appBackground">
          <Ionicons
            name={icon}
            size={21}
            color={colors.textSecondary}
          />
        </View>

        <View className="flex-1">
          <Text className="text-sm font-semibold text-textPrimary">
            {title}
          </Text>

          <Text className="mt-1 text-xs text-textSecondary">
            {percentage >= 100
              ? "Limite ultrapassado"
              : `${formatCurrency(Math.max(remaining, 0))} disponíveis`}
          </Text>
        </View>

        <View className="items-end">
          <Text
            className="text-base font-bold"
            style={{ color: progressColor }}
          >
            {Math.round(percentage)}%
          </Text>
          <Text className="mt-1 text-[11px] text-textSecondary">
            utilizado
          </Text>
        </View>
      </View>

      {/* Barra de progresso */}
      <View className="h-2 overflow-hidden rounded-full bg-appBorder">
        <View
          className="h-full rounded-full"
          style={{
            width: `${progressWidth}%`,
            backgroundColor: progressColor,
          }}
        />
      </View>

      {/* Valores */}
      <View className="mt-2 flex-row items-center justify-between">
        <Text className="text-xs text-textSecondary">
          Gasto: {formatCurrency(spent)}
        </Text>

        <Text className="text-xs font-medium text-textSecondary">
          Limite: {formatCurrency(limit)}
        </Text>
      </View>
    </View>
  );
}

export function SpendingLimitsCard() {
  return (
    <View className="mb-4 rounded-2xl border border-appBorder bg-appSurface p-5">
      {/* Cabeçalho */}
      <View className="mb-6 flex-row items-start">
        <View className="mr-3 h-10 w-10 items-center justify-center rounded-xl bg-appBackground">
          <Ionicons
            name="pie-chart-outline"
            size={20}
            color={colors.primary}
          />
        </View>

        <View className="flex-1">
          <Text className="text-base font-bold text-textPrimary">
            Limites de gastos
          </Text>

          <Text className="mt-1 text-sm leading-5 text-textSecondary">
            Acompanhe seus gastos e veja quanto ainda pode utilizar.
          </Text>
        </View>
      </View>

      <LimitItem
        icon="restaurant-outline"
        title="Alimentação"
        spent={120}
        limit={400}
        percentage={30}
        progressColor={colors.primary}
      />

      <View className="mb-5 h-px bg-appBorder" />

      <LimitItem
        icon="game-controller-outline"
        title="Lazer"
        spent={280}
        limit={300}
        percentage={93}
        progressColor={colors.warning}
      />
    </View>
  );
}
