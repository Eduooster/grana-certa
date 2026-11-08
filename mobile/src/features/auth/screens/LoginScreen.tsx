
import { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  Pressable,
  ActivityIndicator,
  StyleSheet,
} from 'react-native';
import { Link } from 'expo-router';
import axios from 'axios';
import { useAuth } from '../hooks/useAuth';



export default function LoginScreen() {
  const { login } = useAuth();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  async function handleLogin() {
    if (loading) return;
    setErrorMessage(null);

    if (!email.trim() || !password) {
      setErrorMessage('Preencha e-mail e senha.');
      return;
    }

    try {
      setLoading(true);
        console.log('[LOGIN] Iniciando autenticação');

      await login({
        email: email.trim(),
        password,
      });
       console.log('[LOGIN] Login concluído');
    } catch (error) {
      if (
        axios.isAxiosError(error) &&
        error.response?.status === 401
      ) {
        setErrorMessage('E-mail ou senha incorretos.');
      } else {
        setErrorMessage('Não foi possível entrar. Tente novamente.');
      }
    } finally {
      setLoading(false);
    }
  }

  return (
    <View style={styles.container}>
      <Text style={styles.brand}>Grana-Certa</Text>

      <Text style={styles.title}>Bem-vindo de volta</Text>
      <Text style={styles.subtitle}>
        Entre na sua conta para continuar.
      </Text>

      <TextInput
        style={styles.input}
        placeholder="E-mail"
        placeholderTextColor="#52626B"
        value={email}
        onChangeText={setEmail}
        autoCapitalize="none"
        keyboardType="email-address"
        autoComplete="email"
      />

      <TextInput
        style={styles.input}
        placeholder="Senha"
        placeholderTextColor="#52626B"
        value={password}
        onChangeText={setPassword}
        secureTextEntry
      />

      {errorMessage && (
        <Text accessibilityRole="alert" style={{ color: '#B42318', marginBottom: 8 }}>
          {errorMessage}
        </Text>
      )}

      <Pressable
        style={[styles.button, loading && styles.disabled]}
        onPress={handleLogin}
        disabled={loading}
        accessibilityRole="button"
        accessibilityState={{ disabled: loading, busy: loading }}
        accessibilityLabel={loading ? 'Entrando' : 'Entrar'}
      >
        {loading ? (
          <View style={styles.loadingContent}>
            <ActivityIndicator color="#FFFFFF" />
            <Text style={styles.buttonText}>Entrando...</Text>
          </View>
        ) : (
          <Text style={styles.buttonText}>Entrar</Text>
        )}
      </Pressable>

      <View style={styles.footer}>
        <Text style={styles.footerText}>
          Ainda não tem uma conta?{' '}
        </Text>
        <Link href="/register" style={styles.link}>
          Criar conta
        </Link>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: 'center',
    padding: 24,
    backgroundColor: '#F1F4F6',
  },
  brand: {
    fontSize: 18,
    fontWeight: '700',
    color: '#1E3A47',
    marginBottom: 32,
  },
  title: {
    fontSize: 28,
    fontWeight: '700',
    color: '#0F171A',
  },
  subtitle: {
    fontSize: 14,
    color: '#52626B',
    marginTop: 8,
    marginBottom: 32,
  },
  input: {
    backgroundColor: '#FFFFFF',
    borderWidth: 1,
    borderColor: '#E1E6EB',
    borderRadius: 14,
    padding: 16,
    marginBottom: 14,
    fontSize: 15,
    color: '#0F171A',
  },
  button: {
    backgroundColor: '#1E3A47',
    padding: 17,
    borderRadius: 14,
    alignItems: 'center',
    marginTop: 10,
  },
  disabled: {
    opacity: 0.6,
  },
  loadingContent: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
  },
  buttonText: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: '600',
  },
  footer: {
    flexDirection: 'row',
    justifyContent: 'center',
    marginTop: 28,
  },
  footerText: {
    color: '#52626B',
    fontSize: 14,
  },
  link: {
    color: '#1E3A47',
    fontSize: 14,
    fontWeight: '700',
  },
});
