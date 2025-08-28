
// Mapea códigos de Firebase Auth → mensajes breves y accionables en ES.
const AUTH_ERROR_ES: Record<string, string> = {
  "auth/invalid-email": "Revisá el formato del correo.",
  "auth/missing-email": "Ingresá tu correo.",
  "auth/missing-password": "Ingresá tu contraseña.",
  "auth/wrong-password": "Contraseña incorrecta.",
  "auth/user-not-found": "No existe una cuenta con ese correo.",
  "auth/email-already-in-use": "Ese correo ya está registrado.",
  "auth/weak-password": "Usá una contraseña más segura (mínimo 6 caracteres).",
  "auth/too-many-requests": "Demasiados intentos. Probá más tarde.",
  "auth/network-request-failed": "Sin conexión. Verificá tu Internet.",
  "auth/popup-closed-by-user": "Cerraste la ventana emergente.",
  "auth/popup-blocked": "Habilitá las ventanas emergentes.",
  "auth/operation-not-allowed": "Método de inicio de sesión no habilitado.",
  "auth/requires-recent-login":
    "Por seguridad, volvé a iniciar sesión para hacer esta acción.",
  "auth/invalid-credential": "Correo o contraseña incorrectos",
  "auth/account-exists-with-different-credential":
    "Ese correo ya está vinculado con otro método.",
  "auth/code-expired": "El código expiró.",
  "auth/invalid-verification-code": "El código no es válido.",
  "auth/quota-exceeded": "Se alcanzó el límite de SMS. Probá más tarde.",
};

export function authErrorEs(code?: unknown): string {
  if (typeof code !== "string") return "No se pudo completar la acción.";
  return AUTH_ERROR_ES[code] ?? "No se pudo completar la acción.";
}
