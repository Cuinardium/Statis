import {
  useDeleteInstitutionMember,
  useUpdateInstitutionMember,
} from "@/hooks/institution-members.hooks";
import tw from "twrnc";
import { useUser } from "@/hooks/users.hooks";
import { useState } from "react";
import {
  Text,
  ActivityIndicator,
  View,
  TouchableOpacity,
  Modal,
} from "react-native";
import Toast from 'react-native-toast-message';
import { IconSymbol } from "../ui/IconSymbol";

// Component for individual member item
export const MemberItem = ({
  userId,
  role,
  institutionId,
  currentUserRole,
  currentUserId,
}: {
  userId: number;
  role: string;
  institutionId: number;
  currentUserRole?: string;
  currentUserId?: number;
}) => {
  const { data: user, isLoading } = useUser(userId);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [showPromoteModal, setShowPromoteModal] = useState(false);
  const [showErrorModal, setShowErrorModal] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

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

  if (isLoading || !user) {
    return (
      <View style={tw`flex-row items-center py-3 mb-2`}>
        <ActivityIndicator size="small" color="#22c55e" />
        <Text style={tw`text-white ml-3`}>Cargando...</Text>
      </View>
    );
  }

  const getRoleText = (role: string) => {
    switch (role) {
      case "CREATOR":
        return "Creador";
      case "ADMIN":
        return "Administrador";
      case "MEMBER":
        return "Miembro";
      default:
        return role;
    }
  };

  const getRoleColor = (role: string) => {
    switch (role) {
      case "CREATOR":
        return "#fbbf24"; // bright amber/gold
      case "ADMIN":
        return "#3b82f6"; // blue
      case "MEMBER":
        return "#10b981"; // emerald green
      default:
        return "#9ca3af"; // light gray
    }
  };

  const handlePromote = () => {
    const newRole = role === "MEMBER" ? "ADMIN" : "MEMBER";
    updateMember.mutate({
      institutionId,
      userId,
      data: { role: newRole as any },
    });
  };

  const handleDelete = () => {
    deleteMember.mutate({ institutionId, userId });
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
      <View style={tw`flex-row items-center py-3 mb-2`}>
        <View style={tw`flex-1`}>
          <Text style={tw`text-white text-lg font-medium`}>{user.name}</Text>
        </View>

        <View style={tw`bg-gray-700 px-3 py-1 rounded-full mr-3`}>
          <Text
            style={[tw`text-xs font-medium`, { color: getRoleColor(role) }]}
          >
            {getRoleText(role)}
          </Text>
        </View>

        {/* Action Buttons */}
        <View style={tw`flex-row items-center`}>
          {/* Promote Button */}
          {showPromoteButton && (
            <TouchableOpacity
              onPress={() => setShowPromoteModal(true)}
              style={tw`p-2`}
            >
              <IconSymbol name="chevron.up" size={20} color="#22c55e" />
            </TouchableOpacity>
          )}

          {/* Demote Button */}
          {showDemoteButton && (
            <TouchableOpacity
              onPress={() => setShowPromoteModal(true)}
              style={tw`p-2`}
            >
              <IconSymbol name="chevron.down" size={20} color="#f59e0b" />
            </TouchableOpacity>
          )}

          {/* Delete Button */}
          {showDeleteButton && (
            <TouchableOpacity
              onPress={() => setShowDeleteModal(true)}
              style={tw`p-2`}
            >
              <IconSymbol name="xmark" size={20} color="#ef4444" />
            </TouchableOpacity>
          )}
        </View>
      </View>

      {/* Delete Confirmation Modal */}
      <Modal
        visible={showDeleteModal}
        transparent={true}
        animationType="fade"
        onRequestClose={() => setShowDeleteModal(false)}
      >
        <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
          <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
            <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
              ¿Estás seguro?
            </Text>
            <Text style={tw`text-gray-300 text-center mb-6`}>
              Esta acción eliminará permanentemente a {user.name} de la
              institución.
            </Text>

            <View style={tw`flex-row`}>
              <TouchableOpacity
                onPress={() => setShowDeleteModal(false)}
                style={tw`bg-gray-600 px-6 py-3 rounded-lg flex-1 mr-2`}
              >
                <Text style={tw`text-white font-semibold text-center`}>Cancelar</Text>
              </TouchableOpacity>

              <TouchableOpacity
                onPress={handleDelete}
                disabled={deleteMember.isPending}
                style={tw`bg-red-600 px-6 py-3 rounded-lg flex-1`}
              >
                <Text style={tw`text-white font-semibold text-center`}>
                  {deleteMember.isPending ? "Eliminando..." : "Eliminar"}
                </Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>

      {/* Promote/Demote Modal */}
      <Modal
        visible={showPromoteModal}
        transparent={true}
        animationType="fade"
        onRequestClose={() => setShowPromoteModal(false)}
      >
        <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
          <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
            <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
              Cambiar Rol
            </Text>
            <Text style={tw`text-gray-300 text-center mb-6`}>
              {role === "MEMBER"
                ? `¿Promover a ${user.name} a Administrador?`
                : `¿Degradar a ${user.name} a Miembro?`}
            </Text>

            <View style={tw`flex-row`}>
              <TouchableOpacity
                onPress={() => setShowPromoteModal(false)}
                style={tw`bg-gray-600 px-6 py-3 rounded-lg flex-1 mr-2`}
              >
                <Text style={tw`text-white font-semibold text-center`}>Cancelar</Text>
              </TouchableOpacity>

              <TouchableOpacity
                onPress={handlePromote}
                disabled={updateMember.isPending}
                style={tw`bg-green-600 px-6 py-3 rounded-lg flex-1`}
              >
                <Text style={tw`text-white font-semibold text-center`}>
                  {updateMember.isPending ? "Actualizando..." : "Confirmar"}
                </Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>

      {/* Error Modal */}
      <Modal
        visible={showErrorModal}
        transparent={true}
        animationType="fade"
        onRequestClose={() => setShowErrorModal(false)}
      >
        <View style={tw`flex-1 bg-black/50 justify-center items-center px-6`}>
          <View style={tw`bg-gray-800 rounded-lg p-6 w-full max-w-sm`}>
            <Text style={tw`text-white text-lg font-semibold mb-4 text-center`}>
              Error
            </Text>
            <Text style={tw`text-gray-300 text-center mb-6`}>
              {errorMessage}
            </Text>

            <View style={tw`flex-row`}>
              <TouchableOpacity
                onPress={() => setShowErrorModal(false)}
                style={tw`bg-gray-600 px-6 py-3 rounded-lg flex-1 mr-2`}
              >
                <Text style={tw`text-white font-semibold text-center`}>Aceptar</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </>
  );
};
