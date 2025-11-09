import { ActivityIndicator, TouchableOpacity, useColorScheme, View, Text, FlatList, Modal, SafeAreaView } from "react-native";
import tw from "twrnc";
import { ThemedText } from "../shared/ThemedText";
import { MaterialIcons } from "@expo/vector-icons";
import { EventDto, EventKind } from "@/api/types";
import { Colors } from "@/constants/Colors";
import { ThemedButton } from "../match-input/ThemedMatchComponents";
import { ThemedCard } from "../shared/ThemedCard";
import { ThemedView } from "../shared/ThemedView";

interface ReviewModalProps {
  registeredEvents: EventDto[];
  setShowReviewModal: (show: boolean) => void;
  isLoadingEvents: boolean;
  formatTime: (seconds: number) => string;
  deleteEvent: (eventId: number, clientId?: number) => void;
  editEvent: (event: EventDto) => void;
  finishMatch: () => void;
  eventKindLabels: Record<EventKind, string>;
  getEventSummary: (event: EventDto) => string;
  visible: boolean;
}

export default function ReviewModal({ registeredEvents, setShowReviewModal, isLoadingEvents, formatTime, deleteEvent, editEvent, finishMatch, eventKindLabels, getEventSummary, visible }: ReviewModalProps) {
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? 'dark'];

  return (
    <Modal
      visible={visible}
      animationType="slide"
      presentationStyle="fullScreen"
    >
      <ThemedView style={tw`flex-1`}>
        <SafeAreaView style={tw`flex-1`}>
          {/* Header */}
          <View style={[tw`border-b-2 px-6 py-3`, { backgroundColor: theme.card, borderColor: theme.icon }]}>
            <View style={tw`flex-row items-center justify-center relative py-5 w-full`}>
              <TouchableOpacity style={tw`absolute left-0`} onPress={() => setShowReviewModal(false)}>
                <MaterialIcons name="close" size={24} color="#22c55e" />
              </TouchableOpacity>
              <ThemedText type="headline_02" style={tw`text-center`}>
                Eventos Registrados
              </ThemedText>
              <TouchableOpacity style={tw`absolute right-0`} onPress={() => setShowReviewModal(false)}>
                <Text style={tw`text-green-500 font-semibold`}>+ Agregar</Text>
              </TouchableOpacity>
            </View>
            <ThemedText type="subtitle" style={tw`text-center my-2 opacity-70`}>
              {registeredEvents.length} evento(s) registrado(s)
            </ThemedText>
          </View>

          {/* Content */}
          <View style={tw`flex-1`}>
            {isLoadingEvents ? (
              <View style={tw`flex-1 justify-center items-center py-20`}>
                <ActivityIndicator size="large" color="#22c55e" />
                <ThemedText type={"body_01"} style={tw`text-lg mt-4 opacity-60`}>Cargando eventos...</ThemedText>
              </View>
            ) : registeredEvents.length === 0 ? (
              <View style={tw` justify-center items-center py-20 flex-1`}>
                <MaterialIcons name="event-note" size={64} color={theme.icon} />
                <ThemedText type={"body_01"} style={tw`text-lg mt-4 opacity-60`}>No hay eventos registrados</ThemedText>
                <ThemedView style={tw`flex-1 mt-6`}>
                  <ThemedButton
                    onPress={() => setShowReviewModal(false)}
                    title="Agregar Primer Evento"
                    variant="primary"
                    style={tw`rounded-xl py-3` }
                  />
                </ThemedView>
              </View>
            ) : (
              <View style={tw`flex-1`}>
                <FlatList
                  data={registeredEvents.sort((a: EventDto, b: EventDto) => a.clockSeconds - b.clockSeconds)}
                  keyExtractor={(item) => item.id.toString()}
                  renderItem={({ item }) => (
                    <ThemedCard style={tw`mb-3 mx-4`}>
                      <View style={tw`flex-row items-start justify-between`}>
                        <View style={tw`flex-1 mr-3`}>
                          <View style={tw`flex-row items-center mb-2`}>
                            <View style={tw`${
                              item.kind === 'SHOT' ? 'bg-blue-600' :
                              item.kind === 'SANCTION' ? 'bg-red-600' :
                              item.kind === 'FOUL' ? 'bg-orange-600' :
                              item.kind === 'SUBSTITUTION' ? 'bg-green-600' :
                              item.kind === 'TURNOVER' ? 'bg-purple-600' :
                              item.kind === 'TIMEOUT' ? 'bg-yellow-600' :
                              'bg-teal-600'
                            } rounded px-2 py-1 mr-2`}>
                              <Text style={tw`text-white text-xs font-bold`}>
                                {formatTime(item.clockSeconds)}
                              </Text>
                            </View>
                            <ThemedText type={"body_01"} style={tw`text-base`}>
                              {eventKindLabels[item.kind]}
                            </ThemedText>
                          </View>
                          <ThemedText type={"body_01_sm"} style={tw`opacity-70`}>
                            {getEventSummary(item)}
                          </ThemedText>
                        </View>
                        <View style={tw`flex-row`}>
                          <TouchableOpacity
                            onPress={() => editEvent(item)}
                            style={tw`bg-blue-600 rounded-lg p-2 mr-2`}
                          >
                            <MaterialIcons name="edit" size={20} color="white" />
                          </TouchableOpacity>
                          <TouchableOpacity
                            onPress={() => {
                              if (item.id < 0) {
                                deleteEvent(item.id, item.clientId)
                              } else {
                                deleteEvent(item.id)
                              }
                            }}
                            style={tw`bg-red-600 rounded-lg p-2`}
                          >
                            <MaterialIcons name="delete" size={20} color="white" />
                          </TouchableOpacity>
                        </View>
                      </View>
                    </ThemedCard>
                  )}
                  showsVerticalScrollIndicator={false}
                  contentContainerStyle={tw`py-4 pb-24`}
                />

                {/* Floating Submit Button */}
                <ThemedView style={tw`flex-1 absolute bottom-0 left-0 right-0 p-4 border-t-2`}>
                  <ThemedButton
                    onPress={finishMatch}
                    title="Terminar Partido"
                    variant="primary"
                    style={tw`rounded-xl py-3`}
                  />
                </ThemedView>
              </View>
            )}
          </View>
        </SafeAreaView>
      </ThemedView>
    </Modal>
  );
}
