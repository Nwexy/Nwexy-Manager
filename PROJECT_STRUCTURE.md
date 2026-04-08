# Nwexy Manager Proje Yapısı

Nwexy Manager; hesaplarınızı, kimliklerinizi ve kartlarınızı yönetmeniz için tasarlanmış, güvenli bir Android uygulamasıdır.

## 📂 Ana Yapı

- **`adapter/`**: Liste görünümlerinin (RecyclerView) mantığını yönetir.
  - `AccountAdapter`, `CardAdapter`, `IdentityAdapter`.
- **`db/`**: Veritabanı yönetimi.
  - `DatabaseHelper`: SQLite tablolarını ve işlemlerini yönetir.
- **`fragment/`**: Ana ekranları (Fragment'lar) içerir.
  - `Hesaplar`, `Kart`, `Kimlikler`, `Generator`, `Settings`.
- **`model/`**: Veri sınıfları (Data Classes).
  - `Account`, `Card`, `Identity`, `User`.
- **`util/`**: Yardımcı sınıflar ve yöneticiler.
  - `CryptoManager`: AES-256 şifreleme ve deşifreleme işlemleri.
  - `SessionManager`: Kullanıcı giriş oturumları.
  - `PreferencesManager`: Uygulama genelindeki ayarlar (Tema, Dil).
- **`LoginActivity`, `MainActivity`, `RegisterActivity`**: Uygulamanın ana giriş noktaları ve aktiviteleri.

## 🎨 Kaynaklar (`res/`)

- **`layout/`**: Aktivite, fragment ve diyalogların XML tasarım dosyaları.
- **`values/`**: Renkler, metinler (TR/EN) ve temalar gibi global değerler.
- **`drawable/`**: İkonlar ve görsel varlıklar.
