import { colors } from '@/constants/colors';
import { Feather } from '@expo/vector-icons';
import { Text, TextInput, View } from 'react-native';

import { styles } from '../styles/transaction.styles';
import { TransactionChoice } from './TransactionChoice';
import { TransactionField } from './TransactionField';
import { TransactionOptionList } from './TransactionOptionList';
import { useTransactionForm } from '../hooks/useTransactionForm';

import type { Category } from '@/features/categories/types/category.types';
import type { FinancialAccount } from '@/features/accounts/types/financial-account.types';
import type { RecurrenceFrequency } from '@/features/recurrence/types/recurrence.types';

interface TransactionFormProps {
  form: ReturnType<typeof useTransactionForm>;
  accounts: FinancialAccount[];
  categories: Category[];
}

const RECURRENCE_FREQUENCIES: {
  label: string;
  value: RecurrenceFrequency;
}[] = [
  { label: 'Diariamente', value: 'DAILY' },
  { label: 'Semanalmente', value: 'WEEKLY' },
  { label: 'Mensalmente', value: 'MONTHLY' },
  { label: 'Anualmente', value: 'YEARLY' },
];

const RECURRENCE_INTERVAL_LABELS: Record<
  RecurrenceFrequency,
  string
> = {
  DAILY: 'dias',
  WEEKLY: 'semanas',
  MONTHLY: 'meses',
  YEARLY: 'anos',
};

