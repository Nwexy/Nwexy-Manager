# Nwexy Manager Project Structure

Nwexy Manager is a clean, secure, and modern Android application designed to manage your accounts, identities, and cards with high-level encryption.

## 📂 Core Structure

- **`adapter/`**: Handles the logic for displaying lists (RecyclerView).
  - `AccountAdapter`, `CardAdapter`, `IdentityAdapter`.
- **`db/`**: Database management.
  - `DatabaseHelper`: Manages SQLite tables, transactions, and schema updates.
- **`fragment/`**: Main UI screens implemented as fragments.
  - `Accounts`, `Cards`, `Identities`, `Generator`, `Settings`.
- **`model/`**: Data classes representing the core entities.
  - `Account`, `Card`, `Identity`, `User`.
- **`util/`**: Utilities and singleton managers.
  - `CryptoManager`: AES-256 encryption/decryption using Android Keystore.
  - `SessionManager`: Manages user login sessions.
  - `PreferencesManager`: Handles app-wide settings like Theme and Language.
- **`LoginActivity`, `MainActivity`, `RegisterActivity`**: The primary entry points and activities of the application.

## 🎨 Resources (`res/`)

- **`layout/`**: XML layout files for activities, fragments, and dialogs.
- **`values/`**: Global values including colors, strings (TR/EN), and themes.
- **`drawable/`**: Vector icons and visual assets.
