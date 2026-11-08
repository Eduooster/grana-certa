import { colors } from '@/constants/colors';
import { Feather } from '@expo/vector-icons';
import { useRouter, useLocalSearchParams } from 'expo-router';
import {
  View,
  Pressable,
  Text,
  ActivityIndicator,
} from 'react-native';
import Toast from 'react-native-toast-message';

import { TransactionForm } from '../components/TransactionForm';
import { TransactionTypeSelector } from '../components/TransactionTypeSelector';
import {
  useTransactionForm,
  type TransactionFormMode,
} from '../hooks/useTransactionForm';
import { styles } from '../styles/transaction.styles';
import type { TransactionFormType } from '../type/transaction-form.types';
import { ScreenContainer } from '@/components/layouts/ScreenContainer';
import { useTransactionOptions } from '../hooks/useTransactionOptions';

export function TransactionScreen() {
  const router = useRouter();

  const { type, mode } = useLocalSearchParams<{
    type?: string;
    mode?: string;
  }>();

  const initialType: TransactionFormType =
    type === 'transfer' || type === 'income'
      ? type
      : 'expense';

  const formMode: TransactionFormMode =
    mode === 'recurrence'
      ? 'recurrence'
      : 'transaction';

  const isRecurrence = formMode === 'recurrence';

  const {
    accounts,
    categories,
    isLoading,
    error,
  } = useTransactionOptions();

  const form = useTransactionForm(
  initialType,
  () => {
    Toast.show({
      type: 'success',
      text1:
        formMode === 'recurrence'
          ? 'Recorrência cadastrada'
          : 'Movimentação registrada',
      text2: 'Operação salva com sucesso.',
      position: 'top',
      visibilityTime: 3000,
    });

    router.replace('/(tabs)');
  },
  formMode
);

  return (
    <ScreenContainer>
      <View style={styles.screen}>
        <View style={styles.header}>
          <Pressable
            style={styles.backButton}
            onPress={() => router.back()}
          >
            <Feather
              name="arrow-left"
              size={22}
              color={colors.text}
            />
          </Pressable>

          <Text style={styles.eyebrow}>
            {isRecurrence
              ? 'RECORRÊNCIAS'
              : 'MOVIMENTAÇÕES'}
          </Text>

          <Text style={styles.title}>
            {isRecurrence
              ? 'Nova recorrência'
              : 'Nova movimentação'}
          </Text>

          <Text style={styles.subtitle}>
            {isRecurrence
              ? 'Programe receitas e despesas recorrentes.'
              : 'Registre e organize seu dinheiro.'}
          </Text>
        </View>

        <TransactionTypeSelector
          selectedType={form.selectedType}
          onChange={(nextType) => {
            if (isRecurrence && nextType === 'transfer') {
              return;
            }

            form.changeType(nextType);
          }}
        />

        {isLoading ? (
          <ActivityIndicator
            size="large"
            color={colors.primary}
          />
        ) : error ? (
          <Text style={{ color: colors.danger }}>
            {error}
          </Text>
        ) : (
          <TransactionForm
            form={form}
            accounts={accounts}
            categories={categories}
          />
        )}

        <Pressable
          style={[
            styles.saveButton,
            (form.isSaving || isLoading || !!error) && {
              opacity: 0.6,
            },
          ]}
          onPress={form.handleSave}
          disabled={form.isSaving || isLoading || !!error}
        >
          <Text style={styles.saveButtonText}>
            {form.isSaving
              ? 'Salvando...'
              : isRecurrence
                ? 'Criar recorrência'
                : form.isTransfer
                  ? 'Confirmar transferência'
                  : 'Salvar movimentação'}
          </Text>
        </Pressable>
      </View>
    </ScreenContainer>
  );
}