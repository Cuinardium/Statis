import { Animated, Easing, useColorScheme, View } from "react-native";
import { ThemedCard } from "./ThemedCard";
import tw from "twrnc";
import { useEffect, useRef } from "react";
import { Colors } from "@/constants/Colors";



export default function ThemedPlayerRowSkeleton() {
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

    return (
        <ThemedCard style={[{}, tw`mb-1 px-3 py-3`]}>
            <View style={tw`flex-row items-center justify-between`}>
                <View style={tw`flex-row items-center`}>
                    <Animated.View style={[{ opacity: fadeAnim, backgroundColor: theme.skeletonBackground}, tw`w-8 h-8 rounded-md`]}/>
                    <Animated.View style={[{ opacity: fadeAnim, backgroundColor: theme.skeletonBackground }, tw`ml-2 w-6 h-6 rounded-lg`]}/>
                    <View style={tw`w-2`}/>
                <Animated.View style={[{ opacity: fadeAnim, backgroundColor: theme.skeletonBackground }, tw`w-6/10 h-6 rounded-xl`]}/>
                </View>
                    <View>
                    <Animated.View style={[{ opacity: fadeAnim, backgroundColor: theme.skeletonBackground }, tw`w-8 h-8 rounded-md`]}/>
                </View>
            </View>
        </ThemedCard>
        );
}
