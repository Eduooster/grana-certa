
import DateTimePicker from "@react-native-community/datetimepicker";
import { useState } from "react";
import {
  View,
  Text,
  TextInput,
  Pressable,
  ActivityIndicator,
  Alert,
} from "react-native";
import { Ionicons } from "@expo/vector-icons";
import { ScreenContainer } from "@/components/layouts/ScreenContainer";
import { useCreateGoal } from "../hooks/useCreateGoal";
import type { CreateGoalRequest } from "../types/goal.types";

type Category = {
  id: string;
  name: string;
};

type CreateGoalScreenProps = {
  categories: Category[];
  onBack: () => void;
};

const colors = {
  primary: "#1E3A47",
  text: "#0F171A",
  muted: "#52626B",
  border: "#E1E6EB",
  background: "#F1F4F6",
  surface: "#FFFFFF",
};

function formatDate(date: Date): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");

  return `${year}-${month}-${day}`;
}

function displayDate(date: Date): string {
  return date.toLocaleDateString("pt-BR");
}

export function CreateGoalScreen({
  categories,
  onBack,
}: CreateGoalScreenProps) {
  const { createGoal, loading, error } = useCreateGoal();

  const [categoryId, setCategoryId] = useState<string | null>(null);
  const [amount, setAmount] = useState("");

  const [startDate, setStartDate] = useState(new Date());
  const [endDate, setEndDate] = useState(new Date());

  const [showStartPicker, setShowStartPicker] = useState(false);
  const [showEndPicker, setShowEndPicker] = useState(false);

  const selectedCategory = categories.find(
    (category) => category.id === categoryId
  );

  async function handleSubmit() {
    if (loading) return;

    if (!categoryId) {
      Alert.alert("Atenção", "Selecione uma categoria.");
      return;
    }

    const normalizedAmount = amount
      .trim()
      .replace(/\s/g, "")
      .replace(/\./g, "")
      .replace(",", ".");

    const parsedAmount = Number(normalizedAmount);

    if (
      !Number.isFinite(parsedAmount) ||
      parsedAmount < 0.01
    ) {
      Alert.alert("Atenção", "Informe um valor válido.");
      return;
    }

    if (formatDate(endDate) < formatDate(startDate)) {
      Alert.alert(
        "Período inválido",
        "A data final não pode ser anterior à inicial."
      );
      return;
    }

    const request: CreateGoalRequest = {
      categoryId,
      limitAmount: parsedAmount,
      startDate: formatDate(startDate),
      endDate: formatDate(endDate),
    };

    const createdGoal = await createGoal(request);

    if (!createdGoal) {
      return;
    }

    Alert.alert(
      "Sucesso",
      "Meta criada com sucesso.",
      [
        {
          text: "OK",
          onPress: onBack,
        },
      ]
    );
  }

  return (
    <ScreenContainer flowBackground>
      <View className="w-full flex-1">
        {/* HEADER */}
        <View className="mb-6 pt-6">
          <Pressable
            onPress={onBack}
            disabled={loading}
            className="mb-5 h-[42px] w-[42px] items-center justify-center rounded-[14px] border border-appBorder bg-appSurface"
          >
            <Ionicons
              name="arrow-back"
              size={22}
              color={colors.text}
            />
          </Pressable>

          <Text
            className="mb-2 text-[11px] font-bold uppercase text-appPrimary"
            style={{ letterSpacing: 1.5 }}
          >
            METAS DE GASTOS
          </Text>

          <Text
            className="text-[27px] font-bold"
            style={{ color: colors.text }}
          >
            Nova meta
          </Text>

          <Text
            className="mt-[6px] text-sm"
            style={{ color: colors.primary }}
          >
            Defina um limite para seus gastos.
          </Text>
        </View>

        {/* INFO CARD */}
        <View className="mb-6 rounded-2xl bg-blue-50 p-4">
          <View className="mb-2 flex-row items-center">
            <Ionicons
              name="wallet-outline"
              size={20}
              color={colors.primary}
            />

            <Text
              className="ml-2 font-semibold"
              style={{ color: colors.primary }}
            >
              Controle seus gastos
            </Text>
          </View>

          <Text className="text-sm text-blue-900">
            Escolha uma categoria, defina quanto pretende
            gastar e o período da meta.
          </Text>
        </View>

        {/* CATEGORIAS */}
        <View className="mb-6 flex-row flex-wrap gap-2">
          {categories.map((category) => {
            const selected = category.id === categoryId;

            return (
              <Pressable
                key={category.id}
                onPress={() => setCategoryId(category.id)}
                disabled={loading}
                className="rounded-xl border px-4 py-3"
                style={{
                  borderColor: selected
                    ? colors.primary
                    : colors.border,
                  backgroundColor: selected
                    ? "#EFF6FF"
                    : colors.surface,
                }}
              >
                <Text
                  className="text-sm font-medium"
                  style={{
                    color: selected
                      ? colors.primary
                      : colors.text,
                  }}
                >
                  {category.name}
                </Text>
              </Pressable>
            );
          })}
        </View>

        {/* VALOR */}
        <Text className="mb-3 text-sm font-semibold text-appText">
          Limite de gastos
        </Text>

        <View className="mb-2 flex-row items-center rounded-2xl border border-appBorder bg-appSurface px-4">
          <Text className="mr-2 text-base font-semibold text-appMuted">
            R$
          </Text>

          <TextInput
            value={amount}
            onChangeText={setAmount}
            editable={!loading}
            keyboardType="decimal-pad"
            placeholder="0,00"
            placeholderTextColor={colors.muted}
            className="flex-1 py-4 text-lg font-semibold text-appText"
          />
        </View>

        <Text className="mb-6 text-xs text-appMuted">
          Valor máximo planejado para a categoria.
        </Text>

        {/* PERÍODO */}
        <Text className="mb-3 text-sm font-semibold text-appText">
          Período da meta
        </Text>

        <View className="mb-6 flex-row gap-3">
          {/* INÍCIO */}
          <View className="flex-1">
            <Text className="mb-2 text-xs text-appMuted">
              Data inicial
            </Text>

            <Pressable
              onPress={() => setShowStartPicker(true)}
              disabled={loading}
              className="flex-row items-center justify-between rounded-2xl border border-appBorder bg-appSurface px-3 py-4"
            >
              <Text className="text-sm text-appText">
                {displayDate(startDate)}
              </Text>

              <Ionicons
                name="calendar-outline"
                size={18}
                color={colors.muted}
              />
            </Pressable>
          </View>

          {/* FIM */}
          <View className="flex-1">
            <Text className="mb-2 text-xs text-appMuted">
              Data final
            </Text>

            <Pressable
              onPress={() => setShowEndPicker(true)}
              disabled={loading}
              className="flex-row items-center justify-between rounded-2xl border border-appBorder bg-appSurface px-3 py-4"
            >
              <Text className="text-sm text-appText">
                {displayDate(endDate)}
              </Text>

              <Ionicons
                name="calendar-outline"
                size={18}
                color={colors.muted}
              />
            </Pressable>
          </View>
        </View>

        {showStartPicker && (
          <DateTimePicker
            value={startDate}
            mode="date"
            onChange={(_, date) => {
              setShowStartPicker(false);

              if (date) {
                setStartDate(date);

                if (date > endDate) {
                  setEndDate(date);
                }
              }
            }}
          />
        )}

        {showEndPicker && (
          <DateTimePicker
            value={endDate}
            mode="date"
            minimumDate={startDate}
            onChange={(_, date) => {
              setShowEndPicker(false);
              if (date) setEndDate(date);
            }}
          />
        )}

        {/* RESUMO */}
        <View className="mb-6 rounded-2xl border border-appBorder bg-appSurface p-4">
          <Text className="mb-4 text-sm font-semibold text-appText">
            Resumo da meta
          </Text>

          <View className="mb-3 flex-row justify-between">
            <Text className="text-sm text-appMuted">
              Categoria
            </Text>

            <Text className="text-sm font-semibold text-appText">
              {selectedCategory?.name ?? "Não selecionada"}
            </Text>
          </View>

          <View className="flex-row justify-between">
            <Text className="text-sm text-appMuted">
              Limite definido
            </Text>

            <Text className="text-sm font-semibold text-appText">
              R$ {amount || "0,00"}
            </Text>
          </View>
        </View>

        {/* ERRO DA API */}
        {error && (
          <View className="mb-4 rounded-xl border border-red-200 bg-red-50 p-4">
            <Text className="text-sm text-red-700">
              {error}
            </Text>
          </View>
        )}

        {/* BOTÃO */}
        <Pressable
          onPress={handleSubmit}
          disabled={loading}
          className="items-center justify-center rounded-2xl py-4"
          style={{
            backgroundColor: colors.primary,
            opacity: loading ? 0.6 : 1,
          }}
        >
          {loading ? (
            <ActivityIndicator color="#FFFFFF" />
          ) : (
            <Text className="text-base font-semibold text-white">
              Criar meta
            </Text>
          )}
        </Pressable>
      </View>
    </ScreenContainer>
  );
}
