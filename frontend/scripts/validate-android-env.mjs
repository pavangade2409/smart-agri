import { existsSync, readFileSync } from "node:fs";
import { resolve } from "node:path";

const envPath = resolve(".env.android");

if (!existsSync(envPath) && !process.env.VITE_API_BASE_URL) {
  throw new Error(
    "Missing .env.android. Copy .env.android.example and set the HTTPS API Gateway URL before building Android.",
  );
}

const fileApiBaseUrl = existsSync(envPath)
  ? readFileSync(envPath, "utf8")
  .split(/\r?\n/)
  .map((line) => line.match(/^\s*VITE_API_BASE_URL\s*=\s*(.*?)\s*$/)?.[1])
  .find(Boolean)
  ?.replace(/^(['"])(.*)\1$/, "$2")
  : undefined;
const apiBaseUrl = process.env.VITE_API_BASE_URL ?? fileApiBaseUrl;

if (!apiBaseUrl) {
  throw new Error(
    "Set VITE_API_BASE_URL in .env.android (copy .env.android.example) or in the build environment.",
  );
}

let apiUrl;
try {
  apiUrl = new URL(apiBaseUrl);
} catch {
  throw new Error("VITE_API_BASE_URL must be an absolute HTTPS URL.");
}

if (
  apiUrl.protocol !== "https:" ||
  apiUrl.hostname.endsWith(".example.com") ||
  apiUrl.pathname !== "/"
) {
  throw new Error(
    "VITE_API_BASE_URL must be the HTTPS origin of your API Gateway, without an /api path.",
  );
}
