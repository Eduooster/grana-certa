import React from 'react';
import { colors as appColors } from '@/constants/colors';
import { View, Text, StyleSheet } from 'react-native';

// Supondo que você importe as cores do seu arquivo de tema, ex:
// import { colors } from '../../constants/colors';
const colors = appColors;

interface AnalysisSummaryProps {
  status?: 'warning' | 'danger' | 'success';
  title?: string;
  description?: string;
}

export const AnalysisSummaryCard = ({
  status = 'danger',
  title = 'Gasto Não Recomendado',
  description = 'Esta compra compromete mais de 70% do seu saldo livre restante para o mês e reduz sua margem de segurança.',
}: AnalysisSummaryProps) => {
  
  // Mapeia a cor baseada no status passado (danger, warning ou success)
  const statusColor = colors[status];

  return (
    <View style={[styles.card, { borderLeftColor: statusColor }]}>
      <Text style={[styles.badge, { color: statusColor }]}>
        Análise de Impacto
      </Text>
      <Text style={styles.title}>{title}</Text>
      <Text style={styles.description}>{description}</Text>
    </View>
  );
};

const styles = StyleSheet.create({
  card: {
    backgroundColor: colors.surface,
    borderRadius: 12,
    padding: 16,
    marginBottom: 16,
    borderLeftWidth: 4,
    
  
    borderWidth: 1,
    borderColor: colors.border,
    elevation: 1, 
    shadowColor: '#000000', 
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.05,
    shadowRadius: 2,
  },
  badge: {
    fontSize: 12,
    fontWeight: 'bold',
    textTransform: 'uppercase',
    marginBottom: 6,
  },
  title: {
    color: colors.text,
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 6,
  },
  description: {
    color: colors.textSecondary,
    fontSize: 14,
    lineHeight: 20,
  },
});