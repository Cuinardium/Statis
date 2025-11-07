import { TrainingDto } from "@/api/schemas/training.schemas";
import { ThemedText } from "../shared/ThemedText";
import { Fragment } from "react";
import { ThemedView } from "../shared/ThemedView";
import tw from "twrnc";
import { View } from "react-native";
import { useColorScheme } from "react-native";
import { Colors } from "@/constants/Colors";
import { IconSymbol } from "../ui/IconSymbol";
import { useCurrentUser } from "@/hooks/users.hooks";
import getIdFromUrl from "@/utils/utils";
import { useTeam } from "@/hooks/teams.hooks";

export default function TrainingRow({ training }: { training: TrainingDto }) {

    const colours = useColorScheme();
    const themeColors = Colors[colours ?? 'light'];

    const { data: currentUser } = useCurrentUser();
    const institutionId = currentUser?.institutionUrl
        ? getIdFromUrl(currentUser.institutionUrl)
        : null;

    const trainingDate = new Date(training.date);
    const trainingWeekDay = trainingDate.toLocaleDateString('es-ES', { weekday: 'short' });
    const trainingDay = trainingDate.toLocaleDateString('es-ES', { day: '2-digit' });
    const trainingDateFormatted = trainingDate.toLocaleDateString('es-ES', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
    });

    const currentDay = new Date().getDate();
    const trainingDayNumber = trainingDate.getDate();
    return (
        <ThemedView style={tw.style('flex-row gap-8 justify-between my-2 px-4 py-4 rounded-xl', {backgroundColor: themeColors.card})}>
            <View style={tw`flex-col items-center justify-center`}>
                <ThemedText type="subtitle">{trainingWeekDay}</ThemedText>
                <View style={tw`${trainingDayNumber === currentDay ? `bg-[${themeColors.primary}]` : 'bg-transparent'} rounded-xl mt-1 p-2`}>
                    <ThemedText type="headline_03">{trainingDay}</ThemedText>
                </View>
            </View>
            <View style={tw`flex-col items-end flex-1 gap-1 h-full justify-center`}
            >
                <View style={tw`flex-row items-center gap-2`}>
                    <IconSymbol name="calendar" size={18} color={themeColors.icon} />
                    <ThemedText type="body_01">{trainingDateFormatted}</ThemedText>
                </View>
                <View style={tw`flex-row items-center gap-2`}>
                    <IconSymbol name="clock" size={18} color={themeColors.icon} />
                    <ThemedText type="headline_03">{training.time}</ThemedText>
                </View>
                <View style={tw`flex-row items-center gap-2`}>
                    <IconSymbol name="person.2.fill" size={18} color={themeColors.icon} />
                    <ThemedText type="body_01">
                        {renderTeamNames({
                            institutionId,
                            teamIds: training.teamIds ?? [],
                        })}
                    </ThemedText>
                </View>
            </View>
        </ThemedView>
    );
}

function renderTeamNames({
    institutionId,
    teamIds,
}: {
    institutionId: number | null;
    teamIds: number[];
}) {
    if (!teamIds || teamIds.length === 0) {
        return "Sin equipos asignados";
    }

    if (!institutionId) {
        return teamIds.map((teamId, index) => `Equipo ${teamId}${index < teamIds.length - 1 ? ", " : ""}`);
    }

    return teamIds.map((teamId, index) => (
        <Fragment key={teamId}>
            <TeamName institutionId={institutionId} teamId={teamId} isLast={index === teamIds.length - 1} />
        </Fragment>
    ));
}

function TeamName({
    institutionId,
    teamId,
    isLast,
}: {
    institutionId: number;
    teamId: number;
    isLast: boolean;
}) {
    const { data: team, isPending } = useTeam(institutionId, teamId);

    const name = isPending ? "Cargando..." : team?.name ?? `Equipo ${teamId}`;

    return <>{name}{isLast ? "" : ", "}</>;
}