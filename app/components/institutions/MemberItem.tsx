import {
    useDeleteInstitutionMember,
    useUpdateInstitutionMember,
} from "@/hooks/institution-members.hooks";
import tw from "twrnc";
import {useState} from "react";
import {
    Text,
    View,
    TouchableOpacity,
    Modal, Pressable, useColorScheme,
} from "react-native";
import Toast from 'react-native-toast-message';
import {IconSymbol} from "../ui/IconSymbol";
import {ThemedText} from "@/components/shared/ThemedText";
import theme from "tailwindcss/defaultTheme";
import {Colors} from "@/constants/Colors";
import {SFSymbol} from "expo-symbols";
import {ThemedConfirmationModal} from "@/components/shared/ThemedConfirmationModal";
import {ThemedModal} from "@/components/shared/ThemedModal";
import StatisTextButton from "@/components/buttons/StatisTextButton";
import StatisFilledTextButton from "@/components/buttons/StatisFilledButton";

// Component for individual member item
export const MemberItem = ({
                               userId,
                               role,
                               name,
                               birthDate,
                               institutionId,
                               currentUserRole,
                               currentUserId,
                           }: {
    userId: number;
    role: string;
    name: string;
    birthDate: string;
    institutionId: number;
    currentUserRole?: string;
    currentUserId?: number;
}) => {
    const [showDeleteModal, setShowDeleteModal] = useState(false);
    const [showPromoteModal, setShowPromoteModal] = useState(false);
    const [showErrorModal, setShowErrorModal] = useState(false);
    const [errorMessage, setErrorMessage] = useState("");

    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? "dark"];

    const updateMember = useUpdateInstitutionMember(
        () => {
            setShowPromoteModal(false);
            Toast.show({
                type: 'success',
                text1: 'Éxito',
                text2: 'Rol del miembro actualizado'
            });
        },
        (error: any) => {
            if (error.response?.status === 409) {
                setErrorMessage("El miembro es parte de un equipo, debe eliminarlo de sus equipos antes de promoverlo");
                setShowErrorModal(true);
                setShowPromoteModal(false);
            } else {
                Toast.show({
                    type: 'error',
                    text1: 'Error',
                    text2: error.message || "No se pudo actualizar el rol"
                });
            }
        },
    );

    const deleteMember = useDeleteInstitutionMember(
        () => {
            setShowDeleteModal(false);
            Toast.show({
                type: 'success',
                text1: 'Éxito',
                text2: 'Miembro eliminado'
            });
        },
        (error: any) => {
            if (error.response?.status === 409) {
                setErrorMessage("El miembro es parte de un equipo, debe eliminarlo de sus equipos antes de eliminarlo");
                setShowErrorModal(true);
                setShowDeleteModal(false);
            } else {
                Toast.show({
                    type: 'error',
                    text1: 'Error',
                    text2: error.message || "No se pudo eliminar el miembro"
                });
            }
        },
    );

    const getRoleText = (role: string) => {
        switch (role) {
            case "CREATOR":
                return "Creador";
            case "ADMIN":
                return "Administrador";
            case "MEMBER":
                return "Miembro";
        }
    };

    const getRoleColor = (role: string) => {
        switch (role) {
            case "CREATOR":
                return theme.yellow;
            case "ADMIN":
                return theme.blue;
            case "MEMBER":
                return theme.primary;
        }
    };

    const getRoleBackgroundColor = (role: string) => {
        switch (role) {
            case "CREATOR":
                return theme.yellowChipBackground;
            case "ADMIN":
                return theme.blueChipBackground;
            case "MEMBER":
                return theme.greenChipBackground;
        }
    };

    const getRoleIcon = (role: string) => {
        switch (role) {
            case "CREATOR":
                return "shield.fill";
            case "ADMIN":
                return "shield.fill";
            case "MEMBER":
                return "person.fill";
        }
    };


    const handlePromote = () => {
        const newRole = role === "MEMBER" ? "ADMIN" : "MEMBER";
        updateMember.mutate({
            institutionId,
            userId,
            data: {role: newRole as any},
        });
    };

    const handleDelete = () => {
        deleteMember.mutate({institutionId, userId});
    };

    // Permission logic
    const isCurrentUser = userId === currentUserId;
    const canPromote = () => {
        if (isCurrentUser) return false; // Can't promote/demote yourself
        if (role === "ADMIN") return false; // Cant promote an admin
        if (currentUserRole === "CREATOR") return true; // Creator can promote/demote anyone
        if (currentUserRole === "ADMIN" && role === "MEMBER") return true; // Admin can only promote members
        return false;
    };

    const canDemote = () => {
        if (isCurrentUser) return false; // Can't promote/demote yourself
        if (role === "MEMBER") return false; // Cant demote a member
        if (currentUserRole === "CREATOR") return true; // Creator can promote/demote anyone
        if (currentUserRole === "ADMIN" && role === "ADMIN") return false; // Admin can't demote other admins
        return false;
    };

    const canDelete = () => {
        if (isCurrentUser) return false; // Can't delete yourself
        if (currentUserRole === "CREATOR") return true; // Creator can delete anyone
        if (currentUserRole === "ADMIN" && role === "MEMBER") return true; // Admin can delete members
        return false;
    };

    const showPromoteButton = canPromote();
    const showDemoteButton = canDemote();
    const showDeleteButton = canDelete();

    return (
        <>
            <View style={[{backgroundColor: theme.card}, tw`flex-row items-center p-2 rounded-lg mb-2`]}>
                <View style={[{backgroundColor: getRoleBackgroundColor(role)}, tw`px-1 py-1 rounded-lg mr-3`]}>
                    <IconSymbol name={getRoleIcon(role)!} color={getRoleColor(role)!} size={18}/>
                </View>
                <View style={tw`flex-1`}>
                    <ThemedText type={"body_01_sm"}>{name}</ThemedText>
                </View>


                {/* Action Buttons */}
                <View style={tw`flex-row items-center`}>
                    {/* Promote Button */}
                    {showPromoteButton && (
                        <Pressable
                            onPress={() => setShowPromoteModal(true)}
                            style={tw`px-2`}
                        >
                            <IconSymbol name="chevron.up" size={20} color={theme.blue}/>
                        </Pressable>
                    )}

                    {/* Demote Button */}
                    {showDemoteButton && (
                        <Pressable
                            onPress={() => setShowPromoteModal(true)}
                            style={tw`px-2`}
                        >
                            <IconSymbol name="chevron.down" size={20} color={theme.primary}/>
                        </Pressable>
                    )}

                    {/* Delete Button */}
                    {showDeleteButton && (
                        <Pressable
                            onPress={() => setShowDeleteModal(true)}
                            style={tw`pl-2`}
                        >
                            <IconSymbol name="xmark" size={20} color={theme.delete}/>
                        </Pressable>
                    )}
                </View>
            </View>

            {/* Delete Confirmation Modal */}
            <ThemedConfirmationModal
                visible={showDeleteModal}
                title={"¿Estás seguro?"}
                onRequestClose={() => setShowDeleteModal(false)}
                onConfirm={handleDelete}
                confirmText={"Eliminar"}
                confirmVariant={"danger"}
                message={`Esta acción eliminará permanentemente a ${name} de la institución.`}
            />

            {/* Promote/Demote Modal */}
            <ThemedConfirmationModal
                visible={showPromoteModal}
                title={"Cambiar rol"}
                onRequestClose={() => setShowPromoteModal(false)}
                onConfirm={handlePromote}
                message={role === "MEMBER" ? `¿Promover a ${name} a Administrador?` : `¿Degradar a ${name} a Miembro?`}
            />


            {/* Error Modal */}
            <ThemedModal
                title={"Error"}
                visible={showErrorModal}
                onRequestClose={() => setShowErrorModal(false)}
            >
                <ThemedText type={"body_01"} style={tw`mb-6`}>
                    {errorMessage}
                </ThemedText>

                <View style={tw`flex-row`}>
                    <StatisFilledTextButton
                        text={"Aceptar"}
                        onPress={() => setShowErrorModal(false)}
                        style={[{backgroundColor: theme.icon}, tw`flex-1`]}
                    />
                </View>
            </ThemedModal>
        </>
    );
};
