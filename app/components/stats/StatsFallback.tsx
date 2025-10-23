import React from 'react';
import { View } from 'react-native';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { IconSymbol } from '@/components/ui/IconSymbol';

interface StatsFallbackProps {
  title: string;
  description?: string;
}

export const StatsFallback: React.FC<StatsFallbackProps> = ({ 
  title, 
  description = "No hay estadísticas disponibles todavía. Añade estadísticas registrando eventos en los partidos." 
}) => {
  return (
    <View style={tw`bg-gray-800/50 border border-gray-700 rounded-lg p-6 mb-6 items-center`}>
      <IconSymbol name="chart.bar" size={32} color="#9ca3af" />
      <ThemedText type={"body_01_sm"} style={tw`text-gray-300 text-lg mt-3 text-center`}>
        {title}
      </ThemedText>
      <ThemedText type={"body_01_sm"} style={tw`text-gray-400 mt-2 text-center leading-relaxed`}>
        {description}
      </ThemedText>
    </View>
  );
};