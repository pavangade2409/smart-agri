# Smart Agri Android app

The Android app is a Capacitor container around the existing React frontend.
It uses the same screens, authentication flow, and API Gateway; it does not
include a separate backend or embed API credentials.

## Requirements

- Node.js supported by the frontend and npm
- Android Studio (bundled JDK 21 and Android SDK) and an emulator or
  USB-debugging device
- An HTTPS URL for the Smart Agri API Gateway

## Build and run

From PowerShell:

```powershell
Set-Location 'C:\path\to\smart-agri\frontend'
npm ci
Copy-Item .env.android.example .env.android
notepad .env.android
```

Set `VITE_API_BASE_URL` in `.env.android` to the HTTPS API Gateway base URL
(for example, `https://your-gateway.example.com`; do not include `/api`).
Then build the web assets and synchronize the Android project:

```powershell
npm run android:build
npm run android:open
```

In Android Studio, select an emulator or connected device and run the `app`
configuration. To create a local debug APK from PowerShell after Android Studio
has installed the SDK:

```powershell
Set-Location 'C:\path\to\smart-agri\frontend\android'
$env:JAVA_HOME = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat assembleDebug
```

Use Android Studio's bundled JDK 21 for Gradle; this wrapper does not run with
the JDK 25 installed in the current development environment. If Android Studio
is installed elsewhere, point `JAVA_HOME` at its `jbr` directory.

The debug APK is written to
`frontend\android\app\build\outputs\apk\debug\app-debug.apk`.
For distribution, configure a signing key outside source control and use
Android Studio's **Build > Generate Signed Bundle / APK** workflow.

Capacitor Android serves the app from `https://localhost`. The API Gateway
allows this origin for browser requests; continue to use HTTPS for the gateway.
For local development, expose the gateway through a trusted HTTPS tunnel or
staging deployment rather than changing the app to trust cleartext HTTP.

Re-run `npm run android:build` after frontend changes so the native project
receives the latest assets and API URL. Never commit `.env.android`, signing
keys, or credentials.
