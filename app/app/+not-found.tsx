import { logger } from "@/utils/logger";
import { Redirect, usePathname } from "expo-router";

export default function NotFoundScreen() {
  const path = usePathname();

  logger.warn(`Unknown route accessed: ${path}`);
  logger.debug("Redirecting to: /profile");

  // Redirect automatically to your main screen
  return <Redirect href="/profile" />;
}