export function TransactionForm({
  form,
  accounts,
  categories,
}: TransactionFormProps) {
  const {
    name,
    setName,
    amount,
    setAmount,
    date,
    setDate,
    account,
    setAccount,
    destinationAccount,
    setDestinationAccount,
    category,
    setCategory,
    paymentMethod,
    setPaymentMethod,
    installments,
    setInstallments,
    isExpense,
    isIncome,
    isTransfer,
    isRecurrence,
    isSaving,

    recurrenceFrequency,
    setRecurrenceFrequency,
    recurrenceInterval,
    setRecurrenceInterval,
    recurrenceStartDate,
    setRecurrenceStartDate,
    recurrenceEndDate,
    setRecurrenceEndDate,
  } = form;

  const sectionTitle = isRecurrence
    ? isIncome
      ? 'Detalhes da receita recorrente'
      : 'Detalhes da despesa recorrente'
    : isExpense
      ? 'Detalhes do gasto'
      : isIncome
        ? 'Detalhes do ganho'
        : 'Detalhes da transferência';

  // Recorrências independentes não aceitam contas CREDIT.
  // Transferências também são restritas a BANK/WALLET.
  const availableAccounts = accounts.filter((item) => {
    if (isTransfer || isRecurrence) {
      return item.type === 'BANK' || item.type === 'WALLET';
    }

    return true;
  });

  const accountOptions = availableAccounts.map((item) => ({
    label: item.name,
    value: item.id,
  }));

  const destinationAccountOptions = accountOptions.filter(
    (option) => option.value !== account
  );

  const categoryOptions = categories
    .filter(
      (item) =>
        item.type === (isIncome ? 'INCOME' : 'EXPENSE')
    )
    .map((item) => ({
      label: item.name,
      value: item.id,
    }));

  const intervalUnit =
    RECURRENCE_INTERVAL_LABELS[recurrenceFrequency];

  return (
    <View style={styles.formCard}>
      <Text style={styles.sectionTitle}>
        {sectionTitle}
      </Text>

      {/* Nome / descrição */}
      {!isTransfer && (
        <TransactionField
          label={
            isRecurrence
              ? 'Nome da recorrência'
              : 'Nome da movimentação'
          }
        >
          <TextInput
            value={name}
            onChangeText={setName}
            editable={!isSaving}
            placeholder={
              isRecurrence
                ? isIncome
                  ? 'Ex.: Salário mensal'
                  : 'Ex.: Assinatura de streaming'
                : isExpense
                  ? 'Ex.: Compras no mercado'
                  : 'Ex.: Salário'
            }
            placeholderTextColor="#969D8E"
            style={styles.input}
            maxLength={100}
          />
        </TransactionField>
      )}

      {/* Valor */}
      <TransactionField
        label={
          isRecurrence
            ? 'Valor por ocorrência'
            : 'Valor'
        }
      >
        <View style={styles.amountContainer}>
          <Text style={styles.currency}>
            R$
          </Text>

          <TextInput
            value={amount}
            onChangeText={setAmount}
            editable={!isSaving}
            placeholder="0,00"
            placeholderTextColor="#969D8E"
            keyboardType="decimal-pad"
            style={styles.amountInput}
          />
        </View>
      </TransactionField>

      {/* Data da movimentação comum */}
      {!isTransfer && !isRecurrence && (
        <TransactionField label="Data">
          <View style={styles.inputWithIcon}>
            <TextInput
              value={date}
              onChangeText={setDate}
              editable={!isSaving}
              placeholder="DD/MM/AAAA"
              placeholderTextColor="#969D8E"
              keyboardType="numbers-and-punctuation"
              style={styles.input}
              maxLength={10}
            />

            <Feather
              name="calendar"
              size={19}
              color={colors.textSecondary}
            />
          </View>
        </TransactionField>
      )}

      {/* Forma de pagamento: somente despesas comuns */}
      {isExpense && !isRecurrence && (
        <>
          <TransactionField label="Forma de pagamento">
            <View style={styles.choiceRow}>
              <TransactionChoice
                label="À vista"
                selected={paymentMethod === 'cash'}
                onPress={() => {
                  if (!isSaving) {
                    setPaymentMethod('cash');
                  }
                }}
              />

              <TransactionChoice
                label="Parcelado"
                selected={paymentMethod === 'installments'}
                onPress={() => {
                  if (!isSaving) {
                    setPaymentMethod('installments');
                  }
                }}
              />
            </View>
          </TransactionField>

          {paymentMethod === 'installments' && (
            <TransactionField label="Quantidade de parcelas">
              <TextInput
                value={installments}
                onChangeText={setInstallments}
                editable={!isSaving}
                keyboardType="number-pad"
                placeholder="Ex.: 6"
                placeholderTextColor="#969D8E"
                style={styles.input}
              />
            </TransactionField>
          )}
        </>
      )}

      {/* Conta */}
      <TransactionField
        label={
          isTransfer
            ? 'Conta de origem'
            : isRecurrence
              ? 'Conta da recorrência'
              : isExpense
                ? 'Pago com'
                : 'Recebido em'
        }
      >
        <TransactionOptionList
          options={accountOptions}
          selected={account}
          onSelect={(value) => {
            if (!isSaving) {
              setAccount(value);
            }
          }}
        />
      </TransactionField>

      {/* Conta de destino */}
      {isTransfer && !isRecurrence && (
        <TransactionField label="Conta de destino">
          <TransactionOptionList
            options={destinationAccountOptions}
            selected={destinationAccount}
            onSelect={(value) => {
              if (!isSaving) {
                setDestinationAccount(value);
              }
            }}
          />
        </TransactionField>
      )}

      {/* Categoria */}
      {!isTransfer && (
        <TransactionField
          label={
            isRecurrence
              ? 'Categoria (opcional)'
              : 'Categoria'
          }
        >
          <TransactionOptionList
            options={categoryOptions}
            selected={category}
            onSelect={(value) => {
              if (!isSaving) {
                setCategory(value);
              }
            }}
          />
        </TransactionField>
      )}

      {/* Configuração de recorrência */}
      {isRecurrence && (
        <>
          <View style={{ marginTop: 20, marginBottom: 12 }}>
            <Text style={styles.sectionTitle}>
              Repetição
            </Text>

            <Text
              style={{
                color: colors.textSecondary,
                fontSize: 13,
                marginTop: 4,
              }}
            >
              Defina quando e com que frequência a
              movimentação será gerada.
            </Text>
          </View>

          {/* Frequência */}
          <TransactionField label="Frequência">
            <TransactionOptionList
              options={RECURRENCE_FREQUENCIES}
              selected={recurrenceFrequency}
              onSelect={(value) => {
                if (!isSaving) {
                  setRecurrenceFrequency(
                    value as RecurrenceFrequency
                  );
                }
              }}
            />
          </TransactionField>

          {/* Intervalo */}
          <TransactionField label="Repetir a cada">
            <View style={styles.inputWithIcon}>
              <TextInput
                value={recurrenceInterval}
                onChangeText={setRecurrenceInterval}
                editable={!isSaving}
                keyboardType="number-pad"
                placeholder="1"
                placeholderTextColor="#969D8E"
                style={styles.input}
                maxLength={3}
              />

              <Text
                style={{
                  color: colors.textSecondary,
                  fontSize: 14,
                }}
              >
                {intervalUnit}
              </Text>
            </View>
          </TransactionField>

          {/* Data de início */}
          <TransactionField label="Data de início">
            <View style={styles.inputWithIcon}>
              <TextInput
                value={recurrenceStartDate}
                onChangeText={setRecurrenceStartDate}
                editable={!isSaving}
                placeholder="DD/MM/AAAA"
                placeholderTextColor="#969D8E"
                keyboardType="numbers-and-punctuation"
                style={styles.input}
                maxLength={10}
              />

              <Feather
                name="calendar"
                size={19}
                color={colors.textSecondary}
              />
            </View>
          </TransactionField>

          {/* Data de término */}
          <TransactionField label="Data de término (opcional)">
            <View style={styles.inputWithIcon}>
              <TextInput
                value={recurrenceEndDate}
                onChangeText={setRecurrenceEndDate}
                editable={!isSaving}
                placeholder="DD/MM/AAAA"
                placeholderTextColor="#969D8E"
                keyboardType="numbers-and-punctuation"
                style={styles.input}
                maxLength={10}
              />

              <Feather
                name="calendar"
                size={19}
                color={colors.textSecondary}
              />
            </View>

            <Text
              style={{
                color: colors.textSecondary,
                fontSize: 12,
                marginTop: 8,
              }}
            >
              Deixe em branco para repetir sem uma data
              de término definida.
            </Text>
          </TransactionField>

          {/* Informação sobre processamento */}
          <View
            style={{
              flexDirection: 'row',
              alignItems: 'flex-start',
              marginTop: 16,
              padding: 14,
              borderRadius: 12,
              backgroundColor: colors.background,
              gap: 10,
            }}
          >
            <Feather
              name="info"
              size={18}
              color={colors.primary}
            />

            <Text
              style={{
                color: colors.textSecondary,
                fontSize: 12,
                lineHeight: 18,
                flex: 1,
              }}
            >
              A recorrência será programada. As
              movimentações futuras serão geradas como
              pendentes e não alterarão seu saldo até
              serem confirmadas.
            </Text>
          </View>
        </>
      )}
    </View>
  );
}