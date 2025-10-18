import React from 'react';
import { useRouter } from "expo-router";
import {View, Text, Pressable} from 'react-native';
import tw from 'twrnc';
import { StatusBar } from 'expo-status-bar';
import {IconSymbol} from "@/components/ui/IconSymbol";
import ThemedGameRow from "@/components/shared/ThemedGameRow";
import {useUserRole} from "@/hooks/institution-members.hooks";

export default function MatchesScreen() {
    const router = useRouter();
    const {role, isLoading} = useUserRole();

    return (
    <View style={tw`flex-1 bg-black`}>
        <StatusBar style="light"/>
        <View style={tw`flex-row items-center justify-between px-6 pb-2 pt-12`}>
            <Text style={tw`text-white text-2xl font-bold mb-2`}>
                Próximamente
            </Text>
            {/*TODO: add action on filter*/}
            <Pressable onPress={() => console.log("Filter pressed")}>
                <IconSymbol size={28} name="line.3.horizontal.decrease" color={"gray"} />
            </Pressable>
        </View>
        {/*TODO: UPCOMING MATCHES*/}

            {/*TODO: incorporate info dynamically*/}
            <View style={tw`px-6`}>
                <ThemedGameRow title={"Goethe vs Boca"} active={true}/>
                <ThemedGameRow title={"Goethe vs Mitre"} active={false}/>

            </View>

        <View style={tw`px-6 pb-6`}>
            <Text style={tw`text-white text-2xl font-bold mb-2`}>
                Pasados
            </Text>
            {/*TODO: add action on filter*/}
            <Pressable onPress={() => console.log("Filter pressed")}>
                <IconSymbol size={28} name="line.3.horizontal.decrease" color={"gray"} />
            </Pressable>
        </View>

        <View style={tw`px-6`}>
            <ThemedGameRow title={"Goethe vs Boca"} active={true}/>
            <ThemedGameRow title={"Goethe vs Mitre"} active={false}/>
        </View>

        { !isLoading && (role === "ADMIN" || role === "CREATOR") &&
        <Pressable
            onPress={() => router.push("/match/create-match")}
            style={tw`absolute bottom-6 right-6 bg-gray-800 rounded-full p-4 shadow-lg`}
        >
            <IconSymbol name="plus" size={28} color="white" />
        </Pressable>
        }

    </View>
    );
}
