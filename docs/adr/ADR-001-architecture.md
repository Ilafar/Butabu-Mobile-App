# ADR-001: Arxitektura seçimi — Modul Monolit və Single-Activity

- **Status**: Qəbul edilib
- **Tarix**: 2026-12-22
- **Müəlliflər**: Butabu Komandası

## Kontekst

Butabu mobil cihazlarda aşağı gecikmə ilə işləməli, həm onlayn (Cloud Firestore), həm də oflayn (internet olmayan oyun mühitlərində) fasiləsiz oynanıla bilməlidir. Layihənin həcmi 2–4 nəfərlik komanda üçün aydındır, buna görə lazımsız infrastruktur mürəkkəbliyindən qaçaraq aydın sərhədlərə malik davamlı arxitektura seçmək lazımdır.

## Qərar

**Modul Monolit (Single-Activity + Jetpack Navigation + Repository Pattern)** arxitekturasını seçirik:

1. **Təqdimat qatı (`fragments/`, `res/`)**:
   - Yalnız bir `MainActivity` konteyner kimi fəaliyyət göstərir, edge-to-edge `WindowInsets` və sistem paneli kontrastını mərkəzləşdirilmiş şəkildə idarə edir.
   - Bütün ekran keçidləri `nav.xml` qrafı və SafeArgs ilə idarə olunur.
2. **Oyun məntiqi və vəziyyət qatı (`CustomCountDownTimer`, `CustomMainWord`, `GameOverAlert`, `QuitWarning`, `GameProperties`, `Team1`, `Team2`, `WordCounts`)**:
   - Taymer, növbə keçidləri, pas limiti və raund vəziyyəti UI layout-larından ayrılmış xüsusi siniflər və dövlət obyektləri vasitəsilə idarə olunur.
3. **Məlumat qatı (`FireStoreRepository`, `Objects`, `dataclasses/`)**:
   - Bütün Firestore oxuma/yazma, avtomatik batch seeding, 5 saniyəlik timeout və oflayn fallback məntiqi tək `FireStoreRepository` interfeysi arxasında gizlədilir.
   - Fragment-lər birbaşa Firestore SDK-nı çağırmır.
4. **Müşayiətedici İstismar/API modulu (`ops/`)**:
   - Təmiz konteyner mühitində işə salma (`docker compose up`), SQLite sxem miqrasiyaları, `/health` yoxlaması və strukturlu JSON loglama üçün yüngül HTTP xidməti təmin edir.

## Nəzərdən keçirilmiş alternativlər

| Alternativ | Niyə seçilmədi |
|---|---|
| **Çoxlu Activity (Multi-Activity)** | Əvvəlki versiyada ekranlar arası vəziyyət paylaşımı, geri düyməsi idarəetməsi və animasiyalar çətinləşirdi; `rebuildFragments` mərhələsində Single-Activity-yə keçildi. |
| **Mikroservis arxitekturası** | 2–4 nəfərlik mobil oyun layihəsi üçün əlavə şəbəkə gecikməsi, yüksək istismar xərci və artıq mürəkkəblik yaradır. |
| **Yalnız oflayn lokal baza (buludsuz)** | İstifadəçilərin əlavə etdiyi yeni sözlərin komandalar arasında paylaşılması mümkün olmazdı. |

## Nəticələr

- **Müsbət**: Sadə build, sürətli lokal test, açıq qatlar, internet kəsildikdə belə sıfır çöküşlə oyun davamlılığı.
- **Mənfi / Risk**: Statik singleton dövlət obyektləri (`Team1`, `Team2`, `WordCounts`) diqqətli sıfırlanma tələb edir — bu risk `GameFragment`, `GameOverAlert`, `QuitWarning` və unit testlərlə nəzarət altında saxlanılır.
