import {View, Animated, Easing, Pressable, useColorScheme, GestureResponderEvent} from "react-native";
import tw from "twrnc";
import {ThemedText} from "@/components/shared/ThemedText";
import {Colors} from "@/constants/Colors";
import {ThemedCard} from "@/components/shared/ThemedCard";
import {useEffect, useRef} from "react";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import {IconSymbol} from "@/components/ui/IconSymbol";
import { AssignmentDto, TeamMemberDto } from "@/api/types";


type ThemedPlayerRowProps = {
    player: AssignmentDto | TeamMemberDto;
    icon?: keyof typeof MaterialIcons.glyphMap;
    iconColor?: string;
    iconBackgroundColor?: string;
    onPress?:((event: GestureResponderEvent) => void);
    disabled?: boolean;
};

export default function ThemedPlayerRow({
                                            player,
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

    const playerIcon = player.teamRole === "PLAYER"? "figure.handball.circle.fill" :"hands.and.sparkles";
    const playerIconBackground = player.teamRole === "PLAYER" ? theme.greenChipBackground : theme.blueChipBackground;

    return (
        <ThemedCard style={tw`flex-row justify-between py-3 px-2 my-1 items-center`}>
            <View style={tw`flex-row items-center`}>
                <View style={[{backgroundColor: playerIconBackground}, tw`mx-1 p-2 rounded-md`]}>
                    <IconSymbol name={playerIcon} size={16} color={theme.onPrimary} />
                </View>
                <ThemedText type={"body_01_sm"}> {`${player.shirtNumber} - ${player.name}`} </ThemedText>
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
