
import { ScreenContainer } from '@/app/components/layouts/ScreenContainer';
import { colors } from '@/constants/colors';
import { Feather } from '@expo/vector-icons';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { useState } from 'react';
import {
  Alert,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';

type TransactionType = 'expense' | 'income' | 'transfer';
type PaymentMethod = 'cash' | 'installments';

const COLORS = {
  background: '#F4F6F0',
  card: '#FFFFFF',
  primary: '#4E5E30',
  text: '#1C2414',
  secondary: '#606856',
  border: '#E1E5D9',
  expense: '#B94A48',
  income: '#39764A',
};

const categories = [
  'Alimentação',
  'Transporte',
  'Moradia',
  'Saúde',
  'Lazer',
  'Outros',
];

const accounts = [
  'Conta principal',
  'Carteira',
  'Cartão de crédito',
];

export function TransactionScreen() {
  const router = useRouter();

  const { type } = useLocalSearchParams<{
    type?: string;
  }>();

  const initialType: TransactionType =
    type === 'transfer' || type === 'income'
      ? type
      : 'expense';

  const [selectedType, setSelectedType] =
    useState<TransactionType>(initialType);

  const [name, setName] = useState('');
  const [amount, setAmount] = useState('');
  const [date, setDate] = useState('');
  const [account, setAccount] = useState('');
  const [destinationAccount, setDestinationAccount] = useState('');
  const [category, setCategory] = useState('');
  const [paymentMethod, setPaymentMethod] =
    useState<PaymentMethod>('cash');
  const [installments, setInstallments] = useState('2');

  const isExpense = selectedType === 'expense';
  const isIncome = selectedType === 'income';
  const isTransfer = selectedType === 'transfer';

  function changeType(nextType: TransactionType) {
    setSelectedType(nextType);
    setName('');
    setAmount('');
    setDate('');
    setAccount('');
    setDestinationAccount('');
    setCategory('');
    setPaymentMethod('cash');
    setInstallments('2');
  }

  function handleSave() {
    if (!name.trim() || !amount.trim() || !date.trim()) {
      Alert.alert(
        'Campos obrigatórios',
        'Preencha o nome, o valor e a data.',
      );
      return;
    }

    const normalizedAmount = amount
      .trim()
      .replace(/\./g, '')
      .replace(',', '.');

    if (
      !Number.isFinite(Number(normalizedAmount)) ||
      Number(normalizedAmount) <= 0
    ) {
      Alert.alert(
        'Valor inválido',
        'Informe um valor maior que zero.',
      );
      return;
    }

    if (!account) {
      Alert.alert(
        'Conta obrigatória',
        'Selecione a conta da movimentação.',
      );
      return;
    }

    if (isTransfer && !destinationAccount) {
      Alert.alert(
        'Conta de destino obrigatória',
        'Selecione a conta que receberá o valor.',
      );
      return;
    }

    if (isTransfer && account === destinationAccount) {
      Alert.alert(
        'Contas inválidas',
        'A conta de origem deve ser diferente da conta de destino.',
      );
      return;
    }

    if (!isTransfer && !category) {
      Alert.alert(
        'Categoria obrigatória',
        'Selecione uma categoria.',
      );
      return;
    }

    if (
      isExpense &&
      paymentMethod === 'installments' &&
      (!Number.isInteger(Number(installments)) ||
        Number(installments) < 2)
    ) {
      Alert.alert(
        'Parcelamento inválido',
        'Informe pelo menos duas parcelas.',
      );
      return;
    }

    // TODO: converter os dados para o Command do backend
    // e executar o caso de uso correspondente.
    Alert.alert(
      'Cadastro validado',
      'O formulário está válido. A integração com a API ainda precisa ser implementada.',
    );
  }

  return (
     <ScreenContainer flowBackground >
    <View style={styles.screen}>
     
     
        <View style={styles.header}>
          <Pressable
            style={styles.backButton}
            onPress={() => router.back()}
          >
            <Feather
              name="arrow-left"
              size={22}
              color={COLORS.text}
            />
          </Pressable>

          <Text style={styles.eyebrow}>MOVIMENTAÇÕES</Text>
          <Text style={styles.title}>Nova movimentação</Text>
          <Text style={styles.subtitle}>
            Registre e organize seu dinheiro.
          </Text>
        </View>

        <View style={styles.typeSelector}>
          <TypeOption
            label="Gasto"
            icon="trending-down"
            selected={isExpense}
            color={COLORS.expense}
            onPress={() => changeType('expense')}
          />

          <TypeOption
            label="Ganho"
            icon="trending-up"
            selected={isIncome}
            color={COLORS.income}
            onPress={() => changeType('income')}
          />

          <TypeOption
            label="Transferência"
            icon="repeat"
            selected={isTransfer}
            color={COLORS.primary}
            onPress={() => changeType('transfer')}
          />
        </View>

        <View style={styles.formCard}>
          <Text style={styles.sectionTitle}>
            {isExpense
              ? 'Detalhes do gasto'
              : isIncome
                ? 'Detalhes do ganho'
                : 'Detalhes da transferência'}
          </Text>

          <Field label="Nome da movimentação">
            <TextInput
              value={name}
              onChangeText={setName}
              placeholder={
                isExpense
                  ? 'Ex.: Compras no mercado'
                  : isIncome
                    ? 'Ex.: Salário'
                    : 'Ex.: Transferência para reserva'
              }
              placeholderTextColor="#969D8E"
              style={styles.input}
              maxLength={100}
            />
          </Field>

          <Field label="Valor">
            <View style={styles.amountContainer}>
              <Text style={styles.currency}>R$</Text>
              <TextInput
                value={amount}
                onChangeText={setAmount}
                placeholder="0,00"
                placeholderTextColor="#969D8E"
                keyboardType="decimal-pad"
                style={styles.amountInput}
              />
            </View>
          </Field>

          <Field label="Data">
            <View style={styles.inputWithIcon}>
              <TextInput
                value={date}
                onChangeText={setDate}
                placeholder="DD/MM/AAAA"
                placeholderTextColor="#969D8E"
                keyboardType="numbers-and-punctuation"
                style={styles.input}
                maxLength={10}
              />

              <Feather
                name="calendar"
                size={19}
                color={COLORS.secondary}
              />
            </View>
          </Field>

          {isExpense && (
            <>
              <Field label="Forma de pagamento">
                <View style={styles.choiceRow}>
                  <Choice
                    label="À vista"
                    selected={paymentMethod === 'cash'}
                    onPress={() => setPaymentMethod('cash')}
                  />

                  <Choice
                    label="Parcelado"
                    selected={paymentMethod === 'installments'}
                    onPress={() =>
                      setPaymentMethod('installments')
                    }
                  />
                </View>
              </Field>

              {paymentMethod === 'installments' && (
                <Field label="Quantidade de parcelas">
                  <TextInput
                    value={installments}
                    onChangeText={setInstallments}
                    keyboardType="number-pad"
                    placeholder="Ex.: 6"
                    placeholderTextColor="#969D8E"
                    style={styles.input}
                  />
                </Field>
              )}
            </>
          )}

          <Field
            label={
              isTransfer
                ? 'Conta de origem'
                : isExpense
                  ? 'Pago com'
                  : 'Recebido em'
            }
          >
            <OptionList
              options={accounts}
              selected={account}
              onSelect={setAccount}
            />
          </Field>

          {isTransfer && (
            <Field label="Conta de destino">
              <OptionList
                options={accounts.filter(
                  (item) => item !== account,
                )}
                selected={destinationAccount}
                onSelect={setDestinationAccount}
              />
            </Field>
          )}

          {!isTransfer && (
            <Field label="Categoria">
              <OptionList
                options={categories}
                selected={category}
                onSelect={setCategory}
              />
            </Field>
          )}
        </View>

        <Pressable
          style={styles.saveButton}
          onPress={handleSave}
        >
          <Feather name="check" size={20} color="#FFFFFF"  />
          <Text style={styles.saveButtonText}>
            Salvar movimentação
          </Text>
        </Pressable>
      
    </View>
    </ScreenContainer>
  );}

function TypeOption({
  label,
  icon,
  selected,
  color,
  onPress,
}: {
  label: string;
  icon: React.ComponentProps<typeof Feather>['name'];
  selected: boolean;
  color: string;
  onPress: () => void;
}) {
  return (
    <Pressable
      onPress={onPress}
      style={[
        styles.typeOption,
        selected && {
          backgroundColor: `${color}12`,
          borderColor: color,
        },
      ]}
    >
      <Feather
        name={icon}
        size={19}
        color={selected ? color : COLORS.secondary}
      />

      <Text
        style={[
          styles.typeLabel,
          selected && { color, fontWeight: '700' },
        ]}
      >
        {label}
      </Text>
    </Pressable>
  );
}

function Field({
  label,
  children,
}: {
  label: string;
  children: React.ReactNode;
}) {
  return (
    <View style={styles.field}>
      <Text style={styles.fieldLabel}>{label}</Text>
      {children}
    </View>
  );
}

function Choice({
  label,
  selected,
  onPress,
}: {
  label: string;
  selected: boolean;
  onPress: () => void;
}) {
  return (
    <Pressable
      onPress={onPress}
      style={[
        styles.choice,
        selected && styles.choiceSelected,
      ]}
    >
      <View style={styles.radio}>
        {selected && <View style={styles.radioSelected} />}
      </View>

      <Text
        style={[
          styles.choiceLabel,
          selected && styles.choiceLabelSelected,
        ]}
      >
        {label}
      </Text>
    </Pressable>
  );
}

function OptionList({
  options,
  selected,
  onSelect,
}: {
  options: string[];
  selected: string;
  onSelect: (value: string) => void;
}) {
  return (
    <View style={styles.optionList}>
      {options.map((option) => {
        const active = selected === option;

        return (
          <Pressable
            key={option}
            onPress={() => onSelect(option)}
            style={[
              styles.optionChip,
              active && styles.optionChipSelected,
            ]}
          >
            <Text
              style={[
                styles.optionChipText,
                active && styles.optionChipTextSelected,
              ]}
            >
              {option}
            </Text>

            {active && (
              <Feather
                name="check"
                size={14}
                color={COLORS.primary}
              />
            )}
          </Pressable>
        );
      })}
    </View>
  );
}


const styles = StyleSheet.create({
  screen: {
    flex: 1,
    backgroundColor: colors.background,
  },
  scrollContent: {
    paddingHorizontal: 20,
    paddingTop: 24,
    paddingBottom: 40,
  },
  header: {
    marginBottom: 24,
  },
  backButton: {
    width: 42,
    height: 42,
    borderRadius: 14,
    backgroundColor: colors.surface,
    borderWidth: 1,
    borderColor: colors.border,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 20,
  },
  eyebrow: {
    fontSize: 11,
    fontWeight: '700',
    letterSpacing: 1.5,
    color: colors.primary,
    marginBottom: 8,
  },
  title: {
    fontSize: 27,
    fontWeight: '700',
    color: colors.text,
  },
  subtitle: {
    fontSize: 14,
    color: colors.textSecondary,
    marginTop: 6,
  },
  typeSelector: {
    flexDirection: 'row',
    gap: 8,
    marginBottom: 20,
  },
  typeOption: {
    flex: 1,
    minHeight: 76,
    paddingVertical: 12,
    paddingHorizontal: 4,
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 16,
    backgroundColor: colors.surface,
    alignItems: 'center',
    justifyContent: 'center',
    gap: 7,
  },
  typeLabel: {
    fontSize: 11,
    color: colors.textSecondary,
    fontWeight: '600',
    textAlign: 'center',
  },
  formCard: {
    padding: 18,
    backgroundColor: colors.surface,
    borderRadius: 22,
    borderWidth: 1,
    borderColor: colors.border,
  },
  sectionTitle: {
    fontSize: 17,
    fontWeight: '700',
    color: colors.text,
    marginBottom: 22,
  },
  field: {
    marginBottom: 20,
  },
  fieldLabel: {
    fontSize: 13,
    fontWeight: '600',
    color: colors.text,
    marginBottom: 9,
  },
  input: {
    flex: 1,
    minHeight: 48,
    fontSize: 14,
    color: colors.text,
    paddingHorizontal: 14,
    paddingVertical: 12,
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 12,
    backgroundColor: colors.surface,
  },
  amountContainer: {
    minHeight: 58,
    flexDirection: 'row',
    alignItems: 'center',
    paddingHorizontal: 14,
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 12,
    backgroundColor: colors.surface,
  },
  currency: {
    fontSize: 17,
    fontWeight: '600',
    color: colors.textSecondary,
    marginRight: 10,
  },
  amountInput: {
    flex: 1,
    fontSize: 24,
    fontWeight: '700',
    color: colors.text,
    paddingVertical: 10,
  },
  inputWithIcon: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
  },
  choiceRow: {
    flexDirection: 'row',
    gap: 10,
  },
  choice: {
    flex: 1,
    minHeight: 48,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 9,
    paddingHorizontal: 12,
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 12,
    backgroundColor: colors.surface,
  },
  choiceSelected: {
    borderColor: colors.primary,
    backgroundColor: colors.background,
  },
  radio: {
    width: 17,
    height: 17,
    borderRadius: 9,
    borderWidth: 1.5,
    borderColor: colors.textSecondary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  radioSelected: {
    width: 9,
    height: 9,
    borderRadius: 5,
    backgroundColor: colors.primary,
  },
  choiceLabel: {
    fontSize: 13,
    color: colors.textSecondary,
  },
  choiceLabelSelected: {
    color: colors.primary,
    fontWeight: '600',
  },
  optionList: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
  },
  optionChip: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 5,
    paddingHorizontal: 12,
    paddingVertical: 10,
    borderRadius: 10,
    borderWidth: 1,
    borderColor: colors.border,
    backgroundColor: colors.surface,
  },
  optionChipSelected: {
    backgroundColor: colors.background,
    borderColor: colors.primary,
  },
  optionChipText: {
    fontSize: 12,
    color: colors.textSecondary,
  },
  optionChipTextSelected: {
    color: colors.primary,
    fontWeight: '600',
  },
  saveButton: {
    minHeight: 54,
    marginTop: 20,
    borderRadius: 16,
    backgroundColor: colors.primary,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 10,
  },
  saveButtonText: {
    color: colors.surface,
    fontSize: 15,
    fontWeight: '700',
  },
});
