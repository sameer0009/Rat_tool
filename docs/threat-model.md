# Threat Model & Abuse Prevention

## Security Objectives
- **Confidentiality:** Prevent unauthorized access to collected diagnostics.
- **Integrity:** Ensure diagnostic tasks cannot be tampered with or replaced.
- **Availability:** Ensure the kill-switch is always reachable.
- **Consent:** Guarantee that no operation occurs without user awareness.

## Attack Surface Analysis

| Component | Threat | Mitigation |
| :--- | :--- | :--- |
| **Agent API** | Unauthorized task dispatch | Mandatory MFA + Hardware-backed device binding. |
| **Local Device** | Malicious app spoofing Agent | Use of persistent notifications + System-level consent dialogs. |
| **Transit** | Man-in-the-Middle (MITM) | TLS 1.3 + Certificate Pinning + Session Signing. |
| **Storage** | Leakage of audit logs | Logs stored in isolated app storage + encrypted at rest. |

## Abuse Scenarios & Safeguards

### Scenario 1: Agent used for surveillance (Spyware)
- **Constraint:** Hard requirement for visible UI.
- **Safeguard:** The agent operates exclusively as a **Foreground Service**. Android/iOS will display a persistent notification that cannot be dismissed while the agent is active.
- **Safeguard:** Random "Still Testing?" check-ins that require user interaction to stay active.

### Scenario 2: Compromised Researcher Account
- **Safeguard:** Task authorization requires a second signature from a separate "Security Manager" role for high-privilege operations.
- **Safeguard:** IP whitelisting for the Control Center.
- **Safeguard:** Global Kill-Switch that the user can trigger locally on the device at any time.

### Scenario 3: Unauthorized Persistence
- **Constraint:** No hidden execution.
- **Safeguard:** The agent does not register for `BOOT_COMPLETED` or similar signals. It must be manually launched by the user for each testing session.
- **Safeguard:** Auto-expiry of consent after a configurable duration (e.g., 60 minutes).

## Trust Boundaries
- **Trusted:** Hardware Keystore, System UI (for consent).
- **Untrusted:** Public Networks, other third-party apps on the device.
- **Partially Trusted:** The Control Server (requires robust auditing).

## Residual Risks
- Physical access to an unlocked device could allow a local user to grant consent. (Mitigation: Re-authenticate on high-risk task requests).
- OS-level zero-days that could bypass foreground service visibility. (Mitigation: Reliance on standard OS security updates).
