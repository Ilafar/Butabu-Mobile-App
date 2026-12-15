## Nə dəyişdi?
<!-- Dəyişikliklərin qısa və konkret xülasəsini yazın -->
-

## Niyə?
<!-- Bu dəyişiklik hansı tələbi, user story-ni (məs. US-3) və ya xətanı həll edir? -->
-

## Necə test olundu?
<!-- İşə salınan test əmrlərini və nəticələrini qeyd edin -->
- [ ] `./gradlew testDebugUnitTest jacocoTestReport`
- [ ] `./gradlew lintDebug`
- [ ] `python -m unittest discover -s ops -p "test_*.py" -v`
- [ ] `docker compose up --build` və `GET /health` yoxlaması

## AI istifadəsi (Hansı hissəni AI yazıb?)
<!-- Kurs qaydalarına uyğun olaraq AI alətinin kömək etdiyi fayl və hissələri açıq qeyd edin -->
- **AI tərəfindən yazılan / kömək edilən hissələr**:
- **Komanda tərəfindən yoxlanılan hissələr**:

## Yoxlama siyahısı (Checklist)
- [ ] Dəyişikliklər kiçik və başqa komanda üzvü tərəfindən icmal oluna bilən ölçüdədir
- [ ] Əlavə edilən hər yeni asılılığın real olduğu və lisenziyası (`docs/adr/ADR-002-technology-stack.md`) yoxlanılıb
- [ ] Çətin hissənin testləri sətir-sətir yoxlanılıb və bütün testlər yaşıl keçir
- [ ] Heç bir gizli açar (`*.jks`, `keystore.properties`, token) commit edilməyib
