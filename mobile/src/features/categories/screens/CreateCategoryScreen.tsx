
import React, { useMemo, useState } from 'react';
import {
  ActivityIndicator,
  Alert,
  Pressable,
  ScrollView,
  Text,
  TextInput,
  View,
} from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { useRouter } from 'expo-router';

import { colors } from '@/constants/colors';
import { useCategories } from '../hooks/useCategories';
import { useCreateCategory } from '../hooks/useCreateCategory';

import type {
  CategoryType,
} from '../types/category.types';

export function CreateCategoryScreen() {
  const router = useRouter();

  const {
    categories,
    loading: loadingCategories,
    error: categoriesError,
    refetch,
  } = useCategories();

  const {
    createCategory,
    loading,
    error,
  } = useCreateCategory();

  const [name, setName] = useState('');
  const [type, setType] =
    useState<CategoryType>('EXPENSE');

  const [parentCategoryId, setParentCategoryId] =
    useState<string | null>(null);

  const [showParentCategories, setShowParentCategories] =
    useState(false);

  const availableParents = useMemo(() => {
    return categories
      .filter(
        (category) =>
          category.status === 'ACTIVE' &&
          category.type === type
      )
      .sort((a, b) =>
        a.name.localeCompare(b.name, 'pt-BR')
      );
  }, [categories, type]);

  const selectedParent = categories.find(
    (category) => category.id === parentCategoryId
  );

  const handleTypeChange = (value: CategoryType) => {
    setType(value);
    setParentCategoryId(null);
    setShowParentCategories(false);
  };

  const handleSubmit = async () => {
    const normalizedName = name.trim();

    if (!normalizedName) {
      Alert.alert(
        'Nome obrigatório',
        'Informe o nome da categoria.'
      );
      return;
    }

    const result = await createCategory({
      name: normalizedName,
      type,
      parentCategoryId,
    });

    if (!result) return;

    Alert.alert(
      'Categoria criada',
      'Sua categoria foi cadastrada com sucesso.',
      [
        {
          text: 'OK',
          onPress: () => router.back(),
        },
      ]
    );
     router.replace("/categories");
  };

  return (
    <View className="flex-1 bg-appBackground">
      <ScrollView
        className="flex-1"
        contentContainerStyle={{
          paddingHorizontal: 20,
          paddingTop: 24,
          paddingBottom: 48,
        }}
        keyboardShouldPersistTaps="handled"
        showsVerticalScrollIndicator={false}
      >
        {/* Header */}
        <View className="mb-8">
          <Pressable
            onPress={() => router.back()}
            className="mb-5 h-10 w-10 items-center justify-center rounded-xl bg-appSurface"
          >
            <Ionicons
              name="arrow-back"
              size={22}
              color={colors.text}
            />
          </Pressable>

          <Text className="mb-2 text-xs font-semibold uppercase tracking-widest text-textSecondary">
            ORGANIZAÇÃO
          </Text>

          <Text className="text-2xl font-bold text-textPrimary">
            Nova categoria
          </Text>

          <Text className="mt-2 text-sm leading-5 text-textSecondary">
            Personalize a organização das suas
            movimentações financeiras.
          </Text>
        </View>

        {/* Formulário */}
        <View className="rounded-2xl border border-appBorder bg-appSurface p-5">
          {/* Nome */}
          <View className="mb-6">
            <Text className="mb-2 text-sm font-semibold text-textPrimary">
              Nome da categoria
            </Text>

            <TextInput
              value={name}
              onChangeText={setName}
              placeholder="Ex.: Academia, Viagens..."
              placeholderTextColor={colors.textSecondary}
              maxLength={60}
              className="rounded-xl border border-appBorder bg-appBackground px-4 py-4 text-sm text-textPrimary"
            />

            <Text className="mt-2 text-xs text-textSecondary">
              Escolha um nome fácil de identificar.
            </Text>
          </View>

          {/* Tipo */}
          <View className="mb-6">
            <Text className="mb-3 text-sm font-semibold text-textPrimary">
              Tipo de categoria
            </Text>

            <View className="flex-row gap-3">
              <Pressable
                onPress={() =>
                  handleTypeChange('EXPENSE')
                }
                className="flex-1 flex-row items-center justify-center rounded-xl border py-4"
                style={{
                  borderColor:
                    type === 'EXPENSE'
                      ? colors.danger
                      : colors.border,
                  backgroundColor:
                    type === 'EXPENSE'
                      ? '#FEF2F2'
                      : colors.surface,
                }}
              >
                <Ionicons
                  name="arrow-up-outline"
                  size={19}
                  color={
                    type === 'EXPENSE'
                      ? colors.danger
                      : colors.textSecondary
                  }
                />

                <Text
                  className="ml-2 text-sm font-semibold"
                  style={{
                    color:
                      type === 'EXPENSE'
                        ? colors.danger
                        : colors.textSecondary,
                  }}
                >
                  Despesa
                </Text>
              </Pressable>

              <Pressable
                onPress={() =>
                  handleTypeChange('INCOME')
                }
                className="flex-1 flex-row items-center justify-center rounded-xl border py-4"
                style={{
                  borderColor:
                    type === 'INCOME'
                      ? colors.success
                      : colors.border,
                  backgroundColor:
                    type === 'INCOME'
                      ? '#ECFDF5'
                      : colors.surface,
                }}
              >
                <Ionicons
                  name="arrow-down-outline"
                  size={19}
                  color={
                    type === 'INCOME'
                      ? colors.success
                      : colors.textSecondary
                  }
                />

                <Text
                  className="ml-2 text-sm font-semibold"
                  style={{
                    color:
                      type === 'INCOME'
                        ? colors.success
                        : colors.textSecondary,
                  }}
                >
                  Receita
                </Text>
              </Pressable>
            </View>
          </View>

          {/* Categoria pai */}
          <View>
            <Text className="mb-2 text-sm font-semibold text-textPrimary">
              Categoria principal
            </Text>

            <Text className="mb-3 text-xs leading-5 text-textSecondary">
              Opcional. Vincule esta categoria a uma
              categoria já existente.
            </Text>

            <Pressable
              onPress={() =>
                setShowParentCategories(
                  (previous) => !previous
                )
              }
              className="flex-row items-center justify-between rounded-xl border border-appBorder bg-appBackground px-4 py-4"
            >
              <Text
                className="text-sm"
                style={{
                  color: selectedParent
                    ? colors.text
                    : colors.textSecondary,
                }}
              >
                {selectedParent?.name ??
                  'Nenhuma categoria principal'}
              </Text>

              <Ionicons
                name={
                  showParentCategories
                    ? 'chevron-up'
                    : 'chevron-down'
                }
                size={19}
                color={colors.textSecondary}
              />
            </Pressable>

            {showParentCategories && (
              <View className="mt-2 rounded-xl border border-appBorder bg-appSurface p-2">
                <Pressable
                  onPress={() => {
                    setParentCategoryId(null);
                    setShowParentCategories(false);
                  }}
                  className="flex-row items-center justify-between rounded-lg px-3 py-3"
                >
                  <Text className="text-sm text-textPrimary">
                    Nenhuma
                  </Text>

                  {parentCategoryId === null && (
                    <Ionicons
                      name="checkmark"
                      size={19}
                      color={colors.primary}
                    />
                  )}
                </Pressable>

                {loadingCategories ? (
                  <ActivityIndicator
                    className="py-4"
                    color={colors.primary}
                  />
                ) : categoriesError ? (
                  <Pressable
                    onPress={() => void refetch()}
                    className="px-3 py-4"
                  >
                    <Text className="text-sm text-textSecondary">
                      Erro ao carregar. Toque para tentar novamente.
                    </Text>
                  </Pressable>
                ) : (
                  availableParents.map((category) => (
                    <Pressable
                      key={category.id}
                      onPress={() => {
                        setParentCategoryId(category.id);
                        setShowParentCategories(false);
                      }}
                      className="flex-row items-center justify-between rounded-lg px-3 py-3"
                    >
                      <Text className="flex-1 text-sm text-textPrimary">
                        {category.name}
                      </Text>

                      {parentCategoryId === category.id && (
                        <Ionicons
                          name="checkmark"
                          size={19}
                          color={colors.primary}
                        />
                      )}
                    </Pressable>
                  ))
                )}
              </View>
            )}
          </View>
        </View>

        {/* Erro */}
        {error && (
          <View className="mt-5 flex-row items-start rounded-xl border border-red-200 bg-red-50 p-4">
            <Ionicons
              name="alert-circle-outline"
              size={20}
              color={colors.danger}
            />

            <Text className="ml-2 flex-1 text-sm text-red-700">
              {error}
            </Text>
          </View>
        )}

        {/* Salvar */}
        <Pressable
          onPress={() => void handleSubmit()}
          disabled={loading || !name.trim()}
          className="mt-7 flex-row items-center justify-center rounded-2xl py-4"
          style={{
            backgroundColor: colors.primary,
            opacity: loading || !name.trim() ? 0.5 : 1,
          }}
        >
          {loading ? (
            <ActivityIndicator color="#FFFFFF" />
          ) : (
            <>
              <Ionicons
                name="checkmark-circle-outline"
                size={21}
                color="#FFFFFF"
              />

              <Text className="ml-2 text-sm font-semibold text-white">
                Criar categoria
              </Text>
            </>
          )}
        </Pressable>
      </ScrollView>
    </View>
  );
}
