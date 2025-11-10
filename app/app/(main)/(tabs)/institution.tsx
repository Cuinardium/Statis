import React, {useState} from "react";
import {
    View,
    FlatList, Pressable,
} from "react-native";
import Toast from 'react-native-toast-message';
import {useRouter} from "expo-router";
import tw from "twrnc";
import {useColorScheme} from "@/hooks/useColorScheme";
import {Colors} from "@/constants/Colors";
import {ThemedText} from "@/components/shared/ThemedText";
import {ThemedView} from "@/components/shared/ThemedView";
import {useUserInstitution} from "@/hooks/institutions.hooks";
import {
    useInstitutionMembers,
    useUserRole,
} from "@/hooks/institution-members.hooks";
import {useCurrentUser} from "@/hooks/users.hooks";
import {useDeleteTeam, useTeamsByInstitution} from "@/hooks/teams.hooks";
import {IconSymbol} from "@/components/ui/IconSymbol";
import {MemberItem} from "@/components/institutions/MemberItem";
import {EditInstitutionModal} from "@/components/institutions/EditInstitutionModal";
import {
    MembersSortModal,
    SortBy,
    SortOrder,
} from "@/components/institutions/MembersSortModal";
import {CreateTeamModal} from "@/components/teams/CreateTeamModal";
import {ThemedTeamCard} from "@/components/shared/ThemedTeamCard";
import {ThemedLoader} from "@/components/shared/ThemedLoader";

