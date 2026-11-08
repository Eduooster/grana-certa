import { Tabs } from "expo-router";


import { colors } from "@/constants/colors";
import { Feather } from "@expo/vector-icons";

export default function TabsLayout() {
  return (
    <Tabs
      backBehavior="history"
      screenOptions={{
        headerShown: false,
        tabBarActiveTintColor: colors.primary,
      tabBarInactiveTintColor: colors.textSecondary,
        tabBarLabelStyle: {
          fontSize: 11,
          fontWeight: "500",
        },
      }}
    >
      <Tabs.Screen
        name="index"
        options={{
          title: "Início",
           tabBarIcon: ({ color, size }) => (
            <Feather name="home" size={size} color={typeof color === 'number' ? undefined : color ?? undefined} />
          ),
        }}
      />

      <Tabs.Screen
        name="planning"
        options={{
          title: "Planejar",
          tabBarIcon: ({ color, size }) => (
            <Feather name="calendar" size={size} color={typeof color === 'number' ? undefined : color ?? undefined} />
          ),
        }}
      />

      <Tabs.Screen
        name="goals"
        options={{
          title: "Metas",
          tabBarIcon: ({ color, size }) => (
            <Feather name="repeat" size={size} color={typeof color === 'number' ? undefined : color ?? undefined} />
          ),
        }}
      />

      <Tabs.Screen
        name="reports"
        options={{
          title: "Relatórios",
          tabBarIcon: ({ color, size }) => (
            <Feather name="bar-chart-2" size={size} color={typeof color === 'number' ? undefined : color ?? undefined} />
          ),
        }}
      />

      <Tabs.Screen
        name="profile"
        options={{
          title: "Perfil",
          tabBarIcon: ({ color, size }) => (
            <Feather name="user" size={size} color={typeof color === 'number' ? undefined : color ?? undefined} />
          ),
        }}
      />

      
    </Tabs>
  );
}
