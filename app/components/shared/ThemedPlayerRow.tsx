import {View, Animated, Easing, Pressable, useColorScheme, GestureResponderEvent} from "react-native";
import tw from "twrnc";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {useEffect, useRef} from "react";
import {useUser} from "@/hooks/users.hooks";
import {useTeamMember} from "@/hooks/team-members.hooks";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";


type ThemedPlayerRowProps = {
    teamId: number;
    playerId: number;
    icon?: keyof typeof MaterialIcons.glyphMap;
    iconColor?: string;
    iconBackgroundColor?: string;
    onPress?:((event: GestureResponderEvent) => void);
    disabled?: boolean;
    skeleton?: boolean;
};

export default function ThemedPlayerRow({
                                            teamId,
                                            playerId,
                                            icon,
                                            iconColor,
                                            iconBackgroundColor,
                                            onPress,
                                            disabled = false,
    skeleton = false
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

    if(skeleton || isPendingUser || isPendingTeamMember) {
        // skeleton
        return (
            <ThemedCard style={tw`mb-1 p-1`}>
                <View style={tw`flex my-2 ml-1`}>
                    <Animated.View style={[{ opacity: fadeAnim, backgroundColor: theme.skeletonBackground }, tw`w-7/10 h-3 p-1 rounded-lg`]}/>
                    <View style={tw`h-3`}/>
                    <Animated.View style={[{ opacity: fadeAnim, backgroundColor: theme.skeletonBackground }, tw`w-7/10 h-3 p-1 rounded-lg`]}/>
                </View>
            </ThemedCard>
        );
    }

    return (
        <View style={[{backgroundColor: theme.skeletonBackground},tw`flex-row justify-between rounded-lg p-1 my-1 items-center`]}>
            <ThemedText type={"defaultSemiBold"}> {`${user?.name} \n ${teamMember?.shirtNumber} | ${teamMember?.teamRole} | ${(new Date(user?.birthDate!)).getFullYear()}`} </ThemedText>
            {
                onPress &&
                <Pressable
                    disabled={disabled}
                    onPress={onPress}
                    style={[
                        tw`rounded-lg mr-2`,
                        {backgroundColor: disabled ? theme.inputBackground : iconBackgroundColor}
                    ]}
                    >
                    <MaterialIcons name={icon} color={disabled ? theme.icon : iconColor} size={32}/>
                </Pressable>
            }
        </View>
    );
}
