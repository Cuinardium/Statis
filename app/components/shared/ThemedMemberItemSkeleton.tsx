import React, { useEffect, useRef } from "react";
import { Animated, Easing, View, useColorScheme } from "react-native";
import tw from "twrnc";
import { Colors } from "@/constants/Colors";

export default function TeamMemberItemSkeleton() {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const fadeAnim = useRef(new Animated.Value(1)).current;
    const SkeletonOpacityStart = 1;
    const SkeletonOpacityTarget = 0.15;
    const SkeletonAnimationTime = 2000;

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
            ]).start(() => animate());
        };
        animate();
    };

    useEffect(fadeIn, []);

    return (
        <View
            style={[
                { backgroundColor: theme.card },
                tw`flex-row items-center p-2 rounded-lg mb-2`,
            ]}
        >
            {/* Role icon placeholder */}
            <Animated.View
                style={[
                    { opacity: fadeAnim, backgroundColor: theme.skeletonBackground },
                    tw`w-6 h-6 rounded-md mr-3`,
                ]}
            />


            {/* Name placeholder */}
            <Animated.View
                style={[
                    { opacity: fadeAnim, backgroundColor: theme.skeletonBackground },
                    tw`flex-1 h-5 rounded-md`,
                ]}
            />

            {/* Action buttons placeholder */}
            <View style={tw`flex-row items-center gap-2 ml-2`}>
                <View style={tw`w-5 h-5`}/>
                {[...Array(2)].map((_, i) => (
                    <Animated.View
                        key={i}
                        style={[
                            { opacity: fadeAnim, backgroundColor: theme.skeletonBackground },
                            tw`w-5 h-5 rounded-md`,
                        ]}
                    />
                ))}
            </View>
        </View>
    );
}
