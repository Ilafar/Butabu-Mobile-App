# ADR-002: Texnologiya steki və asılılıq seçimi

- **Status**: Qəbul edilib
- **Tarix**: 2026-12-22
- **Müəlliflər**: Butabu Komandası

## Kontekst

Layihə Android cihazlarında (API 24+ / Android 7.0+) yüksək performansla işləməli, müasir Material 3 interfeys standartlarına uyğun olmalı, bulud verilənlər bazası ilə inteqrasiya olunmalı və GitHub Actions üzərində avtomatik test/lint/təhlükəsizlik yoxlamalarından keçməlidir.

## Qərar

- **Dil**: Kotlin `2.1.0` (JVM 17) — null-safety, data class-lar və qısa, oxunaqlı sintaksis.
- **UI Framework**: Android Views + ViewBinding + Material Components `1.12.0` (Material 3) + Jetpack Navigation `2.7.7`.
- **Bulud Baza**: Firebase Cloud Firestore (`firebase-bom:33.12.0`) — sənədyönümlü NoSQL modeli, real-vaxt sorğular və daxili oflayn keş.
- **Build sistemi**: Gradle `8.13` + Android Gradle Plugin `8.7.3` + JaCoCo kod örtüyü.
- **Test alətləri**: JUnit 4 (`4.13.2`), AndroidX Test (`1.2.1`), Espresso (`3.6.1`).
- **Müşayiətedici konteyner servisi (`ops/`)**: Python `3.12` (yalnız standart kitabxana — sıfır üçüncü tərəf Python paketi, minimal Trivy hücum səthi) + SQLite sxem miqrasiyaları.

## Nəzərdən keçirilmiş alternativlər

- **Java əvəzinə Kotlin**: NullPointerException riskinin azaldılması və Android ekosisteminin rəsmi birinci dərəcəli dili olması.
- **Jetpack Compose əvəzinə XML + ViewBinding + Material 3**: Mövcud kod bazası XML + Navigation Fragment əsaslı olduğundan, tətbiq məntiqini pozmadan Material 3 komponentlərinə (`MaterialCardView`, `CircularProgressIndicator`, `MaterialSwitch`, `TextInputLayout`) keçid ən az riskli və sürətli yol oldu.
- **PostgreSQL/MySQL əvəzinə Firestore + SQLite (companion)**: Mobil tətbiqdə birbaşa backend server saxlamaq əvəzinə Firebase Firestore istifadə olunur; konteyner xidmətində isə tək fayllı, sıfır konfiqurasiyalı SQLite miqrasiyaları tətbiq edilir.

---

## Asılılıqlar və Lisenziya Auditi

Bütün asılılıqların rəsmi Maven Central / Google Maven repozitoriyalarında mövcudluğu və lisenziyaları yoxlanılıb:

| Asılılıq | Versiya | Mənbə | Lisenziya | Məqsəd |
|---|---|---|---|---|
| `androidx.core:core-ktx` | `1.13.1` | Google Maven | Apache-2.0 | Android Kotlin genişləndirmələri |
| `androidx.appcompat:appcompat` | `1.7.0` | Google Maven | Apache-2.0 | Geri uyğunluq və Activity dəstəyi |
| `com.google.android.material:material` | `1.12.0` | Google Maven | Apache-2.0 | Material 3 UI komponentləri |
| `androidx.constraintlayout:constraintlayout` | `2.1.4` | Google Maven | Apache-2.0 | Çevik ekran düzülüşü |
| `androidx.activity:activity-ktx` | `1.9.1` | Google Maven | Apache-2.0 | Edge-to-edge və geri düyməsi API |
| `androidx.navigation:navigation-fragment-ktx` | `2.7.7` | Google Maven | Apache-2.0 | Fragment naviqasiyası |
| `androidx.navigation:navigation-ui-ktx` | `2.7.7` | Google Maven | Apache-2.0 | Naviqasiya UI bağlantıları |
| `androidx.preference:preference-ktx` | `1.2.1` | Google Maven | Apache-2.0 | Parametr yaddaşı köməkçiləri |
| `com.google.firebase:firebase-bom` | `33.12.0` | Google Maven | Apache-2.0 | Firebase versiya sinxronizasiyası |
| `com.google.firebase:firebase-firestore` | BoM (`25.1.3`) | Google Maven | Apache-2.0 | Cloud Firestore SDK |
| `junit:junit` | `4.13.2` | Maven Central | EPL-1.0 | Lokal unit testlər |
| `androidx.test.ext:junit` | `1.2.1` | Google Maven | Apache-2.0 | Android inteqrasiya testləri |
| `androidx.test.espresso:espresso-core` | `3.6.1` | Google Maven | Apache-2.0 | Avtomatlaşdırılmış UI testləri |
| `python:3.12-slim` (Docker) | `3.12` | Docker Official | PSF-2.0 | Müşayiətedici servis və `/health` |
