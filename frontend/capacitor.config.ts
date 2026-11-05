import type { CapacitorConfig } from "@capacitor/cli";

const config: CapacitorConfig = {
  appId: "com.smartagri.mobile",
  appName: "Smart Agri",
  webDir: "dist",
  server: {
    androidScheme: "https",
  },
};

export default config;
