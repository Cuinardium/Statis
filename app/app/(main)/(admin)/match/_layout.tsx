import { Stack } from "expo-router";
import { AdminOnly } from "@/components/auth/AdminOnly";

export default function AdminMatchLayout() {
    return (
        <AdminOnly redirectTo="/matches">
            <Stack screenOptions={{ headerShown: false }}>
                <Stack.Screen name="create" />
                <Stack.Screen name="edit" />
                <Stack.Screen name="edit-summoned" />
                <Stack.Screen name="event-load" />
            </Stack>
        </AdminOnly>
    );
}
