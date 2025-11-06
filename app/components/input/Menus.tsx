import {Pressable, useColorScheme} from "react-native";
import tw from "twrnc";
import {ThemedText} from "@/components/shared/ThemedText";
import React from "react";
import {Colors} from "@/constants/Colors";
import {Sanction} from "@/api/schemas/event.schemas";

export enum MENU {
    SANCTION = 'SANCTION',
    DEFENSE = 'DEFENSE',
    ATTACK = 'ATTACK',
}

interface MenuOption {
    label: string;
    bgColor: string;
    onPress: () => void;
}

export enum DEFENSE_ACTIONS {
    CONCEDED_PENALTY,
    LOST_1v1,
    CAUSED_FREE_THROW,
    BLOCKED_SHOT,
    WON_ATTACK_FOUL,
    STOLE_BALL
}

export enum ATTACK_ACTIONS {
    STEPS,
    DOUBLE_DRIBBLING,
    ATTACK_FOUL,
    BAD_PASS,
    BAD_CONTROL,
    THREE_SECONDS,
    FOOT,
    OBTAINED_FREE_THROW,
    GOT_BLOCKED,
    CAUSED_2_MIN,
    OBTAINED_PENALTY,
    WON_1v1
}

interface MenusProps {
    selectedMenu: MENU;
    handleSanction: (sanction: Sanction) => void;
    handleDefense: (defense: DEFENSE_ACTIONS) => void;
    handleAttack: (attack: ATTACK_ACTIONS) => void;
}

export default function Menus ({selectedMenu, handleSanction, handleDefense, handleAttack}:MenusProps)  {
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];

    const MENU_OPTIONS: Record<MENU, MenuOption[]> = {
        [MENU.SANCTION]: [
            {
                label: "Tarjeta amarilla",
                bgColor: theme.yellow,
                onPress: () => handleSanction("YELLOW"),
            },
            {
                label: "2 minutos",
                bgColor: theme.gray,
                onPress: () => handleSanction("TWO_MIN"),
            },
            {
                label: "Tarjeta roja",
                bgColor: theme.red,
                onPress: () => handleSanction("RED"),
            },
            {
                label: "Tarjeta azul",
                bgColor: theme.blue,
                onPress: () => handleSanction("BLUE"),
            },
        ],
        [MENU.DEFENSE]: [
            {
                label: "Concedió Penal",
                bgColor: theme.red,
                onPress: () => handleDefense(DEFENSE_ACTIONS.CONCEDED_PENALTY),
            },
            {
                label: "Perdió 1vs1",
                bgColor: theme.red,
                onPress: () => handleDefense(DEFENSE_ACTIONS.LOST_1v1),
            },
            {
                label: "Falta",
                bgColor: theme.gray,
                onPress: () => handleDefense(DEFENSE_ACTIONS.CAUSED_FREE_THROW),
            },
            {
                label: "Bloqueó",
                bgColor: theme.gray,
                onPress: () => handleDefense(DEFENSE_ACTIONS.BLOCKED_SHOT),
            },
            {
                label: "Ganó foul de ataque",
                bgColor: theme.primary,
                onPress: () => handleDefense(DEFENSE_ACTIONS.WON_ATTACK_FOUL),
            },
            {
                label: "Robo pelota",
                bgColor: theme.primary,
                onPress: () => handleDefense(DEFENSE_ACTIONS.STOLE_BALL),
            },
        ],
        [MENU.ATTACK]: [
            {
                label: "Pasos",
                bgColor: theme.red,
                onPress: () => handleAttack(ATTACK_ACTIONS.STEPS),
            },
            {
                label: "Doble-dribbling",
                bgColor: theme.red,
                onPress: () => handleAttack(ATTACK_ACTIONS.DOUBLE_DRIBBLING),
            },
            {
                label: "Foul de ataque",
                bgColor: theme.red,
                onPress: () => handleAttack(ATTACK_ACTIONS.ATTACK_FOUL),
            },
            {
                label: "Mal pase",
                bgColor: theme.red,
                onPress: () => handleAttack(ATTACK_ACTIONS.BAD_PASS),
            },
            {
                label: "Mal control",
                bgColor: theme.red,
                onPress: () => handleAttack(ATTACK_ACTIONS.BAD_CONTROL),
            },
            {
                label: "Tres segundos",
                bgColor: theme.red,
                onPress: () => handleAttack(ATTACK_ACTIONS.THREE_SECONDS),
            },
            {
                label: "Pie",
                bgColor: theme.red,
                onPress: () => handleAttack(ATTACK_ACTIONS.FOOT),
            },
            {
                label: "Obtuvo tiro libre",
                bgColor: theme.gray,
                onPress: () => handleAttack(ATTACK_ACTIONS.OBTAINED_FREE_THROW),
            },
            {
                label: "Tiro bloqueado",
                bgColor: theme.gray,
                onPress: () => handleAttack(ATTACK_ACTIONS.GOT_BLOCKED),
            },
            {
                label: "Causo 2 min",
                bgColor: theme.primary,
                onPress: () => handleAttack(ATTACK_ACTIONS.CAUSED_2_MIN),
            },
            {
                label: "Causo Penal",
                bgColor: theme.primary,
                onPress: () => handleAttack(ATTACK_ACTIONS.OBTAINED_PENALTY),
            },
            {
                label: "Gano 1vs1",
                bgColor: theme.primary,
                onPress: () => handleAttack(ATTACK_ACTIONS.WON_1v1),
            },
        ],
    };

    return MENU_OPTIONS[selectedMenu].map((option, i) => (
            <Pressable
                key={i}
                style={[{backgroundColor: option.bgColor}, tw`rounded-md py-2 px-8 w-3/4 items-center`]}
                onPress={() => {
                    option.onPress();
                }}
            >
                <ThemedText type={"button"} >{option.label}</ThemedText>
            </Pressable>
        ))
    ;
}