import React, { useState, useEffect } from "react";
import { View, useColorScheme } from "react-native";
import tw from "twrnc";
import { Colors } from "@/constants/Colors";
import {TimerPicker} from "react-native-timer-picker";
import {ThemedConfirmationModal} from "@/components/shared/ThemedConfirmationModal";

type MinuteSecondPickerModalProps = {
    visible: boolean;
    onClose: () => void;
    initialTime: { minutes: number; seconds: number };
    onSubmit: (time: { minutes: number; seconds: number }) => void;
};

export function MinuteSecondPickerModal({
                                            visible,
                                            onClose,
                                            initialTime,
                                            onSubmit,
                                        }: MinuteSecondPickerModalProps) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "light"];

    const [minutes, setMinutes] = useState(initialTime.minutes);
    const [seconds, setSeconds] = useState(initialTime.seconds);

    // Reset state whenever modal reopens
    useEffect(() => {
        if (visible) {
            setMinutes(initialTime.minutes);
            setSeconds(initialTime.seconds);
        }
    }, [visible, initialTime]);

    const handleConfirm = () => {
        onSubmit({ minutes, seconds });
    };

    return (
        <ThemedConfirmationModal
            visible={visible}
            onRequestClose={onClose}
            onConfirm={handleConfirm}
            title="Seleccionar tiempo"
        >
            <View style={tw`items-center mb-2`}>
                <TimerPicker
                    padWithNItems={1}
                    hideHours={true}
                    LinearGradient={undefined}
                    initialValue={
                        {
                            minutes: minutes,
                            seconds: seconds,
                        }
                    }
                    onDurationChange={(value) => {
                        setMinutes(value.minutes);
                        setSeconds(value.seconds);
                    }}
                    styles={{
                        pickerContainer: {
                            backgroundColor: "transparent",
                        },
                        pickerLabel: { color: theme.onBackground },
                        pickerItem: { color: theme.onBackground },
                    }}
                />
            </View>
        </ThemedConfirmationModal>
    );
}
