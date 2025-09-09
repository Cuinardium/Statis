import React, { createContext, useContext, useEffect, useState } from "react";
import {
  onAuthStateChanged,
  User,
  sendEmailVerification,
  signOut,
  createUserWithEmailAndPassword,
  updateProfile,
  signInWithEmailAndPassword,
  sendPasswordResetEmail,
} from "firebase/auth";
import { auth } from "../firebase.config";
import { useQueryClient } from "@tanstack/react-query";
import { authErrorEs } from "../utils/authErrors";
import { RegistrationStorage } from "../utils/registrationStorage";

const AuthContext = createContext<{
  user: User | null;
  registerUser: (email: string, password: string, name: string) => Promise<User>;
  loginUser: (email: string, password: string) => Promise<User>;
  sendVerificationEmail: () => Promise<void>;
  resetPassword: (email: string) => Promise<void>;
  signOutUser: () => Promise<void>;
  refreshUser: () => Promise<User | undefined>;
  isEmailVerified: boolean;
  isLoading: boolean;
}>({
  user: null,
  registerUser: async () => { throw new Error("Not implemented"); },
  loginUser: async () => { throw new Error("Not implemented"); },
  sendVerificationEmail: async () => {},
  resetPassword: async () => {},
  signOutUser: async () => {},
  refreshUser: async () => { throw new Error("Not implemented"); },
  isEmailVerified: false,
  isLoading: true,
});

export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  const queryClient = useQueryClient();

  useEffect(() => {
    auth.languageCode = "es";

    const unsubscribe = onAuthStateChanged(auth, (u) => {
      setUser(u);
      setLoading(false);
    });
    return unsubscribe;
  }, []);

  const registerUser = async (
    email: string,
    password: string,
    name: string,
  ): Promise<User> => {
    try {
      const cred = await createUserWithEmailAndPassword(auth, email, password);
      await updateProfile(cred.user, { displayName: name });
      await sendEmailVerification(cred.user);
      return cred.user;
    } catch (e: any) {
      throw new Error(authErrorEs(e?.code));
    }
  };

  const loginUser = async (email: string, password: string): Promise<User> => {
    try {
      const cred = await signInWithEmailAndPassword(auth, email, password);
      return cred.user;
    } catch (e: any) {
      throw new Error(authErrorEs(e?.code));
    }
  };

  const sendVerificationEmail = async () => {
    if (user && !user.emailVerified) {
      try {
        await sendEmailVerification(user);
      } catch (e: any) {
        throw new Error(authErrorEs(e?.code));
      }
    }
  };

  const resetPassword = async (email: string) => {
    try {
      await sendPasswordResetEmail(auth, email);
    } catch (e: any) {
      throw new Error(authErrorEs(e?.code));
    }
  };

  const signOutUser = async () => {
    await signOut(auth);
    await RegistrationStorage.clearCachedData();
    setUser(null);
    setLoading(false);
    queryClient.clear();
  };

  const refreshUser = async () => {
    const u = auth.currentUser;
    if (!u) return;
    await u.reload();
    await u.getIdToken(true);

    setUser({ ...u});
    return u;
  };

  const isEmailVerified = user?.emailVerified ?? false;

  return (
    <AuthContext.Provider
      value={{
        user,
        registerUser,
        loginUser,
        sendVerificationEmail,
        resetPassword,
        signOutUser,
        refreshUser,
        isEmailVerified,
        isLoading: loading,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
