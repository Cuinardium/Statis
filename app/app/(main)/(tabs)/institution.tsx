import React, { useState } from "react";
import {
  View,
  TouchableOpacity,
  FlatList,
  ActivityIndicator,
} from "react-native";
import Toast from 'react-native-toast-message';
import { SafeAreaView } from "react-native-safe-area-context";
import { useRouter } from "expo-router";
import tw from "twrnc";
import { useColorScheme } from "@/hooks/useColorScheme";
import { Colors } from "@/constants/Colors";
import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedView } from "@/components/shared/ThemedView";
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
import { ThemedTeamCard } from "@/components/shared/ThemedTeamCard";

export default function InstitutionScreen() {
  const router = useRouter();
  const { institution, institutionId } = useUserInstitution();
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];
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
  const { role, isLoading } = useUserRole();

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
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: 'No se encontró la institución'
      });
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

  const isAdmin = (role === "CREATOR" || role === "ADMIN")

  return (
    <ThemedView style={tw`flex-1`}>
      <SafeAreaView style={tw`flex-1`}>
        <View style={tw`flex-1 px-6 py-10`}>
        {/* Organization Name Header */}
        <View style={tw`flex-row items-center mb-6`}>
          <ThemedText type="title" style={tw`mr-3`}>
            {institution?.name || "Cargando..."}
          </ThemedText>
          {isAdmin && (
            <TouchableOpacity onPress={handleEditPress}>
              <IconSymbol name="pencil" size={24} color={theme.primary} />
            </TouchableOpacity>
          )}
        </View>

        {/* Divider */}
        <View style={[tw`h-px mb-6`, { backgroundColor: theme.inputBorder }]} />

        {/* Tabs */}
        <View style={tw`mb-6`}>
          <View style={tw`flex-row items-center`}>
            <TouchableOpacity
              onPress={() => setActiveTab("organization")}
              style={tw`flex-1 items-center`}
            >
              <ThemedText type="headline_03">
                Institución
              </ThemedText>
            </TouchableOpacity>

            {/* Vertical Divider */}
            <View style={[tw`h-12 w-px mx-4`, { backgroundColor: theme.inputBorder }]} />

            <TouchableOpacity
              onPress={() => setActiveTab("equipo")}
              style={tw`flex-1 items-center`}
            >
              <ThemedText type="headline_03">Equipos</ThemedText>
            </TouchableOpacity>
          </View>

          {/* Underlines */}
          <View style={tw`flex-row`}>
            <View style={tw`flex-1`}>
              <View style={tw`h-0.5 w-full mt-2`}>
                {activeTab === "organization" && (
                  <View style={[tw`h-0.5 w-full`, { backgroundColor: theme.primary }]} />
                )}
              </View>
            </View>

            {/* Spacer for vertical divider */}
            <View style={tw`w-px mx-4`} />

            <View style={tw`flex-1`}>
              <View style={tw`h-0.5 w-full mt-2`}>
                {activeTab === "equipo" && (
                  <View style={[tw`h-0.5 w-full`, { backgroundColor: theme.primary }]} />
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
                <ThemedText type="headline_03" style={tw`underline`}>
                  Miembros
                </ThemedText>
                <View style={tw`flex-row items-center`}>
                  {isAdmin && (
                    <TouchableOpacity
                      onPress={() =>
                          router.push({
                            pathname: "/institution/manage-invitations",
                            params: {
                              institutionId
                            },
                          })
                      }
                    >
                      <ThemedText type="link" style={tw`underline mr-4`}>
                        Invitaciones
                      </ThemedText>
                    </TouchableOpacity>
                  )}
                  <TouchableOpacity onPress={handleSortPress} style={tw`p-2`}>
                    <IconSymbol
                      name="arrow.up.arrow.down"
                      size={24}
                      color={theme.text}
                    />
                  </TouchableOpacity>
                </View>
              </View>

              {/* Members List */}
              {isLoadingMembers ? (
                <View style={tw`flex-1 justify-center items-center`}>
                  <ActivityIndicator size="large" color={theme.primary} />
                  <ThemedText type="body_01" style={tw`mt-4`}>Cargando miembros...</ThemedText>
                </View>
              ) : membersError ? (
                <View style={tw`flex-1 justify-center items-center`}>
                  <ThemedText type="error" style={tw`text-center`}>
                    Error al cargar los miembros
                  </ThemedText>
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
                      currentUserRole={role}
                      currentUserId={currentUser?.id}
                    />
                  )}
                  showsVerticalScrollIndicator={false}
                  contentContainerStyle={tw`pb-4`}
                />
              ) : (
                <View style={tw`flex-1 justify-center items-center`}>
                  <ThemedText type="body_02" style={tw`text-center`}>
                    No hay miembros en esta institución
                  </ThemedText>
                </View>
              )}
            </View>
          ) : (
            <View style={tw`flex-1`}>

              {/* Teams List */}
              {isLoadingTeams ? (
                <View style={tw`flex-1 justify-center items-center`}>
                  <ActivityIndicator size="large" color={theme.primary} />
                  <ThemedText type="body_01" style={tw`mt-4`}>Cargando equipos...</ThemedText>
                </View>
              ) : teamsError ? (
                <View style={tw`flex-1 justify-center items-center`}>
                  <ThemedText type="error" style={tw`text-center`}>
                    Error al cargar los equipos
                  </ThemedText>
                </View>
              ) : teams && teams.length > 0 ? (
                <FlatList
                  data={teams}
                  keyExtractor={(item) => item.id.toString()}
                  renderItem={({ item }) => (
                    <ThemedTeamCard
                      teamName={item.name}
                      teamId={item.id}
                      onPress={() => handleTeamPress(item.id)}
                    />
                  )}
                  showsVerticalScrollIndicator={false}
                  contentContainerStyle={tw`pb-4`}
                />
              ) : (
                <View style={tw`flex-1 justify-center items-center`}>
                  <ThemedText type="body_02" style={tw`text-center`}>
                    No hay equipos en esta institución
                  </ThemedText>
                </View>
              )}
            </View>
          )}
        </View>

        {/* Floating Action Button for Teams - Only show for admins and creators when in teams tab */}
        {activeTab === "equipo" &&
          isAdmin && (
            <TouchableOpacity
              style={[
                tw`absolute bottom-6 right-6 w-16 h-16 rounded-full items-center justify-center shadow-lg`,
                { backgroundColor: theme.primary }
              ]}
              onPress={handleCreateTeamPress}
            >
              <IconSymbol name="plus" size={24} color={theme.onPrimary} />
            </TouchableOpacity>
          )}

        {/* Edit Modal */}
        {isAdmin && (
            <EditInstitutionModal
              visible={showEditModal}
              institutionId={institutionId}
              currentName={institution?.name || ""}
              onClose={() => setShowEditModal(false)}
            />
          )}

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
        {isAdmin && (
          <CreateTeamModal
            visible={showCreateTeamModal}
            institutionId={institutionId}
            onClose={() => setShowCreateTeamModal(false)}
          />
        )}
        </View>
      </SafeAreaView>
    </ThemedView>
  );
}
