import { Stack } from 'expo-router';

export default function StatLayout() {
    return (
        <Stack screenOptions={{ headerShown: false }}>
            <Stack.Screen name="match-stats" />
            <Stack.Screen name="team-stats" />
            <Stack.Screen name="member-stats" />
            <Stack.Screen name="match-assignment-stats" />
        </Stack>
    );
}
