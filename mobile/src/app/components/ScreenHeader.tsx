import { View, Text, Pressable } from "react-native";
import { Ionicons } from "@expo/vector-icons";

import { colors } from "@/constants/colors";

type ScreenHeaderProps = {
  title: string;
  onProfilePress?: () => void;
  onNotificationPress?: () => void;
  notificationCount?: number;
};

export function ScreenHeader({
  title,
  onProfilePress,
  onNotificationPress,
  notificationCount = 0,
}: ScreenHeaderProps) {
  return (
    <View className="mb-6 w-full flex-row items-center justify-between">
     
      <Pressable
        onPress={onProfilePress}
        className="h-11 w-11 items-center justify-center rounded-full bg-appBorder"
        hitSlop={8}
      >
        <Text className="text-base font-bold text-appPrimary">
          ED
        </Text>
      </Pressable>

     
      <Text
        className="text-xs font-semibold uppercase tracking-[1.8px] text-appPrimary"
        numberOfLines={1}
      >
        {title}
      </Text>

     
      <Pressable
        onPress={onNotificationPress}
        className="relative h-11 w-11 items-center justify-center rounded-full border border-appBorder bg-appSurface"
        hitSlop={8}
      >
        <Ionicons
          name="notifications-outline"
          size={22}
          color={colors.textSecondary}
        />

        {notificationCount > 0 && (
          <View className="absolute right-0 top-0 min-h-4 min-w-4 items-center justify-center rounded-full px-1" style={{ backgroundColor: colors.danger }}>
            <Text className="text-[10px] font-bold text-white">
              {notificationCount > 9 ? "9+" : notificationCount}
            </Text>
          </View>
        )}
      </Pressable>
    </View>
  );
}