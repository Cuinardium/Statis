import React from 'react';
import {View, Modal, useColorScheme, Pressable} from 'react-native';
import tw from 'twrnc';
import {Colors} from '@/constants/Colors';
import {ThemedText} from './ThemedText';
import {IconSymbol} from "@/components/ui/IconSymbol";

interface ThemedModalProps {
    visible: boolean;
    onRequestClose: () => void;
    title: string;
    children: React.ReactNode;
}

export const ThemedModal: React.FC<ThemedModalProps> = ({visible, onRequestClose, title, children}) => {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

    return (
        <Modal
            visible={visible}
            transparent={true}
            animationType="fade"
            onRequestClose={onRequestClose}
        >
            <View style={[{backgroundColor: theme.card}, tw`flex-1 justify-center items-center px-6`]}>
                <View style={[tw`rounded-xl p-6 min-w-full border`, {
                    backgroundColor: theme.modalBackground,
                    borderColor: theme.inputBorder
                }]}>
                    <View style={tw`flex-row items-center justify-between mb-4`}>
                        <ThemedText type="headline_03" style={tw`flex-1`}>
                            {title}
                        </ThemedText>
                        <Pressable onPress={onRequestClose} style={tw`p-2`}>
                            <IconSymbol name="xmark" size={20} color={theme.icon}/>
                        </Pressable>
                    </View>
                    {children}
                </View>
            </View>
        </Modal>
    );
};

