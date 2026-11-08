import { colors } from '@/constants/colors';
import { Feather } from '@expo/vector-icons';
import { Pressable, Text, View } from 'react-native';
import { styles } from '../styles/transaction.styles';

export interface TransactionOption {
  label: string;
  value: string;
}

interface TransactionOptionListProps {
  options: TransactionOption[];
  selected: string;
  onSelect: (value: string) => void;
}

export function TransactionOptionList({
  options,
  selected,
  onSelect,
}: TransactionOptionListProps) {
  return (
    <View style={styles.optionList}>
      {options.map((option) => {
        const active = selected === option.value;

        return (
          <Pressable
            key={option.value}
            onPress={() => onSelect(option.value)}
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
              {option.label}
            </Text>

            {active && (
              <Feather
                name="check"
                size={14}
                color={colors.primary}
              />
            )}
          </Pressable>
        );
      })}
    </View>
  );
}