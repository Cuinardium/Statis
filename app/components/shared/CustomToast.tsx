import React from "react";
import Toast, { BaseToast, ErrorToast } from "react-native-toast-message";
import tw from "twrnc";
import { useSafeAreaInsets } from "react-native-safe-area-context";
import { useColorScheme } from "react-native";
import { Colors } from "@/constants/Colors";

interface ToastProps {
  text1?: string;
  text2?: string;
  [key: string]: any;
}

const CustomToast: React.FC = () => {
  const insets = useSafeAreaInsets();
  const scheme = useColorScheme();
  const theme = Colors[scheme ?? "dark"];

  // Custom toast configuration
  const toastConfig = {
    success: (props: ToastProps) => (
      <BaseToast
        {...props}
        style={[
          {
            backgroundColor: theme.modalBackground,
            borderLeftColor: theme.primary,
            borderLeftWidth: 4,
            borderRadius: 12,
          },
        ]}
        contentContainerStyle={tw`px-4`}
        text1Style={{
          color: theme.text,
          fontSize: 16,
          fontWeight: "600",
        }}
        text2Style={{
          color: theme.textBody02,
          fontSize: 14,
        }}
      />
    ),
    error: (props: ToastProps) => (
      <BaseToast
        {...props}
        style={[
          {
            backgroundColor: theme.modalBackground,
            borderLeftColor: theme.red,
            borderLeftWidth: 4,
            borderRadius: 12,
          },
        ]}
        contentContainerStyle={tw`px-4`}
        text1Style={{
          color: theme.text,
          fontSize: 16,
          fontWeight: "600",
        }}
        text2Style={{
          color: theme.textBody02,
          fontSize: 14,
        }}
      />
    ),
    info: (props: ToastProps) => (
      <BaseToast
        {...props}
        style={[
          {
            backgroundColor: theme.modalBackground,
            borderLeftColor: theme.blueChipBackground,
            borderLeftWidth: 4,
            borderRadius: 12,
          },
        ]}
        contentContainerStyle={tw`px-4`}
        text1Style={{
          color: theme.text,
          fontSize: 16,
          fontWeight: "600",
        }}
        text2Style={{
          color: theme.textBody02,
          fontSize: 14,
        }}
      />
    ),
  };
  return (
    <Toast
      config={toastConfig}
      position="bottom"
      bottomOffset={insets.bottom + 4}
    />
  );
};

export default CustomToast;
