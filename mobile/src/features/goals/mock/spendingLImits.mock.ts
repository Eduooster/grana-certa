import { Ionicons } from "@expo/vector-icons";
import { colors } from "@/constants/colors"; // Ajuste o import

export type SpendingLimit = {
  id: string;
  icon: keyof typeof Ionicons.glyphMap;
  title: string;
  spent: number;
  limit: number;
  percentage: number;
  progressColor: string;
};

export const mockSpendingLimits: SpendingLimit[] = [
  {
    id: "1",
    icon: "restaurant-outline",
    title: "Alimentação",
    spent: 120,
    limit: 400,
    percentage: 30,
    progressColor: colors.primary,
  },
  {
    id: "2",
    icon: "game-controller-outline",
    title: "Lazer",
    spent: 280,
    limit: 300,
    percentage: 93.33,
    progressColor: colors.warning,
  },
  {
    id: "3",
    icon: "car-outline",
    title: "Transporte",
    spent: 350,
    limit: 300,
    percentage: 116.67,
    progressColor: colors.danger,
  },
  {
    id: "4",
    icon: "cart-outline",
    title: "Compras",
    spent: 180,
    limit: 300,
    percentage: 60,
    progressColor: colors.primary,
  },
  {
    id: "5",
    icon: "medkit-outline",
    title: "Saúde",
    spent: 120,
    limit: 300,
    percentage: 40,
    progressColor: colors.primary,
  },
  {
    id: "6",
    icon: "school-outline",
    title: "Educação",
    spent: 200,
    limit: 500,
    percentage: 40,
    progressColor: colors.primary,
  },
];