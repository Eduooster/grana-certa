import { Pressable, View,Text } from "react-native";
import { styles } from "../styles/transaction.styles";

interface TransactionChoiceProps {
  label: string;
  selected: boolean;
  onPress: () => void;
}

export function TransactionChoice({
  label,
  selected,
  onPress,
}: TransactionChoiceProps) {
  return (
    <Pressable
      onPress={onPress}
      style={[
        styles.choice,
        selected && styles.choiceSelected,
      ]}
    >
      <View style={styles.radio}>
        {selected && (
          <View style={styles.radioSelected} />
        )}
      </View>

      <Text
        style={[
          styles.choiceLabel,
          selected && styles.choiceLabelSelected,
        ]}
      >
        {label}
      </Text>
    </Pressable>
  );
}
