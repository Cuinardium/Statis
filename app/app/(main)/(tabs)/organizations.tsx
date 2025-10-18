import React, { useState } from "react";
import {
  View,
  Text,
  TouchableOpacity,
  Alert,
  FlatList,
  ActivityIndicator,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { useRouter } from "expo-router";
import tw from "twrnc";
import { useUserInstitution } from "@/hooks/institutions.hooks";
import {
  useInstitutionMembers,
  useUserRole,
} from "@/hooks/institution-members.hooks";
import { useCurrentUser } from "@/hooks/users.hooks";
import { useTeamsByInstitution } from "@/hooks/teams.hooks";
import { IconSymbol } from "@/components/ui/IconSymbol";
import { MemberItem } from "@/components/institutions/MemberItem";
import { EditInstitutionModal } from "@/components/institutions/EditInstitutionModal";
import {
  MembersSortModal,
  SortBy,
  SortOrder,
} from "@/components/institutions/MembersSortModal";
import { CreateTeamModal } from "@/components/teams/CreateTeamModal";

export default function OrganizationsScreen() {
  const router = useRouter();
  const { institution, institutionId } = useUserInstitution();
  const [showEditModal, setShowEditModal] = useState(false);
  const [activeTab, setActiveTab] = useState<"organization" | "equipo">(
    "organization",
  );

  // Sorting modal state
  const [showSortModal, setShowSortModal] = useState(false);
  const [sortBy, setSortBy] = useState<SortBy>("name");
  const [sortOrder, setSortOrder] = useState<SortOrder>("asc");

  // Team creation modal state
  const [showCreateTeamModal, setShowCreateTeamModal] = useState(false);

  // Fetch institution members
  const {
    data: members,
    isLoading: isLoadingMembers,
    error: membersError,
  } = useInstitutionMembers(institutionId || 0);

  // Fetch institution teams
  const {
    data: teams,
    isLoading: isLoadingTeams,
    error: teamsError,
  } = useTeamsByInstitution(institutionId || 0);

  // Get current user data to determine their role
  const { data: currentUser } = useCurrentUser();
  const { role: currentUserRole } = useUserRole();

  const handleEditPress = () => {
    setShowEditModal(true);
  };

  // Sorting handlers
  const handleSortPress = () => {
    setShowSortModal(true);
  };

  // Team handlers
  const handleTeamPress = (teamId: number) => {
    if (!institutionId) {
      Alert.alert("Error", "No se encontró la institución");
      return;
    }
    router.push(
      `/institution/team-details?institutionId=${institutionId}&teamId=${teamId}`,
    );
  };

  const handleCreateTeamPress = () => {
    setShowCreateTeamModal(true);
  };

  // Sort members based on current sort settings
  const sortedMembers = React.useMemo(() => {
    if (!members) return [];

    return [...members].sort((a, b) => {
      let comparison = 0;

      if (sortBy === "name") {
        // We'll need to get user names for sorting by name
        // For now, sort by userId as a placeholder
        comparison = a.userId - b.userId;
      } else if (sortBy === "role") {
        const roleOrder = { CREATOR: 0, ADMIN: 1, MEMBER: 2 };
        comparison =
          roleOrder[a.role as keyof typeof roleOrder] -
          roleOrder[b.role as keyof typeof roleOrder];
      }

      return sortOrder === "asc" ? comparison : -comparison;
    });
  }, [members, sortBy, sortOrder]);

  return (
    <SafeAreaView style={tw`flex-1 bg-black`}>
      <View style={tw`flex-1 px-6 py-10`}>
        {/* Organization Name Header */}
        <View style={tw`flex-row items-center mb-6`}>
          <Text style={tw`text-white text-2xl font-bold mr-3`}>
            {institution?.name || "Cargando..."}
          </Text>
          {(currentUserRole === "ADMIN" || currentUserRole === "CREATOR") && (
            <TouchableOpacity onPress={handleEditPress}>
              <IconSymbol name="pencil" size={24} color="#22c55e" />
            </TouchableOpacity>
          )}
        </View>

        {/* Divider */}
        <View style={tw`h-px bg-gray-600 mb-6`} />

        {/* Input Button */}
        <TouchableOpacity
          style={tw`bg-green-600 rounded-lg p-4 mb-6 items-center`}
          onPress={() => router.push('/input')}
        >
          <Text style={tw`text-white text-lg font-semibold`}>
            Ir a Input
          </Text>
        </TouchableOpacity>

        {/* Tabs */}
        <View style={tw`mb-6`}>
          <View style={tw`flex-row items-center`}>
            <TouchableOpacity
              onPress={() => setActiveTab("organization")}
              style={tw`flex-1 items-center`}
            >
              <Text style={tw`text-white text-lg font-medium`}>
                Organización
              </Text>
            </TouchableOpacity>

            {/* Vertical Divider */}
            <View style={tw`h-12 w-px bg-gray-600 mx-4`} />

            <TouchableOpacity
              onPress={() => setActiveTab("equipo")}
              style={tw`flex-1 items-center`}
            >
              <Text style={tw`text-white text-lg font-medium`}>Equipo</Text>
            </TouchableOpacity>
          </View>

          {/* Underlines */}
          <View style={tw`flex-row`}>
            <View style={tw`flex-1`}>
              <View style={tw`h-0.5 w-full mt-2`}>
                {activeTab === "organization" && (
                  <View style={tw`h-0.5 bg-green-500 w-full`} />
                )}
              </View>
            </View>

            {/* Spacer for vertical divider */}
            <View style={tw`w-px mx-4`} />

            <View style={tw`flex-1`}>
              <View style={tw`h-0.5 w-full mt-2`}>
                {activeTab === "equipo" && (
                  <View style={tw`h-0.5 bg-green-500 w-full`} />
                )}
              </View>
            </View>
          </View>
        </View>

        {/* Tab Content */}
        <View style={tw`flex-1`}>
          {activeTab === "organization" ? (
            <View style={tw`flex-1`}>
              {/* Members Title with Sort and Invitations Link */}
              <View style={tw`flex-row items-center justify-between mb-4`}>
                <Text style={tw`text-white text-xl font-bold underline`}>
                  Miembros
                </Text>
                <View style={tw`flex-row items-center`}>
                  {(currentUserRole === "CREATOR" ||
                    currentUserRole === "ADMIN") && (
                    <TouchableOpacity
                      onPress={() =>
                        router.push(
                          `/institution/manage-invitations?institutionId=${institutionId}`,
                        )
                      }
                    >
                      <Text style={tw`text-green-500 underline mr-4`}>
                        Invitaciones
                      </Text>
                    </TouchableOpacity>
                  )}
                  <TouchableOpacity onPress={handleSortPress} style={tw`p-2`}>
                    <IconSymbol
                      name="arrow.up.arrow.down"
                      size={24}
                      color="white"
                    />
                  </TouchableOpacity>
                </View>
              </View>

              {/* Members List */}
              {isLoadingMembers ? (
                <View style={tw`flex-1 justify-center items-center`}>
                  <ActivityIndicator size="large" color="#22c55e" />
                  <Text style={tw`text-white mt-4`}>Cargando miembros...</Text>
                </View>
              ) : membersError ? (
                <View style={tw`flex-1 justify-center items-center`}>
                  <Text style={tw`text-red-400 text-center`}>
                    Error al cargar los miembros
                  </Text>
                </View>
              ) : members && members.length > 0 ? (
                <FlatList
                  data={sortedMembers}
                  keyExtractor={(item) => item.userId.toString()}
                  renderItem={({ item }) => (
                    <MemberItem
                      userId={item.userId}
                      role={item.role}
                      institutionId={institutionId || 0}
                      currentUserRole={currentUserRole}
                      currentUserId={currentUser?.id}
                    />
                  )}
                  showsVerticalScrollIndicator={false}
                  contentContainerStyle={tw`pb-4`}
                />
              ) : (
                <View style={tw`flex-1 justify-center items-center`}>
                  <Text style={tw`text-gray-400 text-center`}>
                    No hay miembros en esta organización
                  </Text>
                </View>
              )}
            </View>
          ) : (
            <View style={tw`flex-1`}>
              {/* Teams Title */}
              <Text style={tw`text-white text-xl font-bold mb-4 underline`}>
                Equipos
              </Text>

              {/* Teams List */}
              {isLoadingTeams ? (
                <View style={tw`flex-1 justify-center items-center`}>
                  <ActivityIndicator size="large" color="#22c55e" />
                  <Text style={tw`text-white mt-4`}>Cargando equipos...</Text>
                </View>
              ) : teamsError ? (
                <View style={tw`flex-1 justify-center items-center`}>
                  <Text style={tw`text-red-400 text-center`}>
                    Error al cargar los equipos
                  </Text>
                </View>
              ) : teams && teams.length > 0 ? (
                <FlatList
                  data={teams}
                  keyExtractor={(item) => item.id.toString()}
                  renderItem={({ item }) => (
                    <TouchableOpacity
                      onPress={() => handleTeamPress(item.id)}
                      style={tw`bg-gray-800 rounded-lg p-4 mb-3 border border-gray-700`}
                    >
                      <View style={tw`flex-row items-center justify-between`}>
                        <View style={tw`flex-1`}>
                          <Text style={tw`text-white text-lg font-semibold`}>
                            {item.name}
                          </Text>
                          <Text style={tw`text-gray-400 text-sm mt-1`}>
                            ID: {item.id}
                          </Text>
                        </View>
                        <IconSymbol
                          name="chevron.right"
                          size={20}
                          color="#9ca3af"
                        />
                      </View>
                    </TouchableOpacity>
                  )}
                  showsVerticalScrollIndicator={false}
                  contentContainerStyle={tw`pb-4`}
                />
              ) : (
                <View style={tw`flex-1 justify-center items-center`}>
                  <Text style={tw`text-gray-400 text-center`}>
                    No hay equipos en esta organización
                  </Text>
                </View>
              )}
            </View>
          )}
        </View>

        {/* Floating Action Button for Teams - Only show for admins and creators when in teams tab */}
        {activeTab === "equipo" &&
          (currentUserRole === "ADMIN" || currentUserRole === "CREATOR") && (
            <TouchableOpacity
              style={tw`absolute bottom-6 right-6 w-16 h-16 bg-green-600 rounded-full items-center justify-center shadow-lg`}
              onPress={handleCreateTeamPress}
            >
              <IconSymbol name="plus" size={24} color="white" />
            </TouchableOpacity>
          )}

        {/* Edit Modal */}
        {currentUserRole === "ADMIN" ||
          (currentUserRole === "CREATOR" && (
            <EditInstitutionModal
              visible={showEditModal}
              institutionId={institutionId}
              currentName={institution?.name || ""}
              onClose={() => setShowEditModal(false)}
            />
          ))}

        {/* Sorting Modal */}
        <MembersSortModal
          visible={showSortModal}
          sortBy={sortBy}
          sortOrder={sortOrder}
          onSortByChange={setSortBy}
          onSortOrderChange={setSortOrder}
          onApply={() => setShowSortModal(false)}
          onCancel={() => setShowSortModal(false)}
        />

        {/* Create Team Modal */}
        {(currentUserRole === "CREATOR" || currentUserRole === "ADMIN") && (
          <CreateTeamModal
            visible={showCreateTeamModal}
            institutionId={institutionId}
            onClose={() => setShowCreateTeamModal(false)}
          />
        )}
      </View>
    </SafeAreaView>
  );
}