export default function InstitutionScreen() {
    const router = useRouter();
    const {institution, institutionId} = useUserInstitution();
    const colorScheme = useColorScheme();
    const theme = Colors[colorScheme ?? 'dark'];
    const [showEditModal, setShowEditModal] = useState(false);
    const [activeTab, setActiveTab] = useState<"institution" | "team">(
        "institution",
    );

    // Sorting modal state
    const [showSortModal, setShowSortModal] = useState(false);
    const [sortBy, setSortBy] = useState<SortBy>("role");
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
    const {data: currentUser} = useCurrentUser();
    const {role} = useUserRole();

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

    const deleteTeam = useDeleteTeam(
        () => {
            Toast.show({
                type: "success",
                text1: "Éxito",
                text2: "Equipo eliminado",
            });
        },
        (error) => {
            Toast.show({
                type: "error",
                text1: "Error",
                text2: error.message || "No se pudo eliminar el equipo",
            });
        },
    );

    const handleDelete = (teamId: number) => {
        if (!institutionId) {
            return;
        }

        deleteTeam.mutate({
            institutionId,
            teamId
        });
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
                // Primary: name | Secondary: role
                const nameComparison = a.name.localeCompare(b.name);
                if (nameComparison !== 0) {
                    comparison = nameComparison;
                } else {
                    const roleOrder = { CREATOR: 0, ADMIN: 1, MEMBER: 2 };
                    comparison =
                        roleOrder[a.role as keyof typeof roleOrder] -
                        roleOrder[b.role as keyof typeof roleOrder];
                }
            } else if (sortBy === "role") {
                // Primary: role | Secondary: name
                const roleOrder = { CREATOR: 0, ADMIN: 1, MEMBER: 2 };
                const roleComparison =
                    roleOrder[a.role as keyof typeof roleOrder] -
                    roleOrder[b.role as keyof typeof roleOrder];

                if (roleComparison !== 0) {
                    comparison = roleComparison;
                } else {
                    comparison = a.name.localeCompare(b.name);
                }
            }


            return sortOrder === "asc" ? comparison : -comparison;
        });
    }, [members, sortBy, sortOrder]);

    const isAdmin = (role === "CREATOR" || role === "ADMIN")

    return (
        <ThemedView style={tw`flex-1 pt-10`}>
            <View style={tw`flex-1 px-6`}>
                {/* Institution Name Header */}
                <View style={tw`flex-row items-center justify-between mb-6`}>
                    <ThemedText type="title" style={tw`mr-3`}>
                        {institution?.name || "Cargando..."}
                    </ThemedText>
                    {isAdmin && (
                        <Pressable onPress={handleEditPress}>
                            <IconSymbol name="pencil" size={24} color={theme.primary}/>
                        </Pressable>
                    )}
                </View>

                {/* Divider */}
                <View style={[tw`h-px mb-6`, {backgroundColor: theme.inputBorder}]}/>

                {/* Tabs */}
                <View style={tw`mb-6`}>
                    <View style={tw`flex-row items-center`}>
                        <Pressable
                            onPress={() => setActiveTab("institution")}
                            style={tw`flex-1 items-center`}
                        >
                            <ThemedText type="headline_03">
                                Institución
                            </ThemedText>
                        </Pressable>

                        {/* Vertical Divider */}
                        <View style={[tw`h-12 w-px mx-4`, {backgroundColor: theme.inputBorder}]}/>

                        <Pressable
                            onPress={() => setActiveTab("team")}
                            style={tw`flex-1 items-center`}
                        >
                            <ThemedText type="headline_03">Equipos</ThemedText>
                        </Pressable>
                    </View>

                    {/* Underlines */}
                    <View style={tw`flex-row`}>
                        <View style={tw`flex-1`}>
                            <View style={tw`h-0.5 w-full mt-2`}>
                                {activeTab === "institution" && (
                                    <View style={[tw`h-0.5 w-full`, {backgroundColor: theme.primary}]}/>
                                )}
                            </View>
                        </View>

                        {/* Spacer for vertical divider */}
                        <View style={tw`w-px mx-4`}/>

                        <View style={tw`flex-1`}>
                            <View style={tw`h-0.5 w-full mt-2`}>
                                {activeTab === "team" && (
                                    <View style={[tw`h-0.5 w-full`, {backgroundColor: theme.primary}]}/>
                                )}
                            </View>
                        </View>
                    </View>
                </View>

                {/* Tab Content */}
                <View style={tw`flex-1`}>
                    {activeTab === "institution" ? (
                        <View style={tw`flex-1`}>
                            {/* Members Title with Sort and Invitations Link */}
                            <View style={tw`flex-row items-center justify-between mb-4`}>
                                <ThemedText type="subtitle" style={tw`font-bold`}>
                                    Miembros
                                </ThemedText>
                                <View style={tw`flex-row items-center`}>
                                    {isAdmin &&
                                        <Pressable
                                            onPress={() =>
                                                router.push({
                                                    pathname: "/institution/manage-invitations",
                                                    params: {
                                                        institutionId
                                                    },
                                                })
                                            }
                                            style={tw`px-2`}
                                        >
                                            <IconSymbol
                                                name="envelope.fill"
                                                size={20}
                                                color={theme.primary}
                                            />
                                        </Pressable>
                                    }
                                    <Pressable onPress={handleSortPress} style={tw`px-2`}>
                                        <IconSymbol
                                            name="line.3.horizontal.decrease"
                                            size={20}
                                            color={theme.icon}
                                        />
                                    </Pressable>
                                </View>
                            </View>

                            {/* Members List */}
                            {isLoadingMembers ? (
                                <ThemedLoader/>
                            ) : membersError ? (
                                <View style={tw`flex-1 justify-center items-center`}>
                                    <ThemedText type="error" style={tw`text-center`}>
                                        Error al cargar los miembros
                                    </ThemedText>
                                </View>
                            ) : members && members.length > 0 ? (
                                <View style={tw`flex-1`}>
                                    <FlatList
                                        data={sortedMembers}
                                        keyExtractor={(item) => item.userId.toString()}
                                        renderItem={({item}) => (
                                            <MemberItem
                                                userId={item.userId}
                                                role={item.role}
                                                name={item.name}
                                                birthDate={item.birthDate}
                                                institutionId={institutionId || 0}
                                                currentUserRole={role}
                                                currentUserId={currentUser?.id}
                                            />
                                        )}
                                        showsVerticalScrollIndicator={false}
                                        contentContainerStyle={tw``}
                                    />
                                </View>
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
                                <ThemedLoader/>
                            ) : teamsError ? (
                                <View style={tw`flex-1 justify-center items-center`}>
                                    <ThemedText type="error" style={tw`text-center`}>
                                        Error al cargar los equipos
                                    </ThemedText>
                                </View>
                            ) : teams && teams.length > 0 ? (
                                <FlatList
                                    data={teams.sort((a,b) => a.name.localeCompare(b.name))}
                                    keyExtractor={(item) => item.id.toString()}
                                    renderItem={({item}) => (
                                        <ThemedTeamCard
                                            teamName={item.name}
                                            onPress={() => handleTeamPress(item.id)}
                                            onDelete={isAdmin ? () => handleDelete(item.id) : undefined}
                                        />
                                    )}
                                    showsVerticalScrollIndicator={false}
                                    contentContainerStyle={tw`pt-4 pb-20`}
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
                {activeTab === "team" &&
                    isAdmin && (
                        <Pressable
                            onPress={handleCreateTeamPress}
                            style={[
                                {backgroundColor: theme.primary},
                                tw`absolute bottom-6 right-6 rounded-full p-4 shadow-lg`,
                            ]}
                        >
                            <IconSymbol name="plus" size={28} color={theme.onPrimary}/>
                        </Pressable>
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
                    onRequestClose={() => setShowSortModal(false)}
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
        </ThemedView>
    );
}
