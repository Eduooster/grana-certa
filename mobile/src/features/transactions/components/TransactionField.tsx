import { View } from "react-native";
import { styles } from "../styles/transaction.styles";
import { Pressable, Text } from 'react-native';

interface TransactionFieldProps {
  label: string;
  children: React.ReactNode;
}

export function TransactionField({
  label,
  children,
}: TransactionFieldProps) {
  return (
    <View style={styles.field}>
      <Text style={styles.fieldLabel}>
        {label}
      </Text>

      {children}
    </View>
  );
}
