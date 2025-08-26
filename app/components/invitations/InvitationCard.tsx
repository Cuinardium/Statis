import React from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  ActivityIndicator,
} from 'react-native';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';
import tw from 'twrnc';
import { InvitationDto } from '@/api/types';

interface InvitationCardProps {
  invitation: InvitationDto;
  onAccept: (id: number) => void;
  onDecline: (id: number) => void;
  isProcessing: boolean;
}

const InvitationCard: React.FC<InvitationCardProps> = ({
  invitation,
  onAccept,
  onDecline,
  isProcessing,
}) => {
  return (
    <View style={tw`bg-gray-900/70 p-5 rounded-xl mb-4 border border-gray-700/50 flex-row items-center justify-between`}>
      <Text style={tw`text-white text-lg font-semibold flex-1`}>
        {invitation.institutionName}
      </Text>

      <View style={tw`flex-row`}>
        <TouchableOpacity
          style={tw`bg-red-600/90 px-3 py-3 rounded-lg items-center justify-center mr-3`}
          onPress={() => onDecline(invitation.id)}
          disabled={isProcessing}
        >
          {isProcessing ? (
            <ActivityIndicator size="small" color="white" />
          ) : (
            <MaterialIcons name="close" size={20} color="white" />
          )}
        </TouchableOpacity>

        <TouchableOpacity
          style={tw`bg-green-600/90 px-3 py-3 rounded-lg items-center justify-center`}
          onPress={() => onAccept(invitation.id)}
          disabled={isProcessing}
        >
          {isProcessing ? (
            <ActivityIndicator size="small" color="white" />
          ) : (
            <MaterialIcons name="check" size={20} color="white" />
          )}
        </TouchableOpacity>
      </View>
    </View>
  );
};

export default InvitationCard;