# Butabu — Azərbaycan dilində Tabu Söz Oyunu

**Butabu**, Material 3 dizayn sistemi ilə hazırlanmış, komanda, kateqoriya və solo rejimləri dəstəkləyən Azərbaycan dilində Tabu söz-təxminetmə Android tətbiqi və müşayiətedici konteyner xidmətidir.

---

## Layihənin strukturu (Modul Monolit)

Layihə açıq interfeyslərə malik 3 əsas məntiqi modul/qatdan ibarətdir:

1. **Presentation / UI Modulu (`app/src/main/java/com/activity/butabu/fragments/`, `res/`)**
   - Single-Activity (`MainActivity`) + Jetpack Navigation (`nav.xml`) + ViewBinding.
   - Material 3 ekranları: Menyu, Çətinlik, Kateqoriyalar, Komanda Oyunu, Solo Oyun, Söz Əlavə Et, Parametrlər, Komandalar, Təlimat, Nəticələr.
2. **Oyun Mühərriki və Vəziyyət Modulu (`CustomCountDownTimer`, `CustomMainWord`, `CustomAnimations`, `GameOverAlert`, `QuitWarning`, `GameProperties`, `Team1`, `Team2`, `WordCounts`)**
   - **Çətin hissə**: raund/növbə dövlət maşını (state machine), fasilə/davam/yenidən-başlatma zamanı millisaniyə dəqiqliyi ilə taymer sinxronizasiyası, pas limitinin tətbiqi, təkrarsız söz dövriyyəsi və geri-qaytarma (undo) tarixçəsi, Azərbaycan əlifbası (`İ`/`i`, `I`/`ı`) normallaşdırması.
3. **Məlumat və Sinxronizasiya Modulu (`FireStoreRepository`, `Objects`, `dataclasses/`) + Müşayiətedici Xidmət (`ops/`)**
   - Cloud Firestore (`MainWords`, `SoloMainWords`) üzrə oxuma/yazma, boş baza aşkarlandıqda idempotent batch seeding, timeout qorunması və oflayn lokal söz bazasına avtomatik fallback.
   - `ops/` qovluğunda SQLite + sxem miqrasiyaları (`ops/migrations/`), HTTP API (`/health`, `/api/words`), strukturlu JSON loglama və Docker dəstəyi.

---

## Bir komanda ilə işə salma

### 1. Konteynerlə müşayiətedici servis və SQLite bazasını qaldırmaq (Docker)
```bash
docker compose up --build
```
Xidmət `http://localhost:8080` ünvanında işə düşür:
- `GET /health` — sağlamlıq və baza yoxlaması (JSON)
- `GET /api/words` — söz kataloqu (filtr: `?difficulty=sade` və ya `?category=Heyvan`)
- `GET /` — layihə və buraxılış statusu

### 2. Android tətbiqini yığmaq (APK)
```bash
./gradlew assembleDebug
```
Windows PowerShell üçün:
```powershell
.\gradlew.bat assembleDebug
```

---

## Testləri işə salma

### Android unit testləri + kod örtüyü (JaCoCo)
```bash
./gradlew testDebugUnitTest jacocoTestReport
```

### Android Lint yoxlaması
```bash
./gradlew lintDebug
```

### Android cihazda inteqrasiya və Espresso UI testləri
```bash
./gradlew connectedDebugAndroidTest
```

### Müşayiətedici xidmət testləri (HTTP API + SQLite miqrasiyaları + `/health`)
```bash
python -m unittest discover -s ops -p "test_*.py" -v
```

---

## Pre-commit və Linter quraşdırması

```bash
pip install pre-commit
pre-commit install
pre-commit run --all-files
```

---

## Sənədləşmə (`docs/`)

| Sənəd | Təsvir |
|---|---|
| [docs/user-stories.md](docs/user-stories.md) | 8 User Story, qəbul meyarları və çətin hissə üçün Given–When–Then ssenariləri |
| [docs/adr/ADR-001-architecture.md](docs/adr/ADR-001-architecture.md) | ADR-001: Arxitektura seçimi (Modul Monolit və Single-Activity) |
| [docs/adr/ADR-002-technology-stack.md](docs/adr/ADR-002-technology-stack.md) | ADR-002: Texnologiya seçimi və asılılıq/lisenziya auditi |
| [docs/c4-diagrams.md](docs/c4-diagrams.md) | C4 Kontekst (Level 1) və Konteyner (Level 2) diaqramları |
| [docs/branch-protection.md](docs/branch-protection.md) | Əsas budaq (`main`) qorunması və PR iş axını təlimatı |
