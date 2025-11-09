import { ShotResult, ShotResultStats, ShotZoneStats } from "@/api/types";
import tw from "twrnc";
import React from "react";
import HandballFieldSVG, { SVGZone } from "../shared/handballFieldSVG";
import { ThemedText } from "../shared/ThemedText";
import { ThemedCard } from "../shared/ThemedCard";
import { Dimensions, View } from "react-native";

interface ShotStatsProps {
  shotZoneStats: ShotZoneStats[];
  shotResultStats: ShotResultStats[];
}

type AllStats = Record<SVGZone | ShotResult, string>;

export const ShotStats: React.FC<ShotStatsProps> = ({
  shotZoneStats,
  shotResultStats,
}) => {
  const allStats: AllStats = shotResultStats.reduce(
    (acc, z) => {
      acc[z.shotResult] = `${z.goals} / ${z.goals + z.misses}`;
      return acc;
    },
    {} as AllStats,
  );
  shotZoneStats.reduce((acc, z) => {
    acc[z.shotZone] = `${z.goals} / ${z.goals + z.misses}`;
    return acc;
  }, allStats);


  return (
    <ThemedCard style={tw`mb-4`}>
      <ThemedText type="subtitle" style={tw`mb-4`}>
        Distribución de tiros
      </ThemedText>
      <View style={tw`items-center`}>
        <HandballFieldSVG
          scale={Dimensions.get("screen").width * 0.8}
          zoneStats={allStats}
          pressable={true}
        />
      </View>
    </ThemedCard>
  );
};
