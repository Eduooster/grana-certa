import { useRef, useState } from 'react';
import { Alert } from 'react-native';
import * as Crypto from 'expo-crypto';

import {
  TransactionFormType,
  PaymentMethod,
} from '../type/transaction-form.types';

import type { CreateTransactionRequest } from '../type/transaction.types';
import type { RecurrenceFrequency } from '@/features/recurrence/types/recurrence.types';

import { transactionService } from '../service/transaction.service';
import { transferService } from '@/features/transfer/services/transfer.service';
import { recurrenceService } from '@/features/recurrence/services/recurrence.service';

export type TransactionFormMode = 'transaction' | 'recurrence';

function parseTransactionDate(value: string): string | null {
  const match = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(value.trim());

  if (!match) return null;

  const [, day, month, year] = match;

  const parsedDate = new Date(
    Date.UTC(Number(year), Number(month) - 1, Number(day))
  );

  if (
    parsedDate.getUTCFullYear() !== Number(year) ||
    parsedDate.getUTCMonth() !== Number(month) - 1 ||
    parsedDate.getUTCDate() !== Number(day)
  ) {
    return null;
  }

  return `${year}-${month}-${day}`;
}

export function useTransactionForm(
  initialType: TransactionFormType = 'expense',
  onSuccess?: () => void,
  mode: TransactionFormMode = 'transaction'
) {
  const [selectedType, setSelectedType] =
    useState<TransactionFormType>(initialType);

  const [name, setNameState] = useState('');
  const [amount, setAmountState] = useState('');
  const [date, setDateState] = useState('');
  const [account, setAccountState] = useState('');
  const [destinationAccount, setDestinationAccountState] = useState('');
  const [category, setCategoryState] = useState('');

  const [paymentMethod, setPaymentMethodState] =
    useState<PaymentMethod>('cash');

  const [installments, setInstallmentsState] = useState('2');

  // Recurrence
  const [recurrenceFrequency, setRecurrenceFrequencyState] =
    useState<RecurrenceFrequency>('MONTHLY');

  const [recurrenceInterval, setRecurrenceIntervalState] =
    useState('1');

  const [recurrenceStartDate, setRecurrenceStartDateState] =
    useState('');

  const [recurrenceEndDate, setRecurrenceEndDateState] =
    useState('');

  const [isSaving, setIsSaving] = useState(false);

  const pendingSubmission = useRef(false);
  const idempotencyKeyRef = useRef<string | null>(null);

  const isExpense = selectedType === 'expense';
  const isIncome = selectedType === 'income';
  const isTransfer = selectedType === 'transfer';
  const isRecurrence = mode === 'recurrence';

  function invalidateSubmission() {
    idempotencyKeyRef.current = null;
  }

  function setName(value: string) {
    invalidateSubmission();
    setNameState(value);
  }

  function setAmount(value: string) {
    invalidateSubmission();
    setAmountState(value);
  }

  function setDate(value: string) {
    invalidateSubmission();
    setDateState(value);
  }

  function setAccount(value: string) {
    invalidateSubmission();
    setAccountState(value);
  }

  function setDestinationAccount(value: string) {
    invalidateSubmission();
    setDestinationAccountState(value);
  }

  function setCategory(value: string) {
    invalidateSubmission();
    setCategoryState(value);
  }

  function setPaymentMethod(value: PaymentMethod) {
    invalidateSubmission();
    setPaymentMethodState(value);
  }

  function setInstallments(value: string) {
    invalidateSubmission();
    setInstallmentsState(value);
  }

  function setRecurrenceFrequency(value: RecurrenceFrequency) {
    invalidateSubmission();
    setRecurrenceFrequencyState(value);
  }

  function setRecurrenceInterval(value: string) {
    invalidateSubmission();
    setRecurrenceIntervalState(value);
  }

  function setRecurrenceStartDate(value: string) {
    invalidateSubmission();
    setRecurrenceStartDateState(value);
  }

  function setRecurrenceEndDate(value: string) {
    invalidateSubmission();
    setRecurrenceEndDateState(value);
  }

  function changeType(nextType: TransactionFormType) {
    if (pendingSubmission.current) return;

    invalidateSubmission();

    setSelectedType(nextType);
    setNameState('');
    setAmountState('');
    setDateState('');
    setAccountState('');
    setDestinationAccountState('');
    setCategoryState('');
    setPaymentMethodState('cash');
    setInstallmentsState('2');

    setRecurrenceFrequencyState('MONTHLY');
    setRecurrenceIntervalState('1');
    setRecurrenceStartDateState('');
    setRecurrenceEndDateState('');
  }

  async function handleSave() {
    if (pendingSubmission.current) return;

    // 1. Validar campos obrigatórios
    if (!amount.trim() || (!isTransfer && !name.trim())) {
      Alert.alert(
        'Campos obrigatórios',
        'Preencha os campos obrigatórios.'
      );
      return;
    }

    // 2. Validar valor
    const normalizedAmount = amount
      .trim()
      .replace(/\./g, '')
      .replace(',', '.');

    const parsedAmount = Number(normalizedAmount);

    if (
      !Number.isFinite(parsedAmount) ||
      parsedAmount <= 0
    ) {
      Alert.alert(
        'Valor inválido',
        'Informe um valor maior que zero.'
      );
      return;
    }

    // 3. Validar conta
    if (!account) {
      Alert.alert(
        'Conta obrigatória',
        'Selecione uma conta.'
      );
      return;
    }

    // 4. Validar transferência
    if (isTransfer && !isRecurrence) {
      if (!destinationAccount) {
        Alert.alert(
          'Conta de destino obrigatória',
          'Selecione a conta que receberá o valor.'
        );
        return;
      }

      if (account === destinationAccount) {
        Alert.alert(
          'Contas inválidas',
          'A conta de origem deve ser diferente da conta de destino.'
        );
        return;
      }
    }

    // 5. Validar tipo de recorrência
    if (isRecurrence && isTransfer) {
      Alert.alert(
        'Operação inválida',
        'Recorrências de transferência não são suportadas.'
      );
      return;
    }

    // 6. Categoria obrigatória para transações comuns
    if (!isTransfer && !isRecurrence && !category) {
      Alert.alert(
        'Categoria obrigatória',
        'Selecione uma categoria.'
      );
      return;
    }

    // 7. Validar data da transação comum
    const transactionDate =
      !isTransfer && !isRecurrence
        ? parseTransactionDate(date)
        : null;

    if (!isTransfer && !isRecurrence && !transactionDate) {
      Alert.alert(
        'Data inválida',
        'Informe uma data válida no formato DD/MM/AAAA.'
      );
      return;
    }

    // 8. Validar recorrência
    let recurrenceStartDateParsed: string | null = null;
    let recurrenceEndDateParsed: string | null = null;
    let parsedInterval = 1;

    if (isRecurrence) {
      recurrenceStartDateParsed =
        parseTransactionDate(recurrenceStartDate);

      recurrenceEndDateParsed = recurrenceEndDate.trim()
        ? parseTransactionDate(recurrenceEndDate)
        : null;

      parsedInterval = Number(recurrenceInterval);

      if (!recurrenceStartDateParsed) {
        Alert.alert(
          'Data inválida',
          'Informe uma data de início válida.'
        );
        return;
      }

      if (
        recurrenceEndDate.trim() &&
        !recurrenceEndDateParsed
      ) {
        Alert.alert(
          'Data inválida',
          'Informe uma data de término válida.'
        );
        return;
      }

      if (
        recurrenceEndDateParsed &&
        recurrenceEndDateParsed < recurrenceStartDateParsed
      ) {
        Alert.alert(
          'Período inválido',
          'A data de término não pode ser anterior à data de início.'
        );
        return;
      }

      if (
        !Number.isInteger(parsedInterval) ||
        parsedInterval < 1
      ) {
        Alert.alert(
          'Intervalo inválido',
          'Informe um intervalo inteiro maior que zero.'
        );
        return;
      }
    }

    // 9. Validar parcelamento
    if (
      !isRecurrence &&
      isExpense &&
      paymentMethod === 'installments'
    ) {
      if (
        !Number.isInteger(Number(installments)) ||
        Number(installments) < 2
      ) {
        Alert.alert(
          'Parcelamento inválido',
          'Informe pelo menos duas parcelas.'
        );
        return;
      }

      Alert.alert(
        'Operação indisponível',
        'A integração de parcelamentos ainda não foi implementada.'
      );
      return;
    }

    // 10. Bloquear envios simultâneos
    pendingSubmission.current = true;
    setIsSaving(true);

    try {
      if (isTransfer) {
        // Transferência ainda não possui idempotência no backend.
        const response = await transferService.create({
          sourceAccountId: account,
          destinationAccountId: destinationAccount,
          amount: parsedAmount,
        });

        console.log('[TRANSFER] Criada:', response.id);

      } else if (isRecurrence) {
        if (!recurrenceStartDateParsed) {
          throw new Error('Data inicial não definida.');
        }

        const idempotencyKey =
          idempotencyKeyRef.current ?? Crypto.randomUUID();

        idempotencyKeyRef.current = idempotencyKey;

        const response = await recurrenceService.create({
          accountId: account,
          categoryId: category || null,
          type: isIncome ? 'INCOME' : 'EXPENSE',
          amount: parsedAmount,
          description: name.trim(),
          frequency: recurrenceFrequency,
          interval: parsedInterval,
          startDate: recurrenceStartDateParsed,
          endDate: recurrenceEndDateParsed,
          idempotencyKey,
        });

        console.log('[RECURRENCE] Criada:', response.id);

        idempotencyKeyRef.current = null;

      } else {
        if (!transactionDate) {
          throw new Error('Data da transação não definida.');
        }

        const idempotencyKey =
          idempotencyKeyRef.current ?? Crypto.randomUUID();

        idempotencyKeyRef.current = idempotencyKey;

        const request: CreateTransactionRequest = {
          accountId: account,
          categoryId: category,
          type: isIncome ? 'INCOME' : 'EXPENSE',
          amount: parsedAmount,
          transactionDate,
          description: name.trim(),
          idempotencyKey,
        };

        const response = await transactionService.create(request);

        console.log('[TRANSACTION] Criada:', response.id);

        idempotencyKeyRef.current = null;
      }

      onSuccess?.();

    } catch (error) {
      console.error('[TRANSACTION FORM] Erro:', error);

      Alert.alert(
        'Erro ao salvar',
        isTransfer
          ? 'Não foi possível realizar a transferência.'
          : isRecurrence
            ? 'Não foi possível cadastrar a recorrência.'
            : 'Não foi possível registrar a movimentação.'
      );

    } finally {
      pendingSubmission.current = false;
      setIsSaving(false);
    }
  }

  return {
    selectedType,
    changeType,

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

    recurrenceFrequency,
    setRecurrenceFrequency,

    recurrenceInterval,
    setRecurrenceInterval,

    recurrenceStartDate,
    setRecurrenceStartDate,

    recurrenceEndDate,
    setRecurrenceEndDate,

    isExpense,
    isIncome,
    isTransfer,
    isRecurrence,

    handleSave,
    isSaving,
  };
}