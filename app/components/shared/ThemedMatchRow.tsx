import {
    View,
    Animated,
    Easing,
    Pressable,
    useColorScheme,
} from "react-native";
import tw from "twrnc";
import {IconSymbol} from "../ui/IconSymbol";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {useRouter} from "expo-router";
import {useDeleteMatch, useMatchPlayers} from "@/hooks/matches.hooks";
import {useUserRole} from "@/hooks/institution-members.hooks";
import {useEffect, useRef, useState} from "react";
import Toast from "react-native-toast-message";
import {useUserTeams} from "@/hooks/teams.hooks";
import {ThemedConfirmationModal} from "@/components/shared/ThemedConfirmationModal";

type ThemedMatchRowProps = {
    pressable?: boolean;
    institutionId: number;
    teamId: number;
    matchId: number;
    team: string;
    opponent: string;
    location: string;
    matchDate: Date;
    userId: number;
};

export default function ThemedMatchRow({
                                           pressable = true,
                                           institutionId,
                                           teamId,
                                           matchId,
                                           team,
                                           opponent,
                                           location,
                                           matchDate,
                                           userId,
                                       }: ThemedMatchRowProps) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const onDeleteMatchSuccess = () => {
        Toast.show({
            type: "success",
            text1: "Partido eliminado",
        });
    };

    const onDeleteMatchError = () => {
        Toast.show({
            type: "error",
            text1: "No se pudo eliminar el partido",
        });
    };

    const {mutate: deleteMatch} = useDeleteMatch(
        onDeleteMatchSuccess,
        onDeleteMatchError,
    );

    const [showDeleteModal, setShowDeleteModal] = useState(false);

    const handleDeleteMatch = () => {
        setShowDeleteModal(true);
    };

    const handleCardPress = () => {
        router.push({
            pathname: "/match/detail",
            params: {
                institutionId,
                teamId,
                matchId,
            },
        });
    };

    const handleEditPress = () => {
        router.push({
            pathname: "/match/edit",
            params: {
                institutionId,
                teamId,
                matchId,
            },
        });
    };

    const SkeletonOpacityStart = 1;
    const SkeletonOpacityTarget = 0.15;
    const SkeletonAnimationTime = 2000;
    const fadeAnim = useRef(new Animated.Value(SkeletonOpacityStart)).current; // Initial value for opacity
    const router = useRouter();
    const {role: userRole, isLoading: isPendingUserRole} = useUserRole();
    const {matchPlayers, isPending: isPendingMatchPlayers} = useMatchPlayers(
        teamId,
        matchId,
    );
    const {teams, isPending: isPendingTeams} = useUserTeams();

    const fadeIn = () => {
        const animate = () => {
            Animated.sequence([
                Animated.timing(fadeAnim, {
                    toValue: SkeletonOpacityTarget,
                    duration: SkeletonAnimationTime,
                    easing: Easing.inOut(Easing.ease),
                    useNativeDriver: true,
                }),
                Animated.timing(fadeAnim, {
                    toValue: SkeletonOpacityStart,
                    duration: SkeletonAnimationTime,
                    easing: Easing.inOut(Easing.ease),
                    useNativeDriver: true,
                }),
            ]).start(() => animate()); // recursively call itself, no reset jump
        };

        animate();
    };

    useEffect(fadeIn);

    const isInTeam = teams.map((team) => team?.id).some((id) => id === teamId);

    if (isPendingMatchPlayers || isPendingUserRole || isPendingTeams) {
        // skeleton
        return (
            <ThemedCard style={tw`mb-2`}>
                <View style={tw`flex`}>
                    <View style={tw`flex-row justify-between items-center mb-3`}>
                        {/* TITLE */}
                        <Animated.View
                            style={[
                                {
                                    opacity: fadeAnim,
                                    backgroundColor: theme.skeletonBackground,
                                },
                                tw`w-7/10 h-7 rounded-lg`,
                            ]}
                        />
                    </View>

                    <View style={tw`flex-row justify-between`}>
                        <View style={tw`flex`}>
                            {/* LOCATION */}
                            <View style={tw`flex-row items-center mb-2`}>
                                <Animated.View
                                    style={[
                                        {
                                            opacity: fadeAnim,
                                            backgroundColor: theme.skeletonBackground,
                                        },
                                        tw`w-6 h-5 rounded-lg`,
                                    ]}
                                />
                                <View style={tw`w-2`}/>
                                <Animated.View
                                    style={[
                                        {
                                            opacity: fadeAnim,
                                            backgroundColor: theme.skeletonBackground,
                                        },
                                        tw`w-1/2 h-5 rounded-lg`,
                                    ]}
                                />
                            </View>

                            {/* STATUS */}
                            <Animated.View
                                style={[
                                    {
                                        opacity: fadeAnim,
                                        backgroundColor: theme.skeletonBackground,
                                    },
                                    tw` h-7 rounded-lg`,
                                ]}
                            />
                        </View>

                        {/* DATE */}
                        <View style={tw`items-end justify-end`}>
                            <Animated.View
                                style={[
                                    {
                                        opacity: fadeAnim,
                                        backgroundColor: theme.skeletonBackground,
                                    },
                                    tw`w-16 h-5 rounded-md`,
                                ]}
                            />
                            <View style={tw`h-2`}/>
                            <Animated.View
                                style={[
                                    {
                                        opacity: fadeAnim,
                                        backgroundColor: theme.skeletonBackground,
                                    },
                                    tw`w-20 h-7 rounded-md`,
                                ]}
                            />
                        </View>
                    </View>
                </View>
            </ThemedCard>
        );
    }

    const iconSize = 20;

    const isAdmin = userRole === "ADMIN" || userRole === "CREATOR";

    const playerCount = Array.isArray(matchPlayers) ? matchPlayers.length : 0;

    let listCompleteStatusText = "LISTA INCOMPLETA";
    let listCompleteBackground = theme.redChipBackground;

    if (playerCount >= 5 && playerCount < 16) {
        listCompleteStatusText = "CONVOCADOS";
        listCompleteBackground = theme.yellowChipBackground;
    } else if (playerCount === 16) {
        listCompleteStatusText = "LISTA COMPLETA";
        listCompleteBackground = theme.greenChipBackground;
    }

    const onPlayerList =
        Array.isArray(matchPlayers) &&
        matchPlayers.some((p) => p.userId === userId);
    const playerStatusText = isInTeam
        ? onPlayerList
            ? "CONVOCADO"
            : "NO CONVOCADO"
        : "OTRO EQUIPO";
    const playerBackground = isInTeam
        ? onPlayerList
            ? theme.greenChipBackground
            : theme.redChipBackground
        : theme.blueChipBackground;

    const formatedMatchDate = matchDate.toLocaleDateString("es-AR", {
        day: "2-digit",
        month: "2-digit",
        year: "2-digit",
    });

    const formatedMatchTime = new Intl.DateTimeFormat("en-US", {
        hour: "2-digit",
        minute: "2-digit",
        hour12: false, // Use 24-hour format
    }).format(matchDate);

    const title = team + " vs " + opponent;

    const card = (
        <ThemedCard style={tw`mb-2`}>
            <View style={tw`flex`}>
                <View style={tw`flex-row justify-between`}>
                    <ThemedText type={"subtitle"}>{title}</ThemedText>
                    {pressable && isAdmin && (
                        <View style={tw`flex-row`}>
                            <Pressable onPress={() => handleEditPress()}>
                                <IconSymbol name={"pencil"} color={theme.primary} size={24}/>
                            </Pressable>
                            <View style={tw`px-1`}/>
                            <Pressable onPress={() => handleDeleteMatch()}>
                                <IconSymbol name={"trash"} color={theme.delete} size={24}/>
                            </Pressable>
                        </View>
                    )}
                </View>
                <View style={tw`flex-row justify-between`}>
                    <View style={tw`flex`}>
                        <View style={[tw`flex-row py-2 rounded-lg items-center `]}>
                            <IconSymbol
                                name={"location"}
                                color={theme.icon}
                                size={iconSize}
                            />
                            <ThemedText type={"body_01"} style={tw`pl-2`}>
                                {location}
                            </ThemedText>
                        </View>
                        <View style={tw`flex-row`}>
                            {!isAdmin && (
                                <View
                                    style={[
                                        {backgroundColor: playerBackground},
                                        tw`rounded-lg`,
                                    ]}
                                >
                                    <ThemedText type={"body_01"} style={tw`px-2 py-1`}>
                                        {playerStatusText}
                                    </ThemedText>
                                </View>
                            )}
                            {isAdmin && (
                                <View
                                    style={[
                                        tw`rounded-lg`,
                                        {backgroundColor: listCompleteBackground},
                                    ]}
                                >
                                    <ThemedText
                                        type={"body_01"}
                                        style={tw`px-2 py-1`}
                                    >{`${listCompleteStatusText} : ${playerCount}/16`}</ThemedText>
                                </View>
                            )}
                            <View/>
                        </View>
                    </View>
                    <View style={tw`items-end justify-end`}>
                        <ThemedText type={"body_01"}> {formatedMatchDate}</ThemedText>
                        <ThemedText type={"title"}>{formatedMatchTime}</ThemedText>
                    </View>
                </View>

                {/* Delete Confirmation Modal */}
                <ThemedConfirmationModal
                    title={"Eliminar partido"}
                    visible={showDeleteModal}
                    onRequestClose={() => setShowDeleteModal(false)}
                    onConfirm={() => {
                        deleteMatch({institutionId, teamId, matchId});
                        setShowDeleteModal(false);
                    }}
                    message={"¿Seguro que querés eliminar este partido? Esta acción no se puede deshacer."}
                    confirmText={"Eliminar"}
                    confirmVariant={"danger"}
                />
            </View>
        </ThemedCard>
    );

    if (pressable) {
        return <Pressable onPress={() => handleCardPress()}>{card}</Pressable>;
    }

    return card;
}
