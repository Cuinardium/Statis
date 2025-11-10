import React, { useState } from "react";
import { ScrollView, View, Pressable } from "react-native";
import { useColorScheme } from "react-native";
import tw from "twrnc";
import Toast from "react-native-toast-message";

import { ThemedText } from "@/components/shared/ThemedText";
import { ThemedView } from "@/components/shared/ThemedView";
import { useTrainings } from "@/hooks/trainings.hooks";
import TrainingRow from "@/components/trainings/TrainingRow";
import { Colors } from "@/constants/Colors";
import { useUserRole } from "@/hooks/institution-members.hooks";
import { useUserInstitution } from "@/hooks/institutions.hooks";
import { useTeamsByInstitution } from "@/hooks/teams.hooks";
import { useCreateTrainingTemplate } from "@/hooks/training-templates.hooks";
import { CreateTrainingTemplateRequest } from "@/api/types";
import { CreateTrainingTemplateModal } from "@/components/trainings/CreateTrainingTemplateModal";
import { IconSymbol } from "@/components/ui/IconSymbol";
import {ThemedLoader} from "@/components/shared/ThemedLoader";
import {parseDateFromString, parseLocalDate, parseLocalDateTime} from "@/utils/dateUtils";

export default function TrainingScreen() {
  const colorScheme = useColorScheme();
  const themeColors = Colors[colorScheme ?? "light"];

  const [isTemplateModalVisible, setTemplateModalVisible] = useState(false);
  const [modalError, setModalError] = useState<string | null>(null);

  const { data: trainingsData, isLoading: isLoadingTrainings } = useTrainings();
  const trainings = trainingsData ?? [];

  const { role, isLoading: isLoadingRole } = useUserRole();
  const isAdmin = role === "ADMIN" || role === "CREATOR";

  const { institutionId } = useUserInstitution();
  const { data: teamsData, isLoading: isLoadingTeams } =
    useTeamsByInstitution(institutionId);

  const createTemplate = useCreateTrainingTemplate(
    () => {
      Toast.show({
        type: "success",
        text1: "Entrenamiento creado",
      });
      setTemplateModalVisible(false);
      setModalError(null);
    },
    (error) => {
      setModalError(error.message ?? "No se pudo crear el entrenamiento.");
    },
  );

  const handleSubmitTemplate = (payload: CreateTrainingTemplateRequest) => {
    setModalError(null);
    createTemplate.mutate(payload);
  };

  return (
      <ThemedView style={tw`flex-1 w-full px-5 pt-12 flex-col justify-between`}>
        <ThemedText type="title">Entrenamientos</ThemedText>
          {isLoadingTrainings ? (
              <View style={tw`flex-1 items-center justify-center`}>
                  <ThemedLoader message={"Cargando entrenamientos..."}/>
              </View>
          ) : (
        <ScrollView
          showsVerticalScrollIndicator={false}
          style={tw`flex-1 w-full`}
        >
            {
            (() => {
              const today = new Date();
              today.setHours(0, 0, 0, 0);
              const monthFormatter = new Intl.DateTimeFormat("es-ES", {
                month: "long",
              });

              const sortedTrainings = [...trainings].sort(
                (a, b) =>
                  new Date(a.date).getTime() - new Date(b.date).getTime(),
              );

              const filteredTrainings = sortedTrainings.filter((training) => {
                const trainingDate = parseLocalDate(training.date);
                trainingDate.setHours(0, 0, 0, 0);
                return trainingDate.getTime() >= today.getTime();
              });

              const monthGroupsMap = new Map<
                string,
                {
                  key: string;
                  label: string;
                  monthStart: number;
                  trainings: typeof trainings;
                }
              >();

              filteredTrainings.forEach((training) => {
                const trainingDate = parseLocalDate(training.date);
                if (Number.isNaN(trainingDate.getTime())) {
                  return;
                }

                const monthKey = `${trainingDate.getFullYear()}-${String(
                  trainingDate.getMonth() + 1,
                ).padStart(2, "0")}`;

                if (!monthGroupsMap.has(monthKey)) {
                  monthGroupsMap.set(monthKey, {
                    key: monthKey,
                    label: monthFormatter.format(trainingDate),
                    monthStart: new Date(
                      trainingDate.getFullYear(),
                      trainingDate.getMonth(),
                      1,
                    ).getTime(),
                    trainings: [],
                  });
                }

                monthGroupsMap.get(monthKey)!.trainings.push(training);
              });

              const monthGroups = Array.from(monthGroupsMap.values()).sort(
                (a, b) => a.monthStart - b.monthStart,
              );

              const upcomingTraining = filteredTrainings.find((training) => {
                const trainingDate = parseLocalDate(training.date)
                trainingDate.setHours(0, 0, 0, 0);
                return trainingDate.getTime() >= today.getTime();
              });

              const upcomingMonthKey = upcomingTraining
                ? `${parseLocalDate(upcomingTraining.date).getFullYear()}-${String(
                    parseLocalDate(upcomingTraining.date).getMonth() + 1,
                  ).padStart(2, "0")}`
                : undefined;

              const currentMonthIndex =
                upcomingMonthKey !== undefined
                  ? monthGroups.findIndex(
                      (group) => group.key === upcomingMonthKey,
                    )
                  : -1;

              const orderedMonthGroups =
                currentMonthIndex > 0
                  ? [
                      monthGroups[currentMonthIndex],
                      ...monthGroups.slice(currentMonthIndex + 1),
                      ...monthGroups.slice(0, currentMonthIndex),
                    ]
                  : monthGroups;

              if (!orderedMonthGroups.length) {
                return (
                  <ThemedText type="body_01" style={tw`pt-2`}>
                    No hay entrenamientos programados.
                  </ThemedText>
                );
              }

                const listContent = orderedMonthGroups.map((group) => (
                <React.Fragment key={group.key}>
                  <ThemedText type="subtitle" style={tw`my-2 font-semibold`}>
                    {group.label.charAt(0).toUpperCase() + group.label.slice(1)}
                  </ThemedText>
                  <View style={tw`gap-4`}>
                    {group.trainings.map((training) => (
                      <TrainingRow key={training.id} training={training} />
                    ))}
                  </View>
                </React.Fragment>
              ));

              // View with padding so that the FAB does not cover card
              return (
                <>
                    {listContent}
                    <View style={tw`pb-20`}/>
                </>
              );
            })()}
        </ScrollView>
          )}
        {isAdmin && !isLoadingRole ? (
          <>
            <Pressable
              onPress={() => setTemplateModalVisible(true)}
              style={[
                { backgroundColor: themeColors.primary },
                tw`absolute bottom-6 right-6 rounded-full p-4 shadow-lg`,
              ]}
            >
              <IconSymbol name="plus" size={28} color={themeColors.onPrimary}/>
            </Pressable>

            <CreateTrainingTemplateModal
              visible={isTemplateModalVisible}
              onClose={() => {
                setTemplateModalVisible(false);
                setModalError(null);
              }}
              teams={teamsData}
              isSubmitting={createTemplate.isPending}
              onSubmit={handleSubmitTemplate}
              errorMessage={modalError}
              isLoadingTeams={isLoadingTeams}
            />
          </>
        ) : null}
      </ThemedView>
  );
}
