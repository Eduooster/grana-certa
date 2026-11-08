import { ScreenContainer } from "@/components/layouts/ScreenContainer";
import { useRouter } from "expo-router";
import { View, Pressable, Text, Alert } from "react-native";

import { colors } from "@/constants/colors";
import { EvilIcons, Feather, Ionicons } from "@expo/vector-icons";
import { useAuth } from "@/features/auth/hooks/useAuth";
import { ScreenHeader } from "@/components/ScreenHeader";



const cardShadow = {
  shadowColor: "#000",
  shadowOffset: { width: 0, height: 4 },
  shadowOpacity: 0.05,
  shadowRadius: 12,
  elevation: 2,
};

export default function ProfileScreen() {
  const router = useRouter();
  const { logout } = useAuth();

async function handleLogout() {
  try {
    await logout();
  } catch (error) {
    Alert.alert(
      'Erro',
      'Não foi possível encerrar a sessão.'
    );
  }
}

  return (
    <ScreenContainer>
       <ScreenHeader title="Perfil" />

      <View 
        className="mb-6 flex-row items-center rounded-[24px] p-5 bg-appSurface"
        style={cardShadow}
      >
        <View 
          className="mr-4 h-16 w-16 items-center justify-center rounded-full"
          style={{ backgroundColor: colors.primary }}
        >
          <Text className="text-xl font-bold text-white">ED</Text>
        </View>
        <View className="flex-1">
          <Text className="text-lg font-bold" style={{ color: colors.text }}>
            Eduardo
          </Text>
          <Text className="text-xs font-medium text-textSecondary">
            eduardo@granacerta.com
          </Text>
        </View>
        <Pressable hitSlop={12}>
          <Feather name="edit-2" size={18} color={colors.primary} />
        </Pressable>
      </View>

      <View className="mb-6">
        <Text className="mb-3 text-xs font-bold uppercase tracking-wider text-textSecondary">
          Gerenciamento
        </Text>
        <View className="overflow-hidden rounded-[24px] bg-appSurface" style={cardShadow}>
          <Pressable
            onPress={() => router.push("/accounts")}
            className="flex-row items-center justify-between p-4 border-b border-appBorder"
          >
            <View className="flex-row items-center gap-3">
              <View className="h-10 w-10 items-center justify-center rounded-xl bg-appBackground">
                <Feather name="link" size={18} color={colors.primary} />
              </View>
              <Text className="text-sm font-bold text-textPrimary">Contas e Open Finance</Text>
            </View>
            <Feather name="chevron-right" size={18} color={colors.textSecondary} />
          </Pressable>

          <Pressable className="flex-row items-center justify-between p-4">
            <View className="flex-row items-center gap-3">
              <View className="h-10 w-10 items-center justify-center rounded-xl bg-appBackground">
                <Feather name="shield" size={18} color={colors.primary} />
              </View>
              <Text className="text-sm font-bold text-textPrimary">Segurança e Senha</Text>
            </View>
            <Feather name="chevron-right" size={18} color={colors.textSecondary} />
          </Pressable>

          <Pressable
            onPress={() => router.push("/categories")}
            className="flex-row items-center justify-between p-4 border-b border-appBorder"
          >
            <View className="flex-row items-center gap-3">
              <View className="h-10 w-10 items-center justify-center rounded-xl bg-appBackground">
                <Ionicons name="pricetag-outline" size={18} color={colors.primary} />
              </View>
              <Text className="text-sm font-bold text-textPrimary">Categorias</Text>
            </View>
            <Feather name="chevron-right" size={18} color={colors.textSecondary} />
          </Pressable>
        </View>
      </View>

      <View className="mb-8">
        <Text className="mb-3 text-xs font-bold uppercase tracking-wider text-textSecondary">
          Preferências
        </Text>
        <View className="overflow-hidden rounded-[24px] bg-appSurface" style={cardShadow}>
          <Pressable className="flex-row items-center justify-between p-4 border-b border-appBorder">
            <View className="flex-row items-center gap-3">
              <View className="h-10 w-10 items-center justify-center rounded-xl bg-appBackground">
                <Feather name="bell" size={18} color={colors.textSecondary} />
              </View>
              <Text className="text-sm font-bold text-textPrimary">Notificações</Text>
            </View>
            <Feather name="chevron-right" size={18} color={colors.textSecondary} />
          </Pressable>

          <Pressable className="flex-row items-center justify-between p-4">
            <View className="flex-row items-center gap-3">
              <View className="h-10 w-10 items-center justify-center rounded-xl bg-appBackground">
                <Feather name="help-circle" size={18} color={colors.textSecondary} />
              </View>
              <Text className="text-sm font-bold text-textPrimary">Ajuda e Suporte</Text>
            </View>
            <Feather name="chevron-right" size={18} color={colors.textSecondary} />
          </Pressable>
        </View>
      </View>

      <View className="mb-10">
        <Pressable 
          className="flex-row items-center justify-center rounded-[20px] p-4 bg-appBackground"
        >
          <Feather name="log-out" size={18} color={colors.danger} />
          <Pressable
  onPress={handleLogout}
  className="flex-row items-center py-4"
>
  <Text
    className="ml-2 text-sm font-bold"
    style={{ color: colors.danger }}
  >
    Encerrar sessão
  </Text>
</Pressable>
        </Pressable>
      </View>
    </ScreenContainer>
  );
}
