# C4 Arxitektura Diaqramları

Bu sənəd **Butabu** sisteminin C4 modelinə uyğun **Level 1 (Kontekst)** və **Level 2 (Konteyner)** diaqramlarını təqdim edir.

---

## 1. C4 Kontekst Diaqramı (Level 1 — System Context)

```mermaid
flowchart LR
    P1["Oyunçular (Komanda / Solo)<br/>Android istifadəçiləri"]
    P2["Müəllim / Operator<br/>Demo və monitorinq"]

    SYS["Butabu Sistemi<br/>Android Tabu Oyunu +<br/>Müşayiətedici Xidmət"]

    FB[("Firebase Cloud Firestore<br/>green-guest-462418<br/>MainWords & SoloMainWords")]
    GH["GitHub Actions CI/CD<br/>Lint, Test, Coverage,<br/>Semgrep, Trivy, Docker"]

    P1 -->|"Oyun oynayır, söz əlavə edir,<br/>parametrləri dəyişir"| SYS
    P2 -->|"docker compose up,<br/>GET /health, GET /api/words"| SYS
    SYS -->|"HTTPS / gRPC:<br/>Sözləri oxuyur, yazır, seed edir"| FB
    GH -->|"Yığır, test edir, skan edir"| SYS
```

---

## 2. C4 Konteyner Diaqramı (Level 2 — Containers)

```mermaid
flowchart TB
    User["Oyunçu (Android Cihaz)"]
    Ops["Operator / Müəllim (Browser / curl)"]

    subgraph AndroidApp ["Butabu Android Tətbiqi (Kotlin / Material 3)"]
        UI["Presentation Container<br/>MainActivity + 11 Navigation Fragment<br/>ViewBinding & Material 3"]
        Engine["Game Engine & State Container<br/>CustomCountDownTimer, CustomMainWord,<br/>GameOverAlert, QuitWarning,<br/>Team1, Team2, WordCounts, GameProperties"]
        Repo["Data & Sync Container<br/>FireStoreRepository + Objects (Local Fallback)<br/>+ SharedPreferences"]
    end

    subgraph Companion ["Müşayiətedici Konteyner (Docker Compose)"]
        Api["Butabu Companion HTTP API<br/>Python 3.12 stdlib<br/>/health, /api/words, JSON Logs"]
        Sqlite[("SQLite Verilənlər Bazası<br/>ops/migrations/001_init.sql")]
    end

    Firestore[("Firebase Cloud Firestore<br/>MainWords / SoloMainWords")]

    User -->|"Toxunma & Klaviatura"| UI
    UI -->|"Oyun hadisələri, taymer, skor"| Engine
    UI -->|"Söz sorğusu və yeni söz yazma"| Repo
    Engine -->|"Ayarların oxunması/saxlanması"| Repo
    Repo -->|"gRPC / TLS (5s timeout + fallback)"| Firestore

    Ops -->|"HTTP GET /health, /api/words"| Api
    Api -->|"SQL sorğuları və sxem miqrasiyası"| Sqlite
```

---

## Əsas interfeyslər və məsuliyyətlər

- **Presentation → Game Engine**: Ekranlar taymer hadisələrinə (`onTickListener`, `onFinishListener`) abunə olur və istifadəçi hərəkətlərini (`Doğru`, `Tabu`, `Pas`, `Fasilə`, `İpucu`) ötürür.
- **Presentation → Data & Sync**: `FireStoreRepository.fetchData(searchWith, searchValue, callback)`, `fetchDataForSolo(callback)` və `writeData(word, onResult)` metodları vahid asinxron müqavilə təqdim edir; şəbəkə və ya icazə xətalarında belə callback zəmanətli şəkildə bir dəfə çağırılır.
- **Companion HTTP API → SQLite**: Başlanğıcda `ops/migrations/001_init.sql` miqrasiyasını idempotent şəkildə tətbiq edir, `/health` endpoint-i ilə bazanın işləkliyini təsdiqləyir və bütün sorğuları strukturlu JSON formatında loglayır.
