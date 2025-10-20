import React from 'react';
import {View, Text} from 'react-native';
import tw from "twrnc";
import {StatusBar} from "expo-status-bar";

export default function MatchDetailScreen() {
    const match = "Match Detail"
    return ( <View style={tw`flex-1 bg-black`}>
        <StatusBar style="light"/>
            <Text style={tw`text-white text-2xl font-bold mb-2 pt-12 px-6`}>
                Detalle del partido
            </Text>
    </View>
    );
}
