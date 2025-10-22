import {View, Animated, Easing, Pressable, useColorScheme, GestureResponderEvent} from "react-native";
import tw from "twrnc";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {useEffect, useRef} from "react";
import {useUser} from "@/hooks/users.hooks";
import {useTeamMember} from "@/hooks/team-members.hooks";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import {IconSymbol} from "@/components/ui/IconSymbol";


type ThemedPlayerRowProps = {
    teamId: number;
    playerId: number;
    icon?: keyof typeof MaterialIcons.glyphMap;
    iconColor?: string;
    iconBackgroundColor?: string;
    onPress?:((event: GestureResponderEvent) => void);
    disabled?: boolean;
};

export default function ThemedPlayerRow({
                                            teamId,
                                            playerId,
                                            icon,
                                            iconColor,
                                            iconBackgroundColor,
                                            onPress,
                                            disabled = false,
                                       }: ThemedPlayerRowProps) {
    const colorScheme = useColorScheme()
    const theme = Colors[colorScheme ?? "dark"];

    const SkeletonOpacityStart = 1
    const SkeletonOpacityTarget = 0.15
    const SkeletonAnimationTime = 2000
    const fadeAnim = useRef(new Animated.Value(SkeletonOpacityStart)).current; // Initial value for opacity
    const {data:teamMember, isPending:isPendingTeamMember} = useTeamMember(teamId, playerId);
    const {data:user, isPending:isPendingUser} = useUser(playerId);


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

    if(isPendingUser || isPendingTeamMember) {
        // skeleton
        return (
            <ThemedCard style={[{}, tw`mb-1 px-3 py-3`]}>
                <View style={tw`flex-row items-center justify-between`}>
                    <View style={tw`flex-row items-center`}>
                        <Animated.View style={[{ opacity: fadeAnim, backgroundColor: theme.skeletonBackground}, tw`w-8 h-8 rounded-md`]}/>
                        <Animated.View style={[{ opacity: fadeAnim, backgroundColor: theme.skeletonBackground }, tw`ml-2 w-6 h-6 rounded-lg`]}/>
                        <View style={tw`w-2`}/>
                    <Animated.View style={[{ opacity: fadeAnim, backgroundColor: theme.skeletonBackground }, tw`w-6/10 h-6 rounded-xl`]}/>
                    </View>
                        {onPress &&
                    <View>
                        <Animated.View style={[{ opacity: fadeAnim, backgroundColor: theme.skeletonBackground }, tw`w-8 h-8 rounded-md`]}/>
                    </View>}
                </View>
            </ThemedCard>
        );
    }

    const playerIcon = teamMember?.teamRole === "PLAYER"? "figure.handball.circle.fill" :"hands.and.sparkles";
    const playerIconBackground = teamMember?.teamRole === "PLAYER" ? theme.greenChipBackground : theme.blueChipBackground;

    return (
        <ThemedCard style={tw`flex-row justify-between py-3 px-2 my-1 items-center`}>
            <View style={tw`flex-row items-center`}>
                <View style={[{backgroundColor: playerIconBackground}, tw`mx-1 p-2 rounded-md`]}>
                    <IconSymbol name={playerIcon} size={16} color={theme.onPrimary} />
                </View>
                <ThemedText type={"defaultSemiBold"}> {`${teamMember?.shirtNumber} - ${user?.name}`} </ThemedText>
            </View>
            {
                onPress &&
                <Pressable
                    disabled={disabled}
                    onPress={onPress}
                    style={[
                        tw`rounded-lg mr-1`,
                        {
                            backgroundColor: iconBackgroundColor,
                            opacity: disabled? 0.3:1
                        }
                    ]}
                    >
                    <MaterialIcons name={icon} color={iconColor} size={32}/>
                </Pressable>
            }
        </ThemedCard>
    );
}