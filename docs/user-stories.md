# Tələblər və User Story-lər

Bu sənəd **Butabu** tətbiqi üçün funksional tələbləri, qəbul meyarlarını və müdafiənin mərkəzində dayanan **çətin hissə** üçün **Given–When–Then** ssenarilərini təsvir edir.

---

## User Story-lər

### US-1: Çətinlik səviyyəsinə görə komanda oyunu başlatmaq
**Oyunçu olaraq** `Sadə`, `Orta` və ya `Çətin` səviyyə seçib komanda oyununa başlamaq istəyirəm ki, iştirakçıların səviyyəsinə uyğun sözlərlə oynayaq.

**Qəbul meyarları:**
- Çətinlik ekranında `Sadə` (`sade`), `Orta` (`orta`) və `Çətin` (`cetin`) seçimləri göstərilir.
- Seçim edildikdə yüklənmə indikatoru görünür və ikiqat klikləmənin qarşısı alınır.
- Seçilən çətinlik üçün Firestore-dan sözlər çəkilir; əlaqə yoxdursa lokal bazadan həmin çətinliyə uyğun sözlər yüklənir.
- Oyun ekranı avtomatik açılır və taymer təyin olunmuş vaxtdan geriyə saymağa başlayır.

---

### US-2: Kateqoriyaya görə oyun oynamaq
**Oyunçu olaraq** `Əşya`, `Yer`, `Yemək` və ya `Heyvan` kateqoriyası seçib yalnız həmin mövzuda sözlərlə oynamaq istəyirəm.

**Qəbul meyarları:**
- Kateqoriya ekranında 4 mövzu kartı (`Əşya`, `Yer`, `Yemək`, `Heyvan`) göstərilir.
- Hər kateqoriyada ən azı 15 söz və hər söz üçün 4 tabu söz mövcuddur.
- Seçilmiş kateqoriyadan kənar sözlər sessiya hovuzuna daxil edilmir.

---

### US-3: Komanda növbəsi, raund keçidi və xal hesablaması (Çətin hissə)
**Komanda üzvü olaraq** hər raundda iki komandanın növbə ilə oynamasını, doğru/tabu/pas saylarının dəqiq hesablanmasını və son raund bitdikdə qalibin göstərilməsini istəyirəm.

**Qəbul meyarları:**
- Hər raundda əvvəlcə Komanda 1, sonra Komanda 2 oynayır; yalnız hər iki komanda oynadıqdan sonra raund nömrəsi artır.
- `roundTotal = 1` olduqda belə Komanda 1-dən sonra nəticə ekranına keçilmir, əvvəlcə Komanda 2 oynayır.
- Hər kart hərəkəti (`Doğru`, `Tabu`, `Pas`) yalnız bir dəfə sayılır (ikiqat sayılma baş vermir).
- Oyun bitdikdə və ya yarımçıq çıxıldıqda bütün statistikalar (`Team1`, `Team2`, `WordCounts`, `GameProperties.roundCurrent`) təmizlənir.

---

### US-4: Taymer idarəetməsi — fasilə, davam və xəbərdarlıq zəngi (Çətin hissə)
**Oyunçu olaraq** oyun zamanı taymeri dayandırmaq (pause), qaldığı saniyədən davam etdirmək (resume) və son 25% vaxtda vizual/səsli xəbərdarlıq almaq istəyirəm.

**Qəbul meyarları:**
- Fasilə zamanı taymer dayanır və `Doğru`, `Tabu`, `Pas`, `Geri` düymələri deaktiv olur.
- Davam etdirildikdə taymer dəqiq qaldığı millisaniyədən işləməyə davam edir (2-ci və sonrakı raundlarda da).
- Qalan vaxt ümumi vaxtın 25%-nə çatdıqda dairəvi taymer qırmızı rəngə keçir və xəbərdarlıq zəngi aktivdirsə raund ərzində yalnız bir dəfə çalınır (`MediaPlayer` resurs sızması olmadan azad edilir).

---

### US-5: Təkrarsız söz dövriyyəsi və əvvəlki sözə qayıtma (Çətin hissə)
**Oyunçu olaraq** eyni raundda ardıcıl eyni sözün təkrar düşməməsini, bütün sözlər bitdikdə siyahının xətasız yenilənməsini və səhvən keçilən əvvəlki sözə qayıda bilməyi istəyirəm.

**Qəbul meyarları:**
- Sessiya hovuzu statik siyahının nüsxəsidir; söz silindikdə əsas mənbə siyahısı boşalmır.
- Hovuz boşaldıqda mənbə siyahıdan avtomatik doldurulur (`NoSuchElementException` baş vermir).
- Geri (`return_last_word`) düyməsi əvvəlki sözü dublikat yaratmadan göstərir.

---

### US-6: Solo oyun rejimi və hərf ipucu
**Tək oyunçu olaraq** 6 ipucu sözə baxaraq hədəf sözü xanalara yazıb yoxlamaq və çətinlik çəkdikdə hərf ipucu almaq istəyirəm.

**Qəbul meyarları:**
- Hədəf sözün uzunluğuna uyğun xanalar avtomatik yaranır və ekrandan daşmır.
- Hərf daxil edildikdə kursor növbəti xanaya, Backspace basıldıqda əvvəlki xanaya keçir.
- Azərbaycan əlifbasındakı `İ`/`i` və `I`/`ı` fərqləri normallaşdırılaraq düzgün yoxlanır.
- İpucu düyməsi mövcud düzgün hərfləri pozmadan növbəti boş/səhv xanaya düzgün hərfi yazır.

---

### US-7: Yeni söz əlavə etmək və bulud/lokal yaddaş sinxronizasiyası (Çətin hissə)
**Oyunçu olaraq** öz sözümü və 4 tabu sözünü əlavə etmək istəyirəm ki, həm bulud bazasında saxlansın, həm də internet olmadıqda dərhal oyunda istifadə oluna bilsin.

**Qəbul meyarları:**
- Boş xana olduqda qeydiyyata icazə verilmir və xəbərdarlıq mesajı göstərilir.
- Söz deterministik ID ilə Firestore-a yazılır və eyni anda lokal sessiya keşinə əlavə olunur.
- Firestore cavab vermədikdə 3 saniyəlik timeout işə düşür və ekran donmur.

---

### US-8: Oyun parametrləri və komanda adlarının fərdiləşdirilməsi
**Oyunçu olaraq** raund vaxtını, pas sayını, xəbərdarlıq zəngini, komanda adlarını və raund sayını dəyişib saxlamaq istəyirəm.

**Qəbul meyarları:**
- Bütün parametrlər `SharedPreferences` daxilində saxlanır və dərhal `GameProperties` obyektinə tətbiq edilir.
- Boş və ya qeyri-rəqəmsal girişlərdə tətbiq çökmür (`NumberFormatException` baş vermir), etibarlı minimum dəyərlərə məhdudlaşdırılır (`time >= 5`, `passCount >= 0`, `roundTotal >= 1`).
- Komanda 1 və Komanda 2 adları bir-birindən asılı olmadan dəyişdirilə bilir.

---

## Çətin hissə üçün Given–When–Then ssenariləri

### Ssenari 1: Tək raundlu oyunda Komanda 2-nin növbəsinin itirilməməsi
```gherkin
Given raund sayı roundTotal = 1 olaraq təyin edilib
  And Team1.played = false, Team2.played = false, roundCurrent = 1
When Komanda 1-in vaxtı bitir və GameOverAlert açılır
Then düymə mətni "Başla" olur və "Növbəti: Komanda 2" göstərilir
  And Team1.played = true olur, roundCurrent hələ 1 qalır
When Komanda 2-nin vaxtı bitir və GameOverAlert açılır
Then düymə mətni "Nəticələr" olur və nextTeam gizlədilir
  And istifadəçi "Nəticələr" düyməsini basdıqda GameOverFragment açılır
```

### Ssenari 2: İkinci raundda taymerin fasilə və davam etdirilməsi
```gherkin
Given 1-ci raund başa çatıb və taymer onFinish() ilə millisUntilFinished = 0 olub
When 2-ci raund üçün customCountDownTimer.restart() çağırılır
  And 10 saniyə keçdikdən sonra istifadəçi pauseTimer() basır
  And sonra resumeTimer() basır
Then taymer 0-da qalmır, təxminən 50 saniyədən geriyə saymağa davam edir
```

### Ssenari 3: Pas limiti bitdikdə düymənin gizlədilməsi və növbəti raundda bərpası
```gherkin
Given passCount = 3 olaraq təyin edilib
When oyunçu 3 dəfə "Pas" düyməsini basır
Then nextWord = 3 olur və "Pas" düyməsi animasiya ilə gizlədilir (GONE)
  And sonrakı taymer tick-ləri onu yenidən görünən etmir
When raund bitir və növbəti komanda üçün yeni raund başlayır
Then WordCounts sıfırlanır və "Pas" düyməsi 3 sayğacı ilə yenidən görünən (VISIBLE) olur
```

### Ssenari 4: Firestore əlçatmaz olduqda avtomatik fallback və donmama zəmanəti
```gherkin
Given Cloud Firestore şəbəkə xətası və ya PERMISSION_DENIED qaytarır (və ya 5 saniyə cavab vermir)
When oyunçu "Sadə" çətinlik və ya "Heyvan" kateqoriyası seçir
Then FireStoreRepository maksimum 5 saniyə ərzində onFetchComplete callback-ni yalnız bir dəfə çağırır
  And wordList lokal Objects bazasından uyğun sözlərlə doldurulur
  And yüklənmə indikatoru gizlənir və GameFragment xətasız açılır
```

### Ssenari 5: Azərbaycan hərfləri ilə Solo rejimdə cavab yoxlanması
```gherkin
Given Solo rejimdə cari hədəf söz "İnək" və ya "Bakı"dır
When oyunçu xanalara "inək" və ya "BAKI" daxil edib "Yoxla" düyməsini basır
Then normalizeWord() Azərbaycan lokali (Locale("az")) ilə müqayisə aparır
  And cavab düzgün qəbul olunur, correctWord artır və növbəti söz açılır
```

### Ssenari 6: Müşayiətedici servisdə `/health` və baza yoxlaması
```gherkin
Given docker compose up ilə müşayiətedici servis və SQLite bazası qaldırılıb
When client GET /health sorğusu göndərir
Then servis HTTP 200 qaytarır
  And cavab JSON formatında {"status": "ok", "database": "ok", ...} ehtiva edir
  And stdout-a strukturlu JSON log yazılır
```
