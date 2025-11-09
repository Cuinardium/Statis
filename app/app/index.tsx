import { onlineManager } from '@tanstack/react-query';
import NetInfo from '@react-native-community/netinfo';
import { Redirect } from 'expo-router';

// Listen for network state changes
onlineManager.setEventListener((setOnline) =>
  NetInfo.addEventListener((s) => setOnline(s.isInternetReachable ?? s.isConnected ?? false))
);

export default function Index() {
  return <Redirect href="/profile" />;
}  
