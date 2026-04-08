# Nwexy Manager

Nwexy Manager is a clean, secure, and modern Android application designed to manage your accounts, identities, and cards with high-level encryption.

## 🚀 Features

- **Store Accounts**: Keep track of your usernames and passwords securely.
- **Identity Vault**: Store personal identity details like TC No, Serial Number, and Birth Date.
- **Card Manager**: Manage your credit and debit cards with a secure visibility toggle.
- **Password Generator**: Create strong, customizable passwords using the built-in generator.
- **Secure by Default**: All sensitive data is encrypted using **AES-256** before being saved to the local SQLite database.
- **Multi-Theme Support**: Choose between Dark, Light, and Neon themes.
- **Localization**: Supports both Turkish and English.

## 🔒 Security

Security is the core of Nwexy Manager.
- **CryptoManager**: Every sensitive field is encrypted using a unique key stored securely in the Android Keystore system.
- **Local Data Only**: Your data never leaves your device. We use a local SQLite database for maximum privacy.

## 📱 Screenshots

<p align="center">
  <img src="assets/login_screen.png" width="30%" />
  <img src="assets/register_screen.png" width="30%" />
  <img src="assets/generator_screen.png" width="30%" />
</p>

## 🛠️ Technology Stack

- **Language**: Java + Kotlin
- **Database**: SQLite (Room-less implementation for maximum control)
- **Design**: Material 3 Design
- **Encryption**: AES-256-GCM

## 📂 Project Structure

Please refer to [PROJECT_STRUCTURE.md](./PROJECT_STRUCTURE.md) for a detailed breakdown of the codebase.

## 📜 Download

You can find the latest stable APK in the **[Releases](https://github.com/Nwexy/Nwexy-Manager/releases)** section.

---

Designed and developed with ❤️ by **Nwexy**.
