import React from 'react';
import Toast, { BaseToast, ErrorToast } from 'react-native-toast-message';
import tw from 'twrnc';

interface ToastProps {
  text1?: string;
  text2?: string;
  [key: string]: any;
}

// Custom toast configuration
const toastConfig = {
  success: (props: ToastProps) => (
    <BaseToast
      {...props}
      style={[
        tw`border-l-4 bg-gray-800 border-l-green-500`,
        { borderRadius: 12 }
      ]}
      contentContainerStyle={tw`padding-x-4`}
      text1Style={tw`text-white text-base font-semibold`}
      text2Style={tw`text-gray-300 text-sm`}
    />
  ),
  error: (props: ToastProps) => (
    <ErrorToast
      {...props}
      style={[
        tw`border-l-4 bg-gray-800 border-l-red-500`,
        { borderRadius: 12 }
      ]}
      contentContainerStyle={tw`padding-x-4`}
      text1Style={tw`text-white text-base font-semibold`}
      text2Style={tw`text-gray-300 text-sm`}
    />
  ),
  info: (props: ToastProps) => (
    <BaseToast
      {...props}
      style={[
        tw`border-l-4 bg-gray-800 border-l-blue-500`,
        { borderRadius: 12 }
      ]}
      contentContainerStyle={tw`padding-x-4`}
      text1Style={tw`text-white text-base font-semibold`}
      text2Style={tw`text-gray-300 text-sm`}
    />
  ),
};

const CustomToast: React.FC = () => {
  return (
    <Toast
      config={toastConfig}
      position="bottom"
      bottomOffset={20}
    />
  );
};

export default CustomToast;