import { Stack } from "expo-router";
import { AdminOnly } from "@/components/auth/AdminOnly";

export default function AdminInstitutionLayout() {
    return (
        <AdminOnly redirectTo="/organization">
            <Stack screenOptions={{ headerShown: false }}>
                <Stack.Screen name="manage-invitations" />
            </Stack>
        </AdminOnly>
    );
}
