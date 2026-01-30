# Remote Security Agent - Installation & Setup

## 1. Control Server
1. Navigate to `server/`
2. Run `npm install`
3. Configure `.env` with your secrets.
4. Start with `npm start`

## 2. Web Agent
1. Navigate to `agent-web/`
2. Run `npm install`
3. Start the integrated agent with `node src/integrated_runner.js`

## 3. Android Agent
1. Import `agent-android/` into Android Studio.
2. Build and deploy to an authorized physical device or emulator.
3. Ensure the Control Server URL is correctly set in `IntegrationPattern.kt`.
4. Grant the `READ_LOGS` permission via ADB if not running on a rooted device:
   `adb shell pm grant com.research.agent android.permission.READ_LOGS`

## Security Testing
To test the Global Kill-Switch:
`curl -X POST http://localhost:3000/api/admin/kill-switch -H "x-api-key: authorized_researcher_only_key"`
