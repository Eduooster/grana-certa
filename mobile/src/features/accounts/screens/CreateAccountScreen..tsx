
import { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  Pressable,
  ScrollView,
  Alert,
  ActivityIndicator,
} from 'react-native';
import { Feather } from '@expo/vector-icons';
import { router } from 'expo-router';
import Toast from 'react-native-toast-message';

import { colors } from '@/constants/colors';


import type {
  FinancialAccountType,
  CreateFinancialAccountRequest,
} from '../types/financial-account.types';
import { accountService, financialAccountService } from '../service/financial-account.service';


const accountTypes: {
  type: FinancialAccountType;
  label: string;
}[] = [
  { type: 'BANK', label: 'Conta bancária' },
  { type: 'WALLET', label: 'Carteira' },
  { type: 'CREDIT', label: 'Cartão de crédito' },
  { type: 'DEBIT', label: 'Cartão de débito' },
];

function parseMoney(value: string): number {
  return Number(
    value.trim().replace(/\./g, '').replace(',', '.')
  );
}

export function CreateAccountScreen() {
  const [name, setName] = useState('');
  const [type, setType] = useState<FinancialAccountType>('BANK');
  const [balance, setBalance] = useState('');
  const [creditLimit, setCreditLimit] = useState('');
  const [closingDay, setClosingDay] = useState('');
  const [dueDay, setDueDay] = useState('');
  const [isSaving, setIsSaving] = useState(false);

  const isCredit = type === 'CREDIT';

  async function handleSave() {
    if (isSaving) return;

    if (!name.trim()) {
      Alert.alert('Campo obrigatório', 'Informe o nome da conta.');
      return;
    }

    const parsedBalance = isCredit ? 0 : parseMoney(balance);

    if (
      !isCredit &&
      (!balance.trim() || !Number.isFinite(parsedBalance))
    ) {
      Alert.alert('Saldo inválido', 'Informe um saldo válido.');
      return;
    }

    let parsedCreditLimit: number | undefined;
    let parsedClosingDay: number | undefined;
    let parsedDueDay: number | undefined;

    if (isCredit) {
      parsedCreditLimit = parseMoney(creditLimit);
      parsedClosingDay = Number(closingDay);
      parsedDueDay = Number(dueDay);

      if (
        !creditLimit.trim() ||
        !Number.isFinite(parsedCreditLimit) ||
        parsedCreditLimit <= 0
      ) {
        Alert.alert(
          'Limite inválido',
          'Informe um limite de crédito maior que zero.'
        );
        return;
      }

      if (
        !Number.isInteger(parsedClosingDay) ||
        parsedClosingDay < 1 ||
        parsedClosingDay > 31 ||
        !closingDay.trim()
      ) {
        Alert.alert(
          'Dia inválido',
          'Informe um dia de fechamento entre 1 e 31.'
        );
        return;
      }

      if (
        !Number.isInteger(parsedDueDay) ||
        parsedDueDay < 1 ||
        parsedDueDay > 31 ||
        !dueDay.trim()
      ) {
        Alert.alert(
          'Dia inválido',
          'Informe um dia de vencimento entre 1 e 31.'
        );
        return;
      }
    }

    const request: CreateFinancialAccountRequest = {
      name: name.trim(),
      type,
      balance: parsedBalance,
      ...(isCredit
        ? {
            creditLimit: parsedCreditLimit,
            closingDay: parsedClosingDay,
            dueDay: parsedDueDay,
          }
        : {}),
    };

    try {
      setIsSaving(true);

     await financialAccountService.create(request);

      router.back();

      Toast.show({
        type: 'success',
        text1: 'Conta cadastrada',
        text2: 'Sua conta foi criada com sucesso.',
        position: 'top',
        visibilityTime: 3000,
      });
    } catch (error) {
      console.error('[Accounts] Erro ao criar conta:', error);

      Alert.alert(
        'Erro',
        'Não foi possível cadastrar a conta.'
      );
    } finally {
      setIsSaving(false);
    }
  }

  return (
    <View className="flex-1 bg-appBackground">
      <View className="flex-row items-start px-6 pt-6 pb-5">
        <Pressable
          onPress={() => router.back()}
          hitSlop={12}
          className="mr-4 mt-1"
        >
          <Feather
            name="arrow-left"
            size={22}
            color={colors.primary}
          />
        </Pressable>

        <View className="flex-1">
          <Text className="text-xs font-semibold text-appTextSecondary">
            CONTAS
          </Text>

          <Text className="mt-1 text-xl font-bold text-appText">
            Nova conta
          </Text>

          <Text className="mt-1 text-xs text-appTextSecondary">
            Cadastre uma conta para organizar suas finanças.
          </Text>
        </View>
      </View>

      <ScrollView
        className="flex-1"
        keyboardShouldPersistTaps="handled"
        contentContainerStyle={{
          paddingHorizontal: 24,
          paddingBottom: 40,
          gap: 20,
        }}
      >
        <View>
          <Text className="mb-3 text-sm font-semibold text-appText">
            Tipo de conta
          </Text>

          <View className="flex-row flex-wrap gap-2">
            {accountTypes.map((option) => {
              const selected = type === option.type;

              return (
                <Pressable
                  key={option.type}
                  onPress={() => setType(option.type)}
                  className="rounded-xl border px-4 py-3"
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
                      color: selected ? '#FFFFFF' : colors.text,
                    }}
                  >
                    {option.label}
                  </Text>
                </Pressable>
              );
            })}
          </View>
        </View>

        <View>
          <Text className="mb-2 text-sm font-semibold text-appText">
            Nome da conta
          </Text>

          <TextInput
            value={name}
            onChangeText={setName}
            placeholder="Ex.: Nubank"
            placeholderTextColor={colors.textSecondary}
            className="rounded-2xl border border-appBorder bg-appSurface px-4 py-4 text-appText"
          />
        </View>

        {!isCredit && (
          <View>
            <Text className="mb-2 text-sm font-semibold text-appText">
              Saldo inicial
            </Text>

            <TextInput
              value={balance}
              onChangeText={setBalance}
              placeholder="0,00"
              keyboardType="decimal-pad"
              placeholderTextColor={colors.textSecondary}
              className="rounded-2xl border border-appBorder bg-appSurface px-4 py-4 text-appText"
            />
          </View>
        )}

        {isCredit && (
          <>
            <View>
              <Text className="mb-2 text-sm font-semibold text-appText">
                Limite de crédito
              </Text>

              <TextInput
                value={creditLimit}
                onChangeText={setCreditLimit}
                placeholder="Ex.: 3000,00"
                keyboardType="decimal-pad"
                placeholderTextColor={colors.textSecondary}
                className="rounded-2xl border border-appBorder bg-appSurface px-4 py-4 text-appText"
              />
            </View>

            <View className="flex-row gap-3">
              <View className="flex-1">
                <Text className="mb-2 text-sm font-semibold text-appText">
                  Dia do fechamento
                </Text>

                <TextInput
                  value={closingDay}
                  onChangeText={setClosingDay}
                  placeholder="Ex.: 10"
                  keyboardType="number-pad"
                  maxLength={2}
                  placeholderTextColor={colors.textSecondary}
                  className="rounded-2xl border border-appBorder bg-appSurface px-4 py-4 text-appText"
                />
              </View>

              <View className="flex-1">
                <Text className="mb-2 text-sm font-semibold text-appText">
                  Dia do vencimento
                </Text>

                <TextInput
                  value={dueDay}
                  onChangeText={setDueDay}
                  placeholder="Ex.: 17"
                  keyboardType="number-pad"
                  maxLength={2}
                  placeholderTextColor={colors.textSecondary}
                  className="rounded-2xl border border-appBorder bg-appSurface px-4 py-4 text-appText"
                />
              </View>
            </View>
          </>
        )}

        <Pressable
          onPress={handleSave}
          disabled={isSaving}
          className="mt-4 flex-row items-center justify-center rounded-2xl py-4"
          style={{
            backgroundColor: colors.primary,
            opacity: isSaving ? 0.6 : 1,
          }}
        >
          {isSaving ? (
            <ActivityIndicator color="#FFFFFF" />
          ) : (
            <>
              <Feather
                name="check"
                size={20}
                color="#FFFFFF"
              />
              <Text className="ml-2 text-sm font-semibold text-white">
                Salvar conta
              </Text>
            </>
          )}
        </Pressable>
      </ScrollView>
    </View>
  );
}
