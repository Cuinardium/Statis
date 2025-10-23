
import { Stack } from 'expo-router';

export default function MatchLayout() {
    return (
        <Stack screenOptions={{ headerShown: false }}>
            <Stack.Screen name="detail" />
            <Stack.Screen name="create" />
            <Stack.Screen name="edit" />
            <Stack.Screen name="edit-summoned" />
        </Stack>
    );
}