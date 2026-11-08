import type { Ionicons } from '@expo/vector-icons';

export interface SpendingLimit {
  id: string;
  icon: keyof typeof Ionicons.glyphMap;
  title: string;
  spent: number;
  limit: number;
  percentage: number;
  progressColor: string;
}