import { Stack } from 'expo-router';
import '../../global.css';
import { AuthProvider } from '@/features/auth/context/AuthContext';
import { useAuth } from '@/features/auth/hooks/useAuth';
import { View, ActivityIndicator } from 'react-native';

export default function RootLayout() {
  return (
    <AuthProvider>
      <RootNavigator />
    </AuthProvider>
  );
}

function RootNavigator() {
  const { isAuthenticated, isLoading } = useAuth();

  // Resolve the session before mounting routes or executing their redirects.
  if (isLoading) {
    return (
      <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center' }}>
        <ActivityIndicator size="large" />
      </View>
    );
  }

  return (
    <Stack screenOptions={{ headerShown: false }}>
      <Stack.Screen name="index" />
      <Stack.Protected guard={!isAuthenticated} redirectTo="/(tabs)">
        <Stack.Screen name="(auth)" />
      </Stack.Protected>
      <Stack.Protected guard={isAuthenticated} redirectTo="/(auth)/login">
        <Stack.Screen name="(tabs)" />
        <Stack.Screen name="accounts/index" />
        <Stack.Screen name="transaction/new" />
        
      </Stack.Protected>
    </Stack>
  );
}
