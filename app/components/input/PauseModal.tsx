import {Modal, ModalProps, Pressable, useColorScheme, View} from "react-native";
import tw from "twrnc";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {Colors} from "@/constants/Colors";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";
import {PendingEvent} from "@/app/(main)/input/types";

interface PauseModalProps extends ModalProps {
    setIsVisible: (num: boolean) => void;
    toggleTimer: () => void;
    onSubmitEvent: (event: PendingEvent) => void;
}

export default function PauseModal({visible, setIsVisible, toggleTimer, onSubmitEvent}:PauseModalProps) {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

    return <Modal
        transparent={true}
        visible={visible}
        onRequestClose={() => setIsVisible(false)}
    >
        <View style={[{backgroundColor: theme.card}, tw`flex-1 items-center`]}>
            {/* Content area */}
            <View style={tw`gap-2 pt-2 w-5/10`}>
                <Pressable
                    onPress={() => {
                        toggleTimer();
                        setIsVisible(false);
                    }}
                    style={[
                        tw`rounded-xl p-3 items-center`,
                        {backgroundColor: theme.primary},
                    ]}
                >
                    <IconSymbol name={'play.fill'} size={16} color={theme.onPrimary}/>
                </Pressable>

                <StatisFilledTextButton
                    text={"Interrupción del juego"}
                    onPress={() => {
                        setIsVisible(false);
                    }}
                />
                <StatisFilledTextButton
                    text={"Tiempo muerto nosotros"}
                    onPress={() => {
                        onSubmitEvent({kind: "TIMEOUT", side: "OURS", participants: []});
                        setIsVisible(false);
                    }}
                />
                <StatisFilledTextButton
                    text={"Tiempo muerto ellos"}
                    onPress={() => {
                        onSubmitEvent({kind: "TIMEOUT", side: "OPPONENT", participants: []});
                        setIsVisible(false);
                    }}
                />
                <StatisFilledTextButton
                    text={"Fin de mitad"}
                    onPress={() => {
                        setIsVisible(false);
                    }}
                />
                <StatisFilledTextButton
                    text={"Fin de partido"}
                    onPress={() => {
                        setIsVisible(false);
                    }}
                />

            </View>
        </View>
    </Modal>
}