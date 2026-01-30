# HOW-TO: Installing and Using Anti-tool

This guide provides step-by-step instructions for setting up the Anti-tool ecosystem for authorized security research.

## 1. Prerequisites
- **Node.js** (v18+) and **npm**.
- **Android Studio** (for physical device testing).
- **Physical Android Device** with Developer Options enabled.

---

## 2. Server Setup (C2)
1. Navigate to the server directory:
   ```bash
   cd server
   ```
2. Install dependencies:
   ```bash
   npm.cmd install
   ```
3. Configure environment:
   Edit `.env` and set your `JWT_SECRET` and `ADMIN_API_KEY`.
4. Start the server:
   ```bash
   node src/index.js
   ```

---

## 3. Android Agent Setup
1. Open the `agent-android` project in **Android Studio**.
2. Update the server URL in [IntegrationPattern.kt](file:///d:/Apps/Anti-tool/agent-android/app/src/main/kotlin/com/research/agent/IntegrationPattern.kt) to use your PC's local IP address.
3. Build and Run the app on your device.
4. **Grant High-Privilege Permissions via ADB:**
   Connect your phone to USB and run:
   ```bash
   adb shell pm grant com.research.agent android.permission.READ_LOGS
   adb shell appops set com.research.agent SYSTEM_ALERT_WINDOW allow
   ```

---

## 4. Usage Flow
1. **Initialize**: Ensure the Node.js server is running.
2. **Connect**: Open the Android app and tap **"START MISSION AGENT"**.
3. **Command**: Open `http://localhost:3000` in your browser.
4. **Research**:
   - Use the sidebar to switch modules (Process Explorer, Network Audit, etc.).
   - Trigger tasks from the **Command Center**.
   - **Important**: Monitor the phone for consent prompts. Tasks will not execute without manual grant.

---

## 5. Security & Safety
- **Kill-Switch**: Use the red button on the dashboard to immediately terminate all active connections.
- **Audit Logs**: All researcher actions are recorded in `server/audit.log` for review.
