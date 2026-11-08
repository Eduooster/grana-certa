
import { ScreenContainer } from '@/components/layouts/ScreenContainer';
import { colors } from '@/constants/colors';
import { Feather } from '@expo/vector-icons';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { useState } from 'react';
import {
  ActivityIndicator,
  Alert,

  StyleSheet,
  
  TextInput,

} from 'react-native';

type TransactionType = 'expense' | 'income' | 'transfer';
type PaymentMethod = 'cash' | 'installments';



import { View, Text, Pressable } from 'react-native';
import { TransactionForm } from './components/TransactionForm';
import { TransactionTypeSelector } from './components/TransactionTypeSelector';
import { useTransactionForm } from './hooks/useTransactionForm';
import { styles } from './styles/transaction.styles';
import { TransactionFormType } from './type/transaction-form.types';
import { useTransactionOptions } from './hooks/useTransactionOptions';


export default function TransactionScreen() {
  const router = useRouter();
  const { type } = useLocalSearchParams<{ type?: string }>();

  const initialType: TransactionFormType =
    type === 'income' || type === 'transfer'
      ? type
      : 'expense';

  const form = useTransactionForm(initialType);

 const { accounts, categories, isLoading, error } = useTransactionOptions();

  const availableCategories = categories.filter(category => {
  if (form.selectedType === 'income') {
    return category.type === 'INCOME';
  }

  if (form.selectedType === 'expense') {
    return category.type === 'EXPENSE';
  }

  return false;
});

  return (
    <ScreenContainer>
      <View style={styles.screen}>
        {/* Header */}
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
            MOVIMENTAÇÕES
          </Text>

          <Text style={styles.title}>
            Nova movimentação
          </Text>

          <Text style={styles.subtitle}>
            Registre e organize seu dinheiro.
          </Text>
        </View>

     
        <TransactionTypeSelector
          selectedType={form.selectedType}
          onChange={form.changeType}
        />

        
            <TransactionForm
      form={form}
      accounts={accounts}
      categories={availableCategories}
      />

       
        <Pressable
          style={styles.saveButton}
          onPress={form.handleSave}
        >
          <Text style={styles.saveButtonText}>
            Salvar movimentação
          </Text>
        </Pressable>
      </View>
    </ScreenContainer>
  );
}