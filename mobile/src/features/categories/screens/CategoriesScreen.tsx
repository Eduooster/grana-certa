
import React, { useCallback, useMemo, useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  ScrollView,
  Text,
  TextInput,
  View,
} from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { useFocusEffect, useRouter } from 'expo-router';

import { colors } from '@/constants/colors';
import { useCategories } from '../hooks/useCategories';
import type {
  CategoryResponse,
  CategoryType,
} from '../types/category.types';
import { ScreenContainer } from '@/components/layouts/ScreenContainer';

type CategoryFilter = 'ALL' | CategoryType;

const FILTERS: {
  label: string;
  value: CategoryFilter;
}[] = [
  { label: 'Todas', value: 'ALL' },
  { label: 'Despesas', value: 'EXPENSE' },
  { label: 'Receitas', value: 'INCOME' },
];

function CategoryItem({
  category,
}: {
  category: CategoryResponse;
}) {
  const isExpense = category.type === 'EXPENSE';
  const isSystem = category.userId === null;

  return (
    <View className="flex-row items-center py-4">
      <View
        className="mr-3 h-12 w-12 items-center justify-center rounded-2xl"
        style={{
          backgroundColor: isExpense
            ? '#FEF2F2'
            : '#ECFDF5',
        }}
      >
        <Ionicons
          name={
            isExpense
              ? 'arrow-up-outline'
              : 'arrow-down-outline'
          }
          size={22}
          color={
            isExpense ? colors.danger : colors.success
          }
        />
      </View>

      <View className="flex-1">
        <Text className="text-sm font-semibold text-textPrimary">
          {category.name}
        </Text>

        <View className="mt-1 flex-row items-center">
          <Text className="text-xs text-textSecondary">
            {isExpense ? 'Despesa' : 'Receita'}
          </Text>

          <Text className="mx-2 text-xs text-textSecondary">
            •
          </Text>

          <Text className="text-xs text-textSecondary">
            {isSystem ? 'Sistema' : 'Personalizada'}
          </Text>
        </View>
      </View>

      {isSystem ? (
        <Ionicons
          name="lock-closed-outline"
          size={17}
          color={colors.textSecondary}
        />
      ) : (
        <Ionicons
          name="person-outline"
          size={18}
          color={colors.textSecondary}
        />
      )}
    </View>
  );
}

export function CategoriesScreen() {
  const router = useRouter();

  const {
    categories,
    loading,
    error,
    refetch,
  } = useCategories();

  

  const [search, setSearch] = useState('');
  const [filter, setFilter] =
    useState<CategoryFilter>('ALL');

  const filteredCategories = useMemo(() => {
    const normalizedSearch = search
      .trim()
      .toLocaleLowerCase('pt-BR');

    return categories
      .filter(
        (category) => category.status === 'ACTIVE'
      )
      .filter(
        (category) =>
          filter === 'ALL' || category.type === filter
      )
      .filter((category) =>
        category.name
          .toLocaleLowerCase('pt-BR')
          .includes(normalizedSearch)
      )
      .sort((a, b) =>
        a.name.localeCompare(b.name, 'pt-BR')
      );
  }, [categories, search, filter]);

  const customCount = categories.filter(
    (category) =>
      category.userId !== null &&
      category.status === 'ACTIVE'
  ).length;

  return (
    <View className="flex-1 bg-appBackground">
      <ScreenContainer
      >
        {/* Header */}
        <View className="mb-7">
          <Pressable
            onPress={() => router.back()}
            className="mb-5 h-10 w-10 items-center justify-center rounded-xl bg-appSurface"
          >
            <Ionicons
              name="arrow-back"
              size={21}
              color={colors.text}
            />
          </Pressable>

          <Text className="mb-2 text-xs font-semibold uppercase tracking-widest text-textSecondary">
            ORGANIZAÇÃO
          </Text>

          <Text className="text-2xl font-bold text-textPrimary">
            Categorias
          </Text>

          <Text className="mt-2 text-sm leading-5 text-textSecondary">
            Organize suas receitas e despesas com
            categorias personalizadas.
          </Text>
        </View>

        

      
        <Pressable
          onPress={() => router.push('/categories/create')}
          className="mb-6 flex-row items-center justify-center rounded-2xl py-4"
          style={{ backgroundColor: colors.primary }}
        >
          <Ionicons
            name="add-circle-outline"
            size={21}
            color="#FFFFFF"
          />

          <Text className="ml-2 text-sm font-semibold text-white">
            Nova categoria
          </Text>
        </Pressable>

        {/* Busca */}
        <View className="mb-4 flex-row items-center rounded-2xl border border-appBorder bg-appSurface px-4">
          <Ionicons
            name="search-outline"
            size={20}
            color={colors.textSecondary}
          />

          <TextInput
            value={search}
            onChangeText={setSearch}
            placeholder="Buscar categoria..."
            placeholderTextColor={colors.textSecondary}
            className="ml-3 flex-1 py-4 text-sm text-textPrimary"
            autoCorrect={false}
          />

          {search.length > 0 && (
            <Pressable onPress={() => setSearch('')}>
              <Ionicons
                name="close-circle"
                size={19}
                color={colors.textSecondary}
              />
            </Pressable>
          )}
        </View>

        {/* Filtros */}
        <View className="mb-6 flex-row gap-2">
          {FILTERS.map((item) => {
            const selected = filter === item.value;

            return (
              <Pressable
                key={item.value}
                onPress={() => setFilter(item.value)}
                className="flex-1 items-center rounded-xl border px-3 py-3"
                style={{
                  backgroundColor: selected
                    ? colors.primary
                    : colors.surface,
                  borderColor: selected
                    ? colors.primary
                    : colors.border,
                }}
              >
                <Text
                  className="text-xs font-semibold"
                  style={{
                    color: selected
                      ? '#FFFFFF'
                      : colors.textSecondary,
                  }}
                >
                  {item.label}
                </Text>
              </Pressable>
            );
          })}
        </View>

        {/* Listagem */}
        <View className="rounded-2xl border border-appBorder bg-appSurface p-5">
          <View className="mb-3 flex-row items-center justify-between">
            <Text className="text-base font-bold text-textPrimary">
              Suas categorias
            </Text>

            {!loading && !error && (
              <Text className="text-xs text-textSecondary">
                {filteredCategories.length} categorias
              </Text>
            )}
          </View>

          {loading ? (
            <View className="items-center py-10">
              <ActivityIndicator
                size="small"
                color={colors.primary}
              />

              <Text className="mt-3 text-sm text-textSecondary">
                Carregando categorias...
              </Text>
            </View>
          ) : error ? (
            <View className="items-center py-8">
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
          ) : filteredCategories.length === 0 ? (
            <View className="items-center py-10">
              <Ionicons
                name="folder-open-outline"
                size={32}
                color={colors.textSecondary}
              />

              <Text className="mt-3 text-center text-sm text-textSecondary">
                Nenhuma categoria encontrada.
              </Text>
            </View>
          ) : (
            filteredCategories.map((category, index) => (
              <React.Fragment key={category.id}>
                {index > 0 && (
                  <View className="h-px bg-appBorder" />
                )}

                <CategoryItem category={category} />
              </React.Fragment>
            ))
          )}
        </View>

        {/* Informação */}
        <View className="mt-5 flex-row items-start px-2">
          <Ionicons
            name="information-circle-outline"
            size={18}
            color={colors.textSecondary}
          />

          <Text className="ml-2 flex-1 text-xs leading-5 text-textSecondary">
            Categorias do sistema são disponibilizadas
            automaticamente. Você também pode criar
            categorias para organizar suas movimentações.
          </Text>
        </View>
      </ScreenContainer>
    </View>
  );
}
