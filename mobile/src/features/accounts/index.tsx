
import { useCallback, useState } from 'react';
import { useFocusEffect, router } from 'expo-router';
import { ActivityIndicator, Alert, View } from 'react-native';


import { accountService } from './service/financial-account.service';
import { FinancialAccount } from './types/financial-account.types';
import { AccountsScreen } from './AccountsScreen';

export default function AccountsPage() {
  const [accounts, setAccounts] = useState<FinancialAccount[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useFocusEffect(
    useCallback(() => {
      let active = true;

      async function loadAccounts() {
        try {
          setIsLoading(true);

          const data = await accountService.getAll();

          if (active) {
            setAccounts(data);
          }
        } catch (error) {
          console.error('[Accounts] Erro ao carregar:', error);

          if (active) {
            Alert.alert(
              'Erro',
              'Não foi possível carregar suas contas.'
            );
          }
        } finally {
          if (active) {
            setIsLoading(false);
          }
        }
      }

      loadAccounts();

      return () => {
        active = false;
      };
    }, [])
  );

  function handleSelectAccount(account: FinancialAccount) {
    console.log('Conta selecionada:', account.id);
  }

  function handleAddAccount() {
    router.push('/accounts/create');
  }

  if (isLoading) {
    return (
      <View
        style={{
          flex: 1,
          justifyContent: 'center',
          alignItems: 'center',
        }}
      >
        <ActivityIndicator size="large" color="#1E3A47" />
      </View>
    );
  }

  return (
    <AccountsScreen
      accounts={accounts}
      onBack={() => router.replace('/(tabs)')}
      onAddAccount={handleAddAccount}
      onSelectAccount={handleSelectAccount}
    />
  );
}
