import { Feather } from '@expo/vector-icons';
import { Pressable, StyleSheet } from 'react-native';

export function QuickActionButton({
  onPress,
}: {
  onPress: () => void;
}) {
  return (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel="Ações rápidas"
      style={styles.button}
    >
      <Feather name="plus" size={28} color="#FFFFFF" />
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: {
    width: 60,
    height: 60,
    borderRadius: 30,
    backgroundColor: '#1E3A47',
    alignItems: 'center',
    justifyContent: 'center',
    elevation: 6,
  },
});