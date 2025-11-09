import {
  ActivityIndicator,
  TouchableOpacity,
  useColorScheme,
  View,
  FlatList,
  Modal,
  SafeAreaView,
} from "react-native";
import tw from "twrnc";
import { ThemedText } from "../shared/ThemedText";
import { MaterialIcons } from "@expo/vector-icons";
import { AssignmentDto, EventDto } from "@/api/types";
import { Colors } from "@/constants/Colors";
import { ThemedButton } from "../match-input/ThemedMatchComponents";
import { ThemedView } from "../shared/ThemedView";
import { EventCard } from "./EventCard";

interface ReviewModalProps {
  registeredEvents: EventDto[];
  ourPlayers: AssignmentDto[];
  setShowReviewModal: (show: boolean) => void;
  isLoadingEvents: boolean;
  deleteEvent: (eventId: number, clientId?: number) => void;
  editEvent: (event: EventDto) => void;
  finishMatch: () => void;
  visible: boolean;
}

export default function ReviewModal({
  registeredEvents,
  ourPlayers,
  setShowReviewModal,
  isLoadingEvents,
  deleteEvent,
  editEvent,
  finishMatch,
  visible,
}: ReviewModalProps) {
  const colorScheme = useColorScheme();
  const theme = Colors[colorScheme ?? "dark"];

  return (
    <Modal
      visible={visible}
      animationType="slide"
      presentationStyle="fullScreen"
      onRequestClose={() => setShowReviewModal(false)}
    >
      <ThemedView style={tw`flex-1`}>
        <SafeAreaView style={tw`flex-1`}>
          {/* Header */}
          <View
            style={[
              tw`px-6 py-3`,
              { backgroundColor: theme.card, borderColor: theme.icon },
            ]}
          >
            <View
              style={tw`flex-row items-center justify-center relative py-5 w-full`}
            >
              <TouchableOpacity
                style={tw`absolute left-0`}
                onPress={() => setShowReviewModal(false)}
              >
                <MaterialIcons name="close" size={24} color={theme.onBackground} />
              </TouchableOpacity>
              <ThemedText type="headline_02" style={tw`text-center`}>
                Eventos Registrados
              </ThemedText>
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
                <ThemedText
                  type={"body_01"}
                  style={tw`text-lg mt-4 opacity-60`}
                >
                  Cargando eventos...
                </ThemedText>
              </View>
            ) : registeredEvents.length === 0 ? (
              <View style={tw` justify-center items-center py-20 flex-1`}>
                <MaterialIcons name="event-note" size={64} color={theme.icon} />
                <ThemedText
                  type={"body_01"}
                  style={tw`text-lg mt-4 opacity-60`}
                >
                  No hay eventos registrados
                </ThemedText>
                <ThemedView style={tw`flex-1 mt-6`}>
                  <ThemedButton
                    onPress={() => setShowReviewModal(false)}
                    title="Agregar Primer Evento"
                    variant="primary"
                    style={tw`rounded-xl py-3`}
                  />
                </ThemedView>
              </View>
            ) : (
              <View style={tw`flex-1`}>
                <FlatList
                  data={registeredEvents.sort(
                    (a: EventDto, b: EventDto) =>
                      a.clockSeconds - b.clockSeconds,
                  )}
                  keyExtractor={(item) => item.id.toString()}
                  renderItem={({ item }) => (
                    <EventCard
                      event={item}
                      ourPlayers={ourPlayers}
                      deleteEvent={deleteEvent}
                      editEvent={editEvent}
                    />
                  )}
                  showsVerticalScrollIndicator={false}
                  contentContainerStyle={tw`py-4 pb-24`}
                />

                {/* Floating Submit Button */}
                <ThemedView
                  style={tw`flex-1 absolute bottom-0 left-0 right-0 p-4`}
                >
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
