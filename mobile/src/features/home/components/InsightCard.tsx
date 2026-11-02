import { colors } from "@/constants/colors";
import { Feather, Ionicons } from "@expo/vector-icons";
import { Pressable, Text, View } from "react-native";


export function InsightCard() {
  return (
    <View className="mb-8">
      <View className="mb-4 flex-row items-center justify-between px-1">
          <Text className="text-[19px] font-bold tracking-tight" style={{ color: colors.text }}>
          O GranaCerta percebeu
        </Text>
        <View className="flex-row items-center gap-1.5">
          <Feather name="zap" size={15} color={colors.primary} strokeWidth={1.8} />
          <Text className="text-xs font-bold uppercase tracking-wide" style={{ color: colors.primary }}>
            Análise automática
          </Text>
        </View>
      </View>

      <Pressable 
        className="flex-row items-center rounded-[24px] border border-appBorder p-5"
        style={[{ backgroundColor: colors.surface, shadowColor: colors.primary, shadowOffset: { width: 0, height: 7 }, shadowOpacity: 0.08, shadowRadius: 18, elevation: 3 }]}
      >
        <View 
          className="mr-4 h-12 w-12 items-center justify-center rounded-full"
          style={{ backgroundColor: colors.primary }}
        >
          <Feather name="coffee" size={20} color={colors.surface} strokeWidth={1.8} />
        </View>

        <View className="flex-1">
          <Text className="mb-1.5 text-sm font-bold leading-tight" style={{ color: colors.text }}>
            Você gastou 18% menos com delivery
          </Text>
          <Text className="text-xs leading-relaxed" style={{ color: colors.textSecondary }}>
            Nesse ritmo, você pode gastar cerca de R$ 240 a menos com delivery este mês.
          </Text>
        </View>

        <View className="ml-2 pl-2">
          <Feather name="chevron-right" size={20} color={colors.textSecondary} />
        </View>
      </Pressable>
    </View>
  );
}
