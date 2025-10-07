import React, { useState, useEffect, useRef } from 'react';
import { View, Text, TouchableOpacity, ScrollView, Alert } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useRouter } from 'expo-router';
import tw from 'twrnc';
import { IconSymbol } from '@/components/ui/IconSymbol';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';

// Player type
type Player = {
  number: number;
  name: string;
};

export default function MatchInputScreen() {
  const router = useRouter();
  
  // Timer state
  const [seconds, setSeconds] = useState(0);
  const [isRunning, setIsRunning] = useState(false);
  const intervalRef = useRef<number | null>(null);
  
  // Half duration state (in minutes)
  const [halfDuration, setHalfDuration] = useState<20 | 25 | 30>(20);
  
  // Score state
  const [homeScore, setHomeScore] = useState(0);
  const [awayScore, setAwayScore] = useState(0);

  // Players state (mock data for now)
  const [fieldedPlayers, setFieldedPlayers] = useState<Player[]>([
    { number: 1, name: 'Jugador 1' },
    { number: 2, name: 'Jugador 2' },
    { number: 3, name: 'Jugador 3' },
    { number: 4, name: 'Jugador 4' },
    { number: 5, name: 'Jugador 5' },
    { number: 6, name: 'Jugador 6' },
    { number: 7, name: 'Jugador 7' },
  ]);

  const [benchPlayers, setBenchPlayers] = useState<Player[]>([
    { number: 8, name: 'Jugador 8' },
    { number: 9, name: 'Jugador 9' },
    { number: 10, name: 'Jugador 10' },
    { number: 11, name: 'Jugador 11' },
    { number: 12, name: 'Jugador 12' },
  ]);

  // Substitution state
  const [selectedFieldedPlayer, setSelectedFieldedPlayer] = useState<Player | null>(null);
  const [selectedBenchPlayer, setSelectedBenchPlayer] = useState<Player | null>(null);

  // Event registration state
  const [selectedGoalSection, setSelectedGoalSection] = useState<number | null>(null);
  const [selectedCourtSection, setSelectedCourtSection] = useState<number | null>(null);
  const [selectedEvent, setSelectedEvent] = useState<string | null>(null);
  const [pendingShot, setPendingShot] = useState(false);

  // Timer logic - runs at 4x speed (updates every 0.25s to show all seconds)
  useEffect(() => {
    if (isRunning) {
      intervalRef.current = setInterval(() => {
        setSeconds((prev) => prev + 1);
      }, 250); // 250ms = 0.25s, so 4 updates per second = 4x speed
    } else {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
        intervalRef.current = null;
      }
    }

    return () => {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
      }
    };
  }, [isRunning]);

  // Format time as mm:ss
  const formatTime = (totalSeconds: number): string => {
    const mins = Math.floor(totalSeconds / 60);
    const secs = totalSeconds % 60;
    return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
  };

  // Timer controls
  const toggleTimer = () => {
    setIsRunning(!isRunning);
  };

  const adjustTime = (amount: number) => {
    setSeconds((prev) => Math.max(0, prev + amount));
  };

  // Half duration toggle
  const toggleHalfDuration = () => {
    setHalfDuration((prev) => {
      if (prev === 20) return 25;
      if (prev === 25) return 30;
      return 20;
    });
  };

  // Substitution handler
  const handleSubstitution = () => {
    if (!selectedFieldedPlayer || !selectedBenchPlayer) {
      Alert.alert('Error', 'Por favor selecciona un jugador en campo y uno en banca');
      return;
    }

    // Pause timer
    setIsRunning(false);

    // Perform substitution
    setFieldedPlayers((prev) => 
      prev.map((p) => p.number === selectedFieldedPlayer.number ? selectedBenchPlayer : p)
    );
    setBenchPlayers((prev) => 
      prev.map((p) => p.number === selectedBenchPlayer.number ? selectedFieldedPlayer : p)
    );

    Alert.alert(
      'Cambio Registrado', 
      `Sale: ${selectedFieldedPlayer.name} (#${selectedFieldedPlayer.number})\nEntra: ${selectedBenchPlayer.name} (#${selectedBenchPlayer.number})`
    );

    // Reset selection
    setSelectedFieldedPlayer(null);
    setSelectedBenchPlayer(null);
  };

  // Event handler
  const handleEventClick = (event: string) => {
    // Pause timer
    setIsRunning(false);

    if (event === 'Tiro') {
      if (pendingShot) {
        // Second click - it's a goal
        setSelectedEvent('Gol');
        setPendingShot(false);
        
        // Update score if goal section and court section selected
        if (selectedGoalSection !== null && selectedCourtSection !== null) {
          setHomeScore((prev) => prev + 1);
          Alert.alert('¡Gol!', `Registrado en zona ${selectedGoalSection + 1} desde sector ${selectedCourtSection + 1}`);
          resetEventSelection();
        }
      } else {
        // First click - pending shot
        setSelectedEvent(event);
        setPendingShot(true);
      }
    } else {
      setSelectedEvent(event);
      setPendingShot(false);
      
      if (selectedCourtSection !== null) {
        Alert.alert(
          'Evento Registrado',
          `${event} - Tiempo: ${formatTime(seconds)} - Sector: ${selectedCourtSection + 1}`
        );
        resetEventSelection();
      }
    }
  };

  const resetEventSelection = () => {
    setSelectedGoalSection(null);
    setSelectedCourtSection(null);
    setSelectedEvent(null);
    setPendingShot(false);
  };

  return (
    <SafeAreaView style={tw`flex-1 bg-black`}>
      {/* Sticky Score Header */}
      <View style={tw`bg-gray-900 border-b-2 border-gray-700 px-6 py-3`}>
        <View style={tw`flex-row items-center justify-between`}>
          {/* Back button */}
          <TouchableOpacity onPress={() => router.back()}>
            <IconSymbol name="chevron.left" size={24} color="#22c55e" />
          </TouchableOpacity>

          {/* Score Display */}
          <View style={tw`flex-row items-center`}>
            <View style={tw`items-center`}>
              <Text style={tw`text-gray-400 text-xs mb-1`}>Local</Text>
              <Text style={tw`text-white text-3xl font-bold`}>
                {homeScore}
              </Text>
            </View>

            <Text style={tw`text-gray-500 text-2xl font-bold mx-6`}>-</Text>

            <View style={tw`items-center`}>
              <Text style={tw`text-gray-400 text-xs mb-1`}>Visitante</Text>
              <Text style={tw`text-white text-3xl font-bold`}>
                {awayScore}
              </Text>
            </View>
          </View>

          {/* Timer Display */}
          <View style={tw`flex-row items-center`}>
            <Text style={tw`text-white text-2xl font-bold font-mono mr-2`}>
              {formatTime(seconds)}
            </Text>
            <TouchableOpacity
              onPress={toggleHalfDuration}
              style={tw`bg-gray-700 px-2 py-1 rounded`}
            >
              <Text style={tw`text-green-500 text-xs font-semibold`}>
                {halfDuration}m
              </Text>
            </TouchableOpacity>
          </View>
        </View>
      </View>

      {/* Scrollable Content */}
      <ScrollView style={tw`flex-1`} showsVerticalScrollIndicator={false}>
        <View style={tw`px-6 py-4`}>
          {/* Timer Controls */}
          <View style={tw`bg-gray-800 rounded-xl p-3 mb-4`}>
            <View style={tw`flex-row items-center justify-center`}>
              <TouchableOpacity
                onPress={() => adjustTime(-10)}
                style={tw`bg-gray-700 w-10 h-10 rounded-full items-center justify-center`}
              >
                <MaterialIcons name="replay-10" size={20} color="#22c55e" />
              </TouchableOpacity>

              <TouchableOpacity
                onPress={toggleTimer}
                style={tw`bg-green-600 w-14 h-14 rounded-full items-center justify-center mx-4`}
              >
                <MaterialIcons 
                  name={isRunning ? 'pause' : 'play-arrow'} 
                  size={32} 
                  color="white" 
                />
              </TouchableOpacity>

              <TouchableOpacity
                onPress={() => adjustTime(10)}
                style={tw`bg-gray-700 w-10 h-10 rounded-full items-center justify-center`}
              >
                <MaterialIcons name="forward-10" size={20} color="#22c55e" />
              </TouchableOpacity>
            </View>
          </View>

        {/* Substitution Section */}
        <View style={tw`bg-gray-800 rounded-xl p-4 mb-6`}>
          <Text style={tw`text-white text-xl font-bold mb-4`}>Sustitución</Text>
          
          <View style={tw`flex-row`}>
            {/* Left side: Fielded Players */}
            <View style={tw`flex-1 mr-3`}>
              <Text style={tw`text-gray-400 text-sm mb-2`}>Jugador en Campo</Text>
              
              <ScrollView style={tw`max-h-48`} showsVerticalScrollIndicator={false}>
                {fieldedPlayers.map((player) => (
                  <TouchableOpacity
                    key={player.number}
                    onPress={() => setSelectedFieldedPlayer(player)}
                    style={tw`bg-gray-700 rounded-lg p-3 mb-2 ${
                      selectedFieldedPlayer?.number === player.number ? 'border-2 border-green-500' : ''
                    }`}
                  >
                    <Text style={tw`text-white font-semibold`}>
                      #{player.number} {player.name}
                    </Text>
                  </TouchableOpacity>
                ))}
              </ScrollView>

              {/* Cambio Button */}
              <TouchableOpacity
                onPress={handleSubstitution}
                disabled={!selectedFieldedPlayer || !selectedBenchPlayer}
                style={tw`bg-green-600 rounded-lg py-3 mt-3 ${
                  !selectedFieldedPlayer || !selectedBenchPlayer ? 'opacity-50' : ''
                }`}
              >
                <Text style={tw`text-white text-center font-bold text-lg`}>Cambio</Text>
              </TouchableOpacity>
            </View>

            {/* Right side: Bench Players */}
            <View style={tw`flex-1 ml-3`}>
              <Text style={tw`text-gray-400 text-sm mb-2`}>Banca</Text>
              
              <View style={tw`flex-row flex-wrap`}>
                {benchPlayers.map((player) => (
                  <TouchableOpacity
                    key={player.number}
                    onPress={() => setSelectedBenchPlayer(player)}
                    style={tw`bg-gray-700 rounded-lg w-16 h-16 items-center justify-center m-1 ${
                      selectedBenchPlayer?.number === player.number ? 'border-2 border-green-500' : ''
                    }`}
                  >
                    <Text style={tw`text-white text-2xl font-bold`}>
                      {player.number}
                    </Text>
                  </TouchableOpacity>
                ))}
              </View>
            </View>
          </View>
        </View>

          {/* Event Registration Section */}
          <View style={tw`bg-gray-800 rounded-xl p-4 mb-4`}>
            <Text style={tw`text-white text-xl font-bold mb-4`}>Registro de Eventos</Text>
            
            {/* Current Selection Indicator */}
            {(selectedEvent || selectedCourtSection !== null || selectedGoalSection !== null) && (
              <View style={tw`bg-green-900 border border-green-500 rounded-lg p-3 mb-4`}>
                <Text style={tw`text-green-400 font-bold mb-1`}>Registrando:</Text>
                {selectedEvent && (
                  <Text style={tw`text-white`}>
                    • Evento: {selectedEvent} {pendingShot && '(Click en Tiro nuevamente para GOL)'}
                  </Text>
                )}
                {selectedCourtSection !== null && (
                  <Text style={tw`text-white`}>• Sector de área: {selectedCourtSection + 1}</Text>
                )}
                {selectedGoalSection !== null && (
                  <Text style={tw`text-white`}>• Zona de portería: {selectedGoalSection + 1}</Text>
                )}
                <TouchableOpacity 
                  onPress={resetEventSelection}
                  style={tw`bg-red-600 rounded-lg py-2 mt-2`}
                >
                  <Text style={tw`text-white text-center font-semibold`}>Cancelar</Text>
                </TouchableOpacity>
              </View>
            )}

            {/* Goal Sections (8 sections) - Styled as a Goal */}
            <View style={tw`mb-6`}>
              <Text style={tw`text-gray-400 text-sm mb-2`}>Portería (8 zonas)</Text>
              <View style={tw`items-center`}>
                {/* Goal frame */}
                <View style={tw`border-4 border-white rounded-lg p-1 bg-gray-900`}>
                  {/* Top row - 4 sections */}
                  <View style={tw`flex-row`}>
                    {[0, 1, 2, 3].map((section) => (
                      <TouchableOpacity
                        key={section}
                        onPress={() => setSelectedGoalSection(section)}
                        style={tw`w-18 h-14 border border-gray-600 items-center justify-center ${
                          selectedGoalSection === section ? 'bg-green-500' : 'bg-gray-800'
                        }`}
                      >
                        <Text style={tw`${selectedGoalSection === section ? 'text-white' : 'text-gray-400'} font-bold text-lg`}>
                          {section + 1}
                        </Text>
                      </TouchableOpacity>
                    ))}
                  </View>
                  {/* Bottom row - 4 sections */}
                  <View style={tw`flex-row`}>
                    {[4, 5, 6, 7].map((section) => (
                      <TouchableOpacity
                        key={section}
                        onPress={() => setSelectedGoalSection(section)}
                        style={tw`w-18 h-14 border border-gray-600 items-center justify-center ${
                          selectedGoalSection === section ? 'bg-green-500' : 'bg-gray-800'
                        }`}
                      >
                        <Text style={tw`${selectedGoalSection === section ? 'text-white' : 'text-gray-400'} font-bold text-lg`}>
                          {section + 1}
                        </Text>
                      </TouchableOpacity>
                    ))}
                  </View>
                </View>
              </View>
            </View>

            {/* Court Sections (5 sections) - Styled as Pie Slices */}
            <View style={tw`mb-4`}>
              <Text style={tw`text-gray-400 text-sm mb-2`}>Área de Balonmano (5 sectores)</Text>
              <View style={tw`items-center`}>
                {/* Semicircle representation with pie slices */}
                <View style={tw`w-72 h-36`}>
                  {/* Goal line at the top (center) */}
                  <View style={tw`h-1 bg-white w-full mb-0`} />
                  
                  {/* Background semicircle with border */}
                  <View style={tw`relative h-36 w-72 border-4 border-white border-t-0 rounded-b-full overflow-hidden bg-gray-900`}>
                    {/* Pie slices as flex sections */}
                    <View style={tw`flex-row h-full`}>
                      {/* Section 1 - Far Left */}
                      <TouchableOpacity
                        onPress={() => setSelectedCourtSection(0)}
                        style={tw`flex-1 items-center justify-start pt-4 ${
                          selectedCourtSection === 0 ? 'bg-green-500/70' : 'bg-transparent'
                        }`}
                      >
                        <Text style={tw`${selectedCourtSection === 0 ? 'text-white' : 'text-gray-300'} font-bold text-lg`}>
                          1
                        </Text>
                      </TouchableOpacity>

                      {/* Divider from goal line center */}
                      <View style={tw`w-0.5 bg-white h-full`} />

                      {/* Section 2 - Left */}
                      <TouchableOpacity
                        onPress={() => setSelectedCourtSection(1)}
                        style={tw`flex-1 items-center justify-start pt-4 ${
                          selectedCourtSection === 1 ? 'bg-green-500/70' : 'bg-transparent'
                        }`}
                      >
                        <Text style={tw`${selectedCourtSection === 1 ? 'text-white' : 'text-gray-300'} font-bold text-lg`}>
                          2
                        </Text>
                      </TouchableOpacity>

                      {/* Divider from goal line center */}
                      <View style={tw`w-0.5 bg-white h-full`} />

                      {/* Section 3 - Center */}
                      <TouchableOpacity
                        onPress={() => setSelectedCourtSection(2)}
                        style={tw`flex-1 items-center justify-start pt-4 ${
                          selectedCourtSection === 2 ? 'bg-green-500/70' : 'bg-transparent'
                        }`}
                      >
                        <Text style={tw`${selectedCourtSection === 2 ? 'text-white' : 'text-gray-300'} font-bold text-lg`}>
                          3
                        </Text>
                      </TouchableOpacity>

                      {/* Divider from goal line center */}
                      <View style={tw`w-0.5 bg-white h-full`} />

                      {/* Section 4 - Right */}
                      <TouchableOpacity
                        onPress={() => setSelectedCourtSection(3)}
                        style={tw`flex-1 items-center justify-start pt-4 ${
                          selectedCourtSection === 3 ? 'bg-green-500/70' : 'bg-transparent'
                        }`}
                      >
                        <Text style={tw`${selectedCourtSection === 3 ? 'text-white' : 'text-gray-300'} font-bold text-lg`}>
                          4
                        </Text>
                      </TouchableOpacity>

                      {/* Divider from goal line center */}
                      <View style={tw`w-0.5 bg-white h-full`} />

                      {/* Section 5 - Far Right */}
                      <TouchableOpacity
                        onPress={() => setSelectedCourtSection(4)}
                        style={tw`flex-1 items-center justify-start pt-4 ${
                          selectedCourtSection === 4 ? 'bg-green-500/70' : 'bg-transparent'
                        }`}
                      >
                        <Text style={tw`${selectedCourtSection === 4 ? 'text-white' : 'text-gray-300'} font-bold text-lg`}>
                          5
                        </Text>
                      </TouchableOpacity>
                    </View>
                  </View>
                </View>
              </View>
            </View>

            {/* Event Buttons */}
            <View style={tw`mb-2`}>
              <Text style={tw`text-gray-400 text-sm mb-2`}>Eventos</Text>
              <View style={tw`flex-row flex-wrap`}>
                {[
                  { name: 'Tiempo Muerto', color: 'bg-yellow-600' },
                  { name: 'Falta', color: 'bg-orange-600' },
                  { name: 'Sanción', color: 'bg-red-600' },
                  { name: 'Balón Perdido', color: 'bg-purple-600' },
                  { name: 'Tiro', color: 'bg-blue-600' },
                ].map((event) => (
                  <TouchableOpacity
                    key={event.name}
                    onPress={() => handleEventClick(event.name)}
                    style={tw`${event.color} rounded-lg px-4 py-3 m-1 ${
                      selectedEvent === event.name ? 'border-2 border-white' : ''
                    } ${pendingShot && event.name === 'Tiro' ? 'border-2 border-yellow-400' : ''}`}
                  >
                    <Text style={tw`text-white font-semibold text-center`}>
                      {event.name}
                      {pendingShot && event.name === 'Tiro' && '\n→ GOL'}
                    </Text>
                  </TouchableOpacity>
                ))}
              </View>
            </View>
          </View>
        </View>
      </ScrollView>
    </SafeAreaView>
  );
}

