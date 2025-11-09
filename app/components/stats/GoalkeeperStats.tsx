import {
  GoalkeeperSavesPerShotResult,
  GoalkeeperSavesPerShotZone,
  ShotResult,
} from "@/api/types";
import tw from "twrnc";
import HandballFieldSVG, { SVGZone } from "../shared/handballFieldSVG";
import { View, Dimensions } from "react-native";
import { ThemedCard } from "../shared/ThemedCard";
import { ThemedText } from "../shared/ThemedText";

interface GoalkeeperStatsProps {
  shotZoneStats: GoalkeeperSavesPerShotZone[];
  shotResultStats: GoalkeeperSavesPerShotResult[];
}

type AllStats = Record<SVGZone | ShotResult, string>;

export const GoalkeeperStats: React.FC<GoalkeeperStatsProps> = ({
  shotZoneStats,
  shotResultStats,
}) => {
  const shotResultStatsWithoutOutsides = shotResultStats.filter(
    (s) => s.shotResult !== "CLANK" && s.shotResult !== "OUTSIDE",
  );
  const allStats: AllStats = shotResultStatsWithoutOutsides.reduce((acc, z) => {
    acc[z.shotResult] = `${z.saves} / ${z.saves + z.goalsAllowed}`;
    return acc;
  }, {} as AllStats);
  shotZoneStats.reduce((acc, z) => {
    acc[z.shotZone] = `${z.saves} / ${z.saves + z.goalsAllowed}`;
    return acc;
  }, allStats);

  return (
    <ThemedCard style={tw`mb-4`}>
      <ThemedText type="subtitle" style={tw`mb-4`}>
        Distribución de paradas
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
