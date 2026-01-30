# System Architecture: Remote Testing & Diagnostics Agent

## High-Level Overview

The system follows a Client-Server architecture designed for authorized security research. It ensures that no diagnostic data is collected or transmitted without explicit user consent and visible UI indicators.

```mermaid
graph TD
    subgraph "Researcher Client (Server-Side)"
        C2[Control Center Dashboard]
        API[Secure API Gateway]
        DB[(Audit & Auth Logs)]
        Storage[(Encrypted Diagnostics)]
    end

    subgraph "Authorized Target Device"
        Agent[Remote Testing Agent]
        UI[Consent UI & Persistent Notification]
        KM[Hardware Keystore]
        Kill[Kill-Switch Listener]
    end

    Agent -- "1. Auth & Device Binding (TLS 1.3)" --> API
    C2 -- "2. Dispatch Diagnostic Task" --> API
    API -- "3. Task Notification" --> Agent
    Agent -- "4. User Consent Required" --> UI
    UI -- "5. Consent Granted" --> Agent
    Agent -- "6. Execute & Stream Logs (Metadata Only)" --> API
    API -- "7. Store Audit Trail" --> DB
    Kill -- "Emergency Signal" --> Agent
```

## Core Components

### 1. Remote Testing Agent (Client)
- **Foreground Service:** Ensures the agent is visible to the user at all times.
- **Consent Manager:** Handles the state machine for requesting and verifying human-in-the-loop permission.
- **Diagnostic Probes:** Modules for collecting environment info, crash traces, and network metadata (headers/timing, not full payloads by default).
- **Communication Module:** Uses certificate pinning and TLS 1.3 for all outbound traffic.

### 2. Control Server (Researcher Side)
- **Task Orchestrator:** Manages the lifecycle of testing tasks (e.g., "capture logs for 5 minutes").
- **Auth Service:** Implements MFA and device binding to ensure only authorized researchers can interact with specific agents.
- **Kill-Switch Hub:** A high-priority system to broadcast termination signals to all active agents.

## Secure Communication Design

### Mutual Authentication
- **Device Binding:** Upon initial setup, the agent generates a hardware-backed key pair. The public key is registered with the server.
- **Session Tokens:** Short-lived JWTs signed by the server, requiring periodic re-authentication via MFA.

### Encryption
- **Transport Security:** Strict TLS 1.3 with modern cipher suites.
- **Application Layer:** Sensitive diagnostics are encrypted on-device using a server-provided transient public key before transmission, ensuring data is only decryptable by the authorized researcher.

## Diagnostic Pipeline
1. **Task Request:** Server sends a signed request for diagnostics.
2. **Local Validation:** Agent verifies signature and checks if a kill-switch has been triggered.
3. **User Prompt:** A system-level modal or notification asks the user for explicit permission for the specific task.
4. **Acquisition:** Agent collects requested data (e.g., `logcat` filtered by UID).
5. **Streaming:** Data is streamed in real-time with continuous UI feedback.
