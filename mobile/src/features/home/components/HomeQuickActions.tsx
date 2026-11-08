
import { Feather } from '@expo/vector-icons';
import { BlurView } from 'expo-blur';
import { useState } from 'react';
import {
  Pressable,
  StyleSheet,
  Text,
  View,
} from 'react-native';

import { QuickActionButton } from './QuickActionButton';
import { useRouter } from 'expo-router';

type TransactionType = 'transfer' | 'income' | 'expense';

export function HomeQuickActions() {
  const [isOpen, setIsOpen] = useState(false);
  const [isTransactionOpen, setIsTransactionOpen] = useState(false);
  const router = useRouter();

  function toggleMenu() {
    setIsOpen((current) => {
      if (current) {
        setIsTransactionOpen(false);
      }

      return !current;
    });
  }

  function handleTransactionPress() {
    setIsTransactionOpen((current) => !current);
  }

  function handleOptionPress(type: TransactionType) {
    setIsOpen(false);
    setIsTransactionOpen(false);

    router.push({
      pathname: '/transaction/new',
      params: { type },
    });
  }

  function handleRecurrencePress() {
  setIsOpen(false);
  setIsTransactionOpen(false);

  router.push({
    pathname: '/transaction/new',
    params: {
      type: 'expense',
      mode: 'recurrence',
    },
  });
}

  return (
    <View pointerEvents="box-none" style={styles.container}>
      {isOpen && (
        <Pressable
          style={StyleSheet.absoluteFill}
          onPress={() => {
            setIsOpen(false);
            setIsTransactionOpen(false);
          }}
        >
          <BlurView
            intensity={25}
            tint="dark"
            style={StyleSheet.absoluteFill}
          />
          <View style={styles.overlay} />
        </Pressable>
      )}

      <View style={styles.content}>
        {isOpen && (
          <View style={styles.options}>
            {isTransactionOpen ? (
              <>
                <Pressable
                  style={styles.option}
                  onPress={() => handleOptionPress('transfer')}
                >
                  <Text style={styles.label}>Transferência</Text>
                  <Feather name="repeat" size={20} color="#1E3A47" />
                </Pressable>

                <Pressable
                  style={styles.option}
                  onPress={() => handleOptionPress('income')}
                >
                  <Text style={styles.label}>Receita</Text>
                  <Feather name="trending-up" size={20} color="#2E7D32" />
                </Pressable>

                <Pressable
                  style={styles.option}
                  onPress={() => handleOptionPress('expense')}
                >
                  <Text style={styles.label}>Despesa</Text>
                  <Feather name="trending-down" size={20} color="#C62828" />
                </Pressable>
              </>
            ) : (
              <>
                <Pressable
                  style={styles.option}
                  onPress={handleTransactionPress}
                >
                  <Text style={styles.label}>Transação</Text>
                  <Feather name="repeat" size={20} color="#1E3A47" />
                </Pressable>

                <Pressable
                style={styles.option}
                onPress={handleRecurrencePress}
              >
                <Text style={styles.label}>Recorrência</Text>
                <Feather name="repeat" size={20} color="#1E3A47" />
              </Pressable>
              </>
            )}
          </View>
        )}

        <QuickActionButton onPress={toggleMenu} />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    ...StyleSheet.absoluteFill,
    zIndex: 999,
    elevation: 10,
  },

  content: {
    position: 'absolute',
    right: 24,
    bottom: 32,
    alignItems: 'flex-end',
  },

  options: {
    alignItems: 'flex-end',
    gap: 12,
    marginBottom: 16,
  },

  subOptions: {
    alignItems: 'flex-end',
    gap: 12,
  },

  option: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'flex-end',
    gap: 10,
    paddingHorizontal: 16,
    paddingVertical: 12,
    backgroundColor: '#FFFFFF',
    borderRadius: 24,
    elevation: 3,
  },

  label: {
    fontSize: 15,
    fontWeight: '600',
    color: '#1E3A47',
  },

  overlay: {
    ...StyleSheet.absoluteFill,
    backgroundColor: 'rgba(0, 0, 0, 0.30)',
  },
});
