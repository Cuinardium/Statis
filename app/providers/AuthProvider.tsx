import React, { createContext, useContext, useEffect, useState } from 'react';
import { onAuthStateChanged, User, sendEmailVerification, signOut, createUserWithEmailAndPassword, updateProfile, signInWithEmailAndPassword, applyActionCode } from 'firebase/auth';
import { auth } from '../firebase.config';
import { useQueryClient } from '@tanstack/react-query';
import * as Linking from 'expo-linking';

const AuthContext = createContext<{
  user: User | null;
  registerUser: (email: string, password: string, name: string) => Promise<User>;
  loginUser: (email: string, password: string) => Promise<User>;
  sendVerificationEmail: () => Promise<void>;
  signOutUser: () => Promise<void>;
  refreshUser: () => Promise<void>;
  isEmailVerified: boolean;
  isLoading: boolean;
}>({ user: null, registerUser: async () => { throw new Error('Not implemented'); }, loginUser: async () => { throw new Error('Not implemented'); }, sendVerificationEmail: async () => {}, signOutUser: async () => {}, refreshUser: async () => {}, isEmailVerified: false, isLoading: true });

export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  const queryClient = useQueryClient();

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, (u) => {
      setUser(u);
      setLoading(false);
    });

    return unsubscribe;
  }, []);

  const registerUser = async (email: string, password: string, name: string): Promise<User> => {
    const userCredential = await createUserWithEmailAndPassword(auth, email, password);
    await updateProfile(userCredential.user, { displayName: name });
    await sendEmailVerification(userCredential.user);
    return userCredential.user;
  };

  const loginUser = async (email: string, password: string): Promise<User> => {
    const userCredential = await signInWithEmailAndPassword(auth, email, password);
    return userCredential.user;
  };

  const sendVerificationEmail = async () => {
    if (user && !user.emailVerified) {
      await sendEmailVerification(user);
    }
  };

  const signOutUser = async () => {
    await signOut(auth);
    setUser(null);
    setLoading(false)
    queryClient.invalidateQueries({refetchType: 'none'});
  };

  const refreshUser = async () => {
    const u = auth.currentUser;
    if (!u) return;
    await u.reload();
    await u.getIdToken(true);
    setUser(auth.currentUser);
  };

  const isEmailVerified = user?.emailVerified ?? false;

  return (
    <AuthContext.Provider value={{ user, registerUser, loginUser, sendVerificationEmail, signOutUser, refreshUser, isEmailVerified, isLoading: loading }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
