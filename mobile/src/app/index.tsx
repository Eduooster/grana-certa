import { Redirect } from 'expo-router';
import { useAuth } from '@/features/auth/hooks/useAuth';



export default function Index() {
  const { isAuthenticated, isLoading } = useAuth();

  if (isLoading) {
    return null;
  }

  return (
    <Redirect
      href={isAuthenticated ? '/(tabs)' : '/(auth)/login'}
    />
  );
}