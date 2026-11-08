
import { Text, View, Pressable } from "react-native";
import Feather from "@expo/vector-icons/Feather";

import { colors } from "@/constants/colors";
import { UpcomingCommitment } from "../types/home";


type UpcomingCommitmentsProps = {
  commitments: UpcomingCommitment[];
  onCommitmentPress?: (commitment: UpcomingCommitment) => void;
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

function getCommitmentConfig(type: UpcomingCommitment["type"]) {
  switch (type) {
    case "INVOICE":
      return {
        icon: "credit-card" as const,
        label: "Fatura do cartão",
      };

    case "RECURRENCE":
      return {
        icon: "repeat" as const,
        label: "Recorrência",
      };
  }
}

export function UpcomingCommitments({
  commitments,
  onCommitmentPress,
}: UpcomingCommitmentsProps) {
  const sortedCommitments = [...commitments].sort((a, b) =>
    a.dueDate.localeCompare(b.dueDate)
  );

  return (
    <View>
      <View className="mb-3 mt-2 flex-row items-center">
        <View className="mr-2 h-8 w-8 items-center justify-center rounded-xl bg-appBackground">
          <Feather
            name="calendar"
            size={16}
            color={colors.primary}
          />
        </View>

        <View className="flex-1">
          <Text className="text-base font-bold tracking-tight text-textPrimary">
            Próximos compromissos
          </Text>

          <Text className="mt-0.5 text-xs text-textSecondary">
            Despesas previstas para os próximos dias.
          </Text>
        </View>
      </View>

      <View
        className="overflow-hidden rounded-[22px] border border-appBorder bg-appSurface"
        style={{
          shadowColor: colors.primary,
          shadowOffset: { width: 0, height: 5 },
          shadowOpacity: 0.05,
          shadowRadius: 12,
          elevation: 2,
        }}
      >
        {sortedCommitments.length > 0 ? (
          <View className="px-4">
            {sortedCommitments.map((commitment, index) => {
              const config = getCommitmentConfig(commitment.type);
              const isLast = index === sortedCommitments.length - 1;
              const canNavigate =
                !!onCommitmentPress && !!commitment.referenceId;

              return (
                <Pressable
                  key={`${commitment.type}-${commitment.referenceId ?? index}-${commitment.dueDate}`}
                  onPress={
                    canNavigate
                      ? () => onCommitmentPress?.(commitment)
                      : undefined
                  }
                  disabled={!canNavigate}
                  className={`flex-row items-center py-4 ${
                    !isLast ? "border-b border-appBorder" : ""
                  }`}
                >
                  <View className="h-10 w-10 items-center justify-center rounded-xl bg-appBackground">
                    <Feather
                      name={config.icon}
                      size={18}
                      color={colors.primary}
                    />
                  </View>

                  <View className="ml-3 flex-1">
                    <Text
                      className="text-sm font-semibold text-textPrimary"
                      numberOfLines={1}
                    >
                      {commitment.name}
                    </Text>

                    <Text className="mt-1 text-xs text-textSecondary">
                      {config.label}
                      {commitment.categoryName
                        ? ` • ${commitment.categoryName}`
                        : ""}
                    </Text>

                    <Text className="mt-1 text-xs text-textSecondary">
                      Vencimento: {formatDate(commitment.dueDate)}
                    </Text>
                  </View>

                  <View className="ml-2 flex-row items-center gap-2">
                    <Text className="text-sm font-bold text-textPrimary">
                      {currencyFormatter.format(commitment.amount)}
                    </Text>

                    {canNavigate && (
                      <Feather
                        name="chevron-right"
                        size={15}
                        color={colors.textSecondary}
                      />
                    )}
                  </View>
                </Pressable>
              );
            })}
          </View>
        ) : (
          <View className="items-center px-4 py-6">
            <Feather
              name="check-circle"
              size={26}
              color={colors.primary}
            />

            <Text className="mt-3 text-sm font-semibold text-textPrimary">
              Nenhum compromisso previsto
            </Text>

            <Text className="mt-1 text-center text-xs text-textSecondary">
              Não há compromissos futuros para exibir.
            </Text>
          </View>
        )}
      </View>
    </View>
  );
}
