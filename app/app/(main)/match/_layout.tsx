
import { Stack } from 'expo-router';

export default function MatchLayout() {
    return (
        <Stack screenOptions={{ headerShown: false }}>
            <Stack.Screen name="match-details" />
            <Stack.Screen name="create-match" />
        </Stack>
    );
}