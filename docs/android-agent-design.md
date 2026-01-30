# Android Agent Design Specification

## Overview
The Android agent is designed to run as a high-visibility tool for researchers to gather diagnostics from their own or authorized devices.

## Core Components

### 1. Visibility & Lifecycle
- **Foreground Service:** All diagnostic activity *must* occur within a Foreground Service.
- **Persistent Notification:**
    - Standard title: "Remote Research Agent Active"
    - Subtext: Shows the current status (e.g., "Streaming logcat...", "Idle")
    - Actions: Includes a prominent "STOP & DISCONNECT" button.
- **UI Interaction:** The app contains a "Dashboard" showing active tasks, recent audit logs, and a master kill-switch.

### 2. Permissions Management
- **Runtime Permissions:** Requests only when needed (e.g., `READ_LOGS`, `ACCESS_FINE_LOCATION`).
- **Special Permissions:**
    - `SYSTEM_ALERT_WINDOW`: For displaying consent prompts over target apps.
    - `DUMP`: For shell diagnostics (requires `adb` setup or root for certain scopes).
- **Justification:** Every permission request includes a "Researcher Note" explaining *why* it's needed for the current test case.

### 3. Diagnostic Collection Modules
- **Logcat Facilitator:** Stream logs filtered by specific PIDs or tags.
- **Network Metadata Interceptor:** Uses a local VPN service or `NetworkStatsManager` to capture traffic metadata (destination, port, timing) without breaking TLS (unless used with a user-installed cert).
- **Environment Auditor:** Collects build properties, secure settings, and installed package info.
- **Crash Monitor:** Uses `ActivityManager` and `DropboxManager` to retrieve stack traces.

### 4. Implementation Details

#### WorkManager Integration
Used for low-priority, non-interactive tasks like "Upload Audit Logs" or "Check for Configuration Updates," but restricted from performing diagnostics in the background without a foreground service.

#### Security Binding
- **Hardware Keystore:** Stores the device's private identity key.
- **SafetyNet / Play Integrity API:** Performs periodic attestation to ensure the device environment is not compromised (unless the research explicitly targets a rooted environment).

## Workflow: Capturing a Bug Trace
1. **Trigger:** Researcher clicks "Capture Trace" on the server.
2. **Notification:** Device receives a push (Firebase or WebSocket).
3. **Foreground Check:** Agent ensures the service is running and notification is visible.
4. **Consent Prompt:** System-level modal: *"Researcher 'Alice' wants to capture logs for 'App X'. Do you allow this?"*
5. **Execution:** Logs are streamed back.
6. **Completion:** Notification updates to "Task Complete" and the trace is stored in the session audit trail.
