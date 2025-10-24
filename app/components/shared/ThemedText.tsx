import {StyleSheet, Text, type TextProps, useColorScheme} from 'react-native';
import {Colors} from "@/constants/Colors";

export type ThemedTextProps = TextProps & {
  type: 'title' | 'body_01' | 'body_01_sm' | 'body_02' | 'subtitle' | 'link' | 'error' | 'button' | 'text_button' | 'headline_02' | 'headline_03';
};

export function ThemedText({
  style,
  type,
  ...rest
}: ThemedTextProps) {
  const colorScheme = useColorScheme()
  const theme = Colors[colorScheme ?? "dark"];


  return (
    <Text
        style={[
            { color: type === 'link' ? theme.primary : theme.text },
            type === 'title' ? styles.title : undefined,
            type === 'body_01' ? styles.body_01 : undefined,
            type === 'body_01_sm' ? styles.body_01_sm : undefined,
            type === 'body_02' ? [styles.body_02, {color: theme.textBody02}] : undefined,
            type === 'subtitle' ? styles.subtitle : undefined,
            type === 'link' ? styles.link : undefined,
            type === 'button' ? [styles.button, {color: theme.onPrimary}] : undefined,
            type === 'text_button' ? [styles.body_01_sm, {color: theme.primary500}] : undefined,
            type === 'error' ? [styles.body_02, {color: theme.error}] : undefined,
            type === 'headline_02' ? styles.headline_02 : undefined,
            type === 'headline_03' ? styles.headline_03 : undefined,
            style,
            ]}
        {...rest}
    />
  );
}

const styles = StyleSheet.create({
    error: {
        fontSize: 16,
        lineHeight: 24,
        fontWeight: '600',
    },
    body_01: {
        fontSize: 14,
        lineHeight: 20,
        fontWeight: '400',
        letterSpacing: 0.25
    },
    body_01_sm: {
        fontSize: 14,
        lineHeight: 20,
        fontWeight: '600',
        letterSpacing: 0.25
    },
    body_02: {
        fontSize: 14,
        lineHeight: 16,
        fontWeight: '400',
    },
    title: {
        fontSize: 32,
        fontWeight: 'bold',
        lineHeight: 32,
    },
    headline_02: {
        fontSize: 24,
        fontWeight: 'bold',
        lineHeight: 28,
    },
    headline_03: {
        fontSize: 20,
        fontWeight: 'bold',
        lineHeight: 24,
    },
    subtitle: {
        fontSize: 16,
        height: 24,
        fontWeight: '400',
        letterSpacing: 0.15
    },
    button: {
        fontSize: 14,
        lineHeight: 20,
        fontWeight: "500",
        letterSpacing: 0.1
    },
    link: {
        lineHeight: 30,
        fontSize: 16,
    },
});
