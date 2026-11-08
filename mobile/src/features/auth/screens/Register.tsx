
import { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  Pressable,
  Alert,
  StyleSheet,
} from 'react-native';
import { Link } from 'expo-router';

export default function RegisterScreen() {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');

  function handleRegister() {
    if (
      !name.trim() ||
      !email.trim() ||
      !password ||
      !confirmPassword
    ) {
      Alert.alert('Atenção', 'Preencha todos os campos.');
      return;
    }

    if (password !== confirmPassword) {
      Alert.alert('Atenção', 'As senhas não coincidem.');
      return;
    }

    Alert.alert(
      'Cadastro',
      'Integração com o backend ainda não implementada.'
    );
  }

  return (
    <View style={styles.container}>
      <Text style={styles.brand}>Grana-Certa</Text>

      <Text style={styles.title}>Criar conta</Text>
      <Text style={styles.subtitle}>
        Comece a organizar sua vida financeira.
      </Text>

      <TextInput
        style={styles.input}
        placeholder="Nome completo"
        placeholderTextColor="#52626B"
        value={name}
        onChangeText={setName}
        autoCapitalize="words"
      />

      <TextInput
        style={styles.input}
        placeholder="E-mail"
        placeholderTextColor="#52626B"
        value={email}
        onChangeText={setEmail}
        keyboardType="email-address"
        autoCapitalize="none"
      />

      <TextInput
        style={styles.input}
        placeholder="Senha"
        placeholderTextColor="#52626B"
        value={password}
        onChangeText={setPassword}
        secureTextEntry
      />

      <TextInput
        style={styles.input}
        placeholder="Confirmar senha"
        placeholderTextColor="#52626B"
        value={confirmPassword}
        onChangeText={setConfirmPassword}
        secureTextEntry
      />

      <Pressable
        style={styles.button}
        onPress={handleRegister}
      >
        <Text style={styles.buttonText}>
          Criar conta
        </Text>
      </Pressable>

      <View style={styles.footer}>
        <Text style={styles.footerText}>
          Já possui uma conta?{' '}
        </Text>
        <Link href="/login" style={styles.link}>
          Entrar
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
