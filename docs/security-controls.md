# Security Controls: Auth, Encryption, Audit & Kill-Switch

## 1. Authentication & Authorization

### Strong Multi-Factor Authentication (MFA)
- **Researcher Login:** Requires Password + TOTP (Authenticator App) or Hardware Key (U2F/WebAuthn).
- **Device Binding:**
    - Initial registration via an out-of-band "Invitation Link" (Single Use).
    - Hard binding between a Researcher Identity and a Device HWID.
    - Each device maintains its own hardware-backed asymmetric key pair.

### Authorization Model
- **RBAC (Role-Based Access Control):**
    - `Security Auditor`: Read-only access to audit logs.
    - `Junior Researcher`: Limited to metadata-only diagnostics on approved domains.
    - `Senior Researcher`: Full diagnostic capabilities + Kill-Switch management.

## 2. Encryption Design

### Data-at-Rest
- All diagnostic data stored on the Control Server is encrypted using AES-256-GCM.
- Per-researcher master keys protected by a Hardware Security Module (HSM).

### Data-in-Transit
- **TLS 1.3:** Mandatory for all API and WebSocket communication.
- **Certificate Pinning:** The Android/Web agent only trusts the Control Server's specific leaf certificate to prevent proxy-based inspection of researcher traffic.

## 3. Audit Logging & Consent Lifecycle

### Consent State Machine
1. **PENDING:** Researcher requests task.
2. **ACKNOWLEDGED:** Agent receives task and prepares UI.
3. **USER_WAIT:** UI displayed; waiting for human input.
4. **GRANTED:** User clicks "Allow"; diagnostic begins.
5. **REVOKED:** User stops task manually.
6. **TIMEOUT:** Consent expires automatically after a set period.

### Audit Log Schema
Each entry includes:
- `timestamp`: UTC.
- `researcher_id`: Actor identity.
- `device_id`: Target identity.
- `action_type`: (e.g., `START_LOGCAT`, `NAVIGATE_URL`).
- `consent_id`: Reference to the signed consent grant.
- `metadata`: IP address, agent version, scope/parameters.

## 4. Remote Kill-Switch

### Client-Side (Local)
- A persistent floating action button or notification action allows the user to **immediately** kill all agent processes and wipe local buffers.

### Server-Side (Global)
- **Emergency Broadcast:** A high-availability "Kill-Switch Hub" can push a signed "TERMINATE" command to all active agents via WebSocket and SMS/Push notifications.
- **Logic:** Upon receiving the signal, the agent:
    1. Stops all diagnostic data streams.
    2. Revokes all active consent grants.
    3. Self-terminates the foreground service.
    4. Displays a "Security Shutdown Triggered" alert to the user.
