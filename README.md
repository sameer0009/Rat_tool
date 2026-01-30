# ⚡ ANTI-TOOL | Authorized Research C2

![UI Status](https://img.shields.io/badge/UI-Premium--Glassmorphism-00f2ff)
![Android](https://img.shields.io/badge/Platform-Android--12%2B-2ed573)
![License](https://img.shields.io/badge/License-MIT-blue)

**Anti-tool** is a secure, ethical, and consent-based remote diagnostics agent designed for authorized security research, vulnerability reproduction, and bug bounty programs.

---

## 🚀 Key Features

- **💠 Process Explorer:** Remote enumeration of active processes and their metadata.
- **🌐 Network Auditor:** Real-time inspection of network interfaces and connection states.
- **⚡ Remote Shell:** Bi-directional shell execution with mandatory user visibility.
- **📸 Visual Evidence:** Authorized screen capture for documenting reproduction steps.
- **🛡️ Consent-Driven:** Every high-privilege action triggers a visible prompt on the target device.
- **📋 Persistent Auditing:** Centralized logging of all researcher actions for compliance.
- **🛑 Global Kill-Switch:** Immediate session termination from both server and local device.

---

## 🛠️ Tech Stack

- **Backend:** Node.js, Express, Socket.io (Encrypted Communication)
- **Frontend:** HTML5, Vanilla CSS (Glassmorphism), JetBrains Mono
- **Mobile:** Kotlin, Android Foreground Services, Hardware Keystore integration

---

## 📦 Quick Start

1. **Clone the Repo:**
   ```bash
   git clone https://github.com/your-username/anti-tool.git
   ```
2. **Server Setup:**
   ```bash
   cd server && npm install && node src/index.js
   ```
3. **Android Setup:**
   See the detailed [HOW-TO Guide](docs/HOW-TO.md).

---

## ⚖️ Compliance & Ethics

This tool is strictly for **authorized security research**. It contains multiple hard-coded security controls to prevent abuse:
- **Permanent Visibility:** Foreground service notification cannot be hidden.
- **Zero Backgrounding:** System terminates if the user closes the foreground mission.
- **Explicit Grants:** High-privilege tasks require a one-time physical tap on the device.

---

## 📄 License

Distributed under the **MIT License**. See `LICENSE` for more information.

---

## 🤝 Contributing

Contributions are welcome! Please read our [Security Policy](docs/security-controls.md) before submitting pull requests.
