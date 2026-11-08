
import React, { useCallback } from "react";
import {
  ActivityIndicator,
  Pressable,
  Text,
  View,
} from "react-native";
import { Ionicons } from "@expo/vector-icons";
import { useFocusEffect, useRouter } from "expo-router";

import { colors } from "@/constants/colors";
import { useSpendingLimits } from "../hooks/useSpendingLimits";
import type { SpendingLimit } from "../types/spending-limit.types";

type LimitItemProps = SpendingLimit;

const formatCurrency = (value: number): string =>
  value.toLocaleString("pt-BR", {
    style: "currency",
    currency: "BRL",
  });

function LimitItem({
  icon,
  title,
  spent,
  limit,
  percentage,
  progressColor,
}: LimitItemProps) {
  const remaining = limit - spent;

  const progressWidth = Math.min(
    Math.max(percentage, 0),
    100
  );

  const getLimitMessage = () => {
    if (percentage > 100) {
      return "Limite ultrapassado";
    }

    if (percentage >= 100) {
      return "Limite atingido";
    }

    return `${formatCurrency(
      Math.max(remaining, 0)
    )} disponíveis`;
  };

  return (
    <View className="mb-5">
      {/* INFORMAÇÕES DA META */}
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
            {getLimitMessage()}
          </Text>
        </View>

        <Text
          className="text-base font-bold"
          style={{ color: progressColor }}
        >
          {Math.round(percentage)}%
        </Text>
      </View>

      {/* BARRA DE PROGRESSO */}
      <View className="h-2 overflow-hidden rounded-full bg-appBorder">
        <View
          className="h-full rounded-full"
          style={{
            width: `${progressWidth}%`,
            backgroundColor: progressColor,
          }}
        />
      </View>

      {/* VALORES */}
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
  const router = useRouter();

  const {
    limits,
    loading,
    error,
    refetch,
  } = useSpendingLimits();

  // Atualiza os dados quando a tela recebe foco.
  useFocusEffect(
    useCallback(() => {
      void refetch();
    }, [refetch])
  );
  const MAX_VISIBLE_LIMITS = 3;


 const visibleLimits = [...limits]
  .sort((a, b) => b.percentage - a.percentage)
  .slice(0, MAX_VISIBLE_LIMITS);

  const hasMoreLimits = limits.length > MAX_VISIBLE_LIMITS;

  const renderContent = () => {
    if (loading) {
      return (
        <View className="items-center py-6">
          <ActivityIndicator
            size="small"
            color={colors.primary}
          />

          <Text className="mt-3 text-sm text-textSecondary">
            Carregando metas...
          </Text>
        </View>
      );
    }

    if (error) {
      return (
        <View className="items-center py-5">
          <Ionicons
            name="alert-circle-outline"
            size={28}
            color={colors.danger}
          />

          <Text className="mt-3 text-center text-sm text-textSecondary">
            {error}
          </Text>

          <Pressable
            onPress={() => void refetch()}
            className="mt-4 rounded-xl border border-appBorder px-5 py-3"
          >
            <Text
              className="text-sm font-semibold"
              style={{ color: colors.primary }}
            >
              Tentar novamente
            </Text>
          </Pressable>
        </View>
      );
    }

    if (limits.length === 0) {
      return (
        <View className="items-center py-5">
          <Ionicons
            name="flag-outline"
            size={28}
            color={colors.textSecondary}
          />

          <Text className="mt-3 text-center text-sm text-textSecondary">
            Nenhuma meta de gasto cadastrada.
          </Text>
        </View>
      );
    }

    return (
      <>
        {visibleLimits.map((item, index) => (
          <React.Fragment key={item.id}>
            {index > 0 && (
              <View className="mb-5 h-px bg-appBorder" />
            )}

            <LimitItem {...item} />
          </React.Fragment>
        ))}

        {/* VER TODAS AS METAS */}
        {hasMoreLimits && (
          <>
            <View className="mt-1 h-px bg-appBorder" />

            <Pressable
              onPress={() => router.push("/goals/manage")}
              className="mt-4 flex-row items-center justify-center rounded-xl py-3"
            >
              <Text
                className="mr-2 text-sm font-semibold"
                style={{ color: colors.primary }}
              >
                Ver todas as metas
              </Text>

              <Ionicons
                name="arrow-forward-outline"
                size={17}
                color={colors.primary}
              />
            </Pressable>
          </>
        )}
      </>
    );
  };

  return (
    <View className="mb-4 rounded-2xl border border-appBorder bg-appSurface p-5">
      {/* HEADER */}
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

      
      {renderContent()}
    </View>
  );
}
