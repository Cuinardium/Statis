import React from 'react';
import tw from 'twrnc';
import { ThemedText } from '@/components/shared/ThemedText';
import { ThemedCard } from '../shared/ThemedCard';

interface StatsFallbackProps {
  title: string;
  description?: string;
}

export const StatsFallback: React.FC<StatsFallbackProps> = ({ 
  title, 
  description = "No hay estadísticas disponibles todavía. Añade estadísticas registrando eventos en los partidos." 
}) => {
  return (
    <ThemedCard style={tw`mb-4 py-6 items-center`}>
      <ThemedText type={"subtitle"} style={tw`mb-3`}> 
        {title}
      </ThemedText>
      <ThemedText type={"body_02"} style={tw`text-center`}>
        {description}
      </ThemedText>
    </ThemedCard>
  );
};
