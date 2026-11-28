# Build the Android APK with GitHub Actions

1. Create a GitHub repository and upload/push the contents of this project ZIP to the repository root.
2. Ensure the workflow file is at `.github/workflows/android.yml` (it is included in this project).
3. Push to the `main` or `master` branch, or open the repository's **Actions** tab and run **Build Android APK** using **Run workflow**.
4. When the workflow finishes successfully, open the run and download the `GTA6-Live-Mods-debug-apk` artifact.
5. Extract the artifact ZIP. It contains `app-debug.apk`, which can be transferred to Android and installed.

This workflow builds a debug APK. It does not sign a release APK for Play Store distribution.
