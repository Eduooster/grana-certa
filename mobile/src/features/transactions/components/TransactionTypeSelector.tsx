import { colors } from "@/constants/colors";
import { Feather } from "@expo/vector-icons";

import { TRANSACTION_TYPE_COLORS } from "../constants/transaction-options";
import { TransactionFormType } from "../type/transaction-form.types";
import { styles } from "../styles/transaction.styles";

import { Pressable, Text, View } from 'react-native';

interface TransactionTypeSelectorProps {
  selectedType: TransactionFormType;
  onChange: (type: TransactionFormType) => void;
}

export function TransactionTypeSelector({
  selectedType,
  onChange,
}: TransactionTypeSelectorProps) {
  return (
    <View style={styles.typeSelector}>
      <TypeOption
        label="Gasto"
        icon="trending-down"
        selected={selectedType === 'expense'}
        color={TRANSACTION_TYPE_COLORS.expense}
        onPress={() => onChange('expense')}
      />

      <TypeOption
        label="Ganho"
        icon="trending-up"
        selected={selectedType === 'income'}
        color={TRANSACTION_TYPE_COLORS.income}
        onPress={() => onChange('income')}
      />

      <TypeOption
        label="Transferência"
        icon="repeat"
        selected={selectedType === 'transfer'}
        color={colors.primary}
        onPress={() => onChange('transfer')}
      />
    </View>
  );
}

interface TypeOptionProps {
  label: string;
  icon: React.ComponentProps<typeof Feather>['name'];
  selected: boolean;
  color: string;
  onPress: () => void;
}

function TypeOption({
  label,
  icon,
  selected,
  color,
  onPress,
}: TypeOptionProps) {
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
        color={
          selected ? color : colors.textSecondary
        }
      />

      <Text
        style={[
          styles.typeLabel,
          selected && {
            color,
            fontWeight: '700',
          },
        ]}
      >
        {label}
      </Text>
    </Pressable>
  );
}
