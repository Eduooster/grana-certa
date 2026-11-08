
import { View, Text, Pressable } from "react-native";
import { Feather } from "@expo/vector-icons";
import { colors } from "@/constants/colors";

type HomeHeaderProps = {
  userName: string;
  onNotificationPress?: () => void;
};

export function HomeHeader({
  userName,
  onNotificationPress,
}: HomeHeaderProps) {
  const getInitials = (name: string) => {
    const parts = name.trim().split(/\s+/).filter(Boolean);

    if (parts.length >= 2) {
      return `${parts[0][0]}${parts[1][0]}`.toUpperCase();
    }

    return name.trim().substring(0, 2).toUpperCase();
  };

  return (
    <View className="mb-6 w-full flex-row items-center justify-between">
      <View className="h-11 w-11 items-center justify-center rounded-full bg-appBorder">
        <Text className="text-base font-bold text-appPrimary">
          {getInitials(userName)}
        </Text>
      </View>

      <View className="ml-3 flex-1">
        <Text className="text-sm text-textSecondary">
          Bem-vindo de volta
        </Text>

        <Text
          className="mt-0.5 text-2xl font-bold text-textPrimary"
          numberOfLines={1}
        >
          {userName}
        </Text>
      </View>

      {onNotificationPress && (
        <Pressable
          onPress={onNotificationPress}
          className="h-11 w-11 items-center justify-center rounded-full border border-appBorder bg-appSurface"
          hitSlop={8}
          accessibilityRole="button"
          accessibilityLabel="Abrir notificações"
        >
          <Feather
            name="bell"
            size={22}
            color={colors.textSecondary}
          />
        </Pressable>
      )}
    </View>
  );
}
