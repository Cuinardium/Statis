
import { Stack } from 'expo-router';

export default function MatchLayout() {
    return (
        <Stack screenOptions={{ headerShown: false }}>
            <Stack.Screen name="match-detail" />
            <Stack.Screen name="match-create" />
            <Stack.Screen name="match-edit-summoned" />
        </Stack>
    );
}