import React from "react";
import { Pressable, Text, View } from "react-native";
import { useRouter } from "expo-router";
import { Ionicons } from "@expo/vector-icons";
import { ScreenContainer } from "@/components/layouts/ScreenContainer";
import { colors } from "@/constants/colors";
import { mockSpendingLimits } from "../mock/spendingLImits.mock";



export function ManageGoalsScreen() {
  const router = useRouter();

  const formatCurrency = (value: number) =>
    value.toLocaleString("pt-BR", {
      style: "currency",
      currency: "BRL",
    });

  const limits = [...mockSpendingLimits].sort(
    (a, b) => b.percentage - a.percentage
  );

  return (
    <ScreenContainer>
      
        <View className="mb-6 flex-row items-center">
         
           
          <View className="flex-1">
            <Text className="text-xl font-bold text-textPrimary">
              Gerenciar limites
            </Text>

            <Text className="mt-1 text-xs text-textSecondary">
              {limits.length} metas de gastos cadastradas
            </Text>
          </View>
        </View>
          <Pressable
        onPress={() => router.push('/goals/create')}
        className="mt-4 flex-row items-center justify-center rounded-2xl border border-dashed border-appBorder bg-appSurface py-4 active:opacity-70">
        <Ionicons name="add-circle-outline" size={20} color={colors.primary} />

        <Text className="ml-2 text-sm font-semibold" style={{ color: colors.primary }}>
         Criar meta
        </Text>
      </Pressable>

        <View className="rounded-2xl border border-appBorder bg-appSurface p-5">
          {limits.map((item, index) => (
            <React.Fragment key={item.id}>
              {index > 0 && (
                <View className="my-5 h-px bg-appBorder" />
              )}

              <View>
                <View className="mb-3 flex-row items-center">
                  <View className="mr-3 h-11 w-11 items-center justify-center rounded-xl bg-appBackground">
                    <Ionicons
                      name={item.icon}
                      size={21}
                      color={colors.textSecondary}
                    />
                  </View>

                  <View className="flex-1">
                    <Text className="text-sm font-semibold text-textPrimary">
                      {item.title}
                    </Text>

                    <Text className="mt-1 text-xs text-textSecondary">
                      {item.percentage >= 100
                        ? "Limite ultrapassado"
                        : `${formatCurrency(
                            Math.max(item.limit - item.spent, 0)
                          )} disponíveis`}
                    </Text>
                  </View>

                  <Text
                    className="text-base font-bold"
                    style={{ color: item.progressColor }}
                  >
                    {Math.round(item.percentage)}%
                  </Text>

                  <Pressable
                    onPress={() =>
                      console.log("Editar meta:", item.id)
                    }
                    className="ml-3 h-9 w-9 items-center justify-center"
                  >
                    <Ionicons
                      name="ellipsis-vertical"
                      size={19}
                      color={colors.textSecondary}
                    />
                  </Pressable>
                </View>

                <View className="h-2 overflow-hidden rounded-full bg-appBorder">
                  <View
                    className="h-full rounded-full"
                    style={{
                      width: `${Math.min(
                        Math.max(item.percentage, 0),
                        100
                      )}%`,
                      backgroundColor: item.progressColor,
                    }}
                  />
                </View>

                <View className="mt-2 flex-row items-center justify-between">
                  <Text className="text-xs text-textSecondary">
                    Gasto: {formatCurrency(item.spent)}
                  </Text>

                  <Text className="text-xs font-medium text-textSecondary">
                    Limite: {formatCurrency(item.limit)}
                  </Text>
                </View>
              </View>
            </React.Fragment>
          ))}
        </View>
      
    </ScreenContainer>
  );
}