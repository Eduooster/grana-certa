import { View, Text, Pressable } from "react-native";
import { Ionicons } from "@expo/vector-icons";
import { useRouter } from "expo-router";

import { colors } from "@/constants/colors";

export function BeforeSpendDetailsHeader() {
  const router = useRouter();

  return (
    <View className="mb-6 w-full flex-row items-center justify-between">
     
      <Pressable
        onPress={() => router.back()}
        className="h-10 w-10 items-center justify-center rounded-full active:bg-appBorder"
        hitSlop={8}
      >
        <Ionicons
          name="arrow-back"
          size={22}
          color={colors.text}
        />
      </Pressable>

      
      <Text className="mx-3 flex-1 text-center text-xl font-bold text-textPrimary">
        Detalhes da simulação
      </Text>

      
      <Pressable
        onPress={() => {
          
        }}
        className="h-10 w-10 items-center justify-center rounded-full active:bg-appBorder"
        hitSlop={8}
      >
        <Ionicons
          name="notifications-outline"
          size={22}
          color={colors.primary}
        />
      </Pressable>
    </View>
  );
}