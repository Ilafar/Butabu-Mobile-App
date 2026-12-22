package com.activity.butabu.objects

import com.activity.butabu.dataclasses.Words
import com.activity.butabu.dataclasses.WordsSolo

object Objects {

    val defaultMainWords: List<Words> = listOf(
        // ==================== ƏŞYA (Thing) ====================
        // Sadə
        Words("Telefon", "Əşya", "sade", "azerbaycan", listOf("Zəng", "Mobil", "Ekran", "Nömrə")),
        Words("Kitab", "Əşya", "sade", "azerbaycan", listOf("Oxumaq", "Səhifə", "Roman", "Vərəq")),
        Words("Qələm", "Əşya", "sade", "azerbaycan", listOf("Yazmaq", "Dəftər", "Mürəkkəb", "Məktəb")),
        Words("Saat", "Əşya", "sade", "azerbaycan", listOf("Vaxt", "Əqrəb", "Dəqiqə", "Qol")),
        Words("Açar", "Əşya", "sade", "azerbaycan", listOf("Qapı", "Kilid", "Açmaq", "Ev")),
        Words("Eynək", "Əşya", "sade", "azerbaycan", listOf("Göz", "Görmək", "Şüşə", "Günəş")),
        Words("Çanta", "Əşya", "sade", "azerbaycan", listOf("Məktəb", "Daşımaq", "Kitab", "Çiyin")),
        Words("Stul", "Əşya", "sade", "azerbaycan", listOf("Oturmaq", "Masa", "Ayaq", "Taxta")),
        // Orta
        Words("Kompüter", "Əşya", "orta", "azerbaycan", listOf("Ekran", "Klaviatura", "İnternet", "Siçan")),
        Words("Çətir", "Əşya", "orta", "azerbaycan", listOf("Yağış", "Su", "Açmaq", "İslanmaq")),
        Words("Güzgü", "Əşya", "orta", "azerbaycan", listOf("Əks", "Baxmaq", "Şüşə", "Üz")),
        Words("Qulaqlıq", "Əşya", "orta", "azerbaycan", listOf("Musiqi", "Səs", "Qulaq", "Dinləmək")),
        Words("Kamera", "Əşya", "orta", "azerbaycan", listOf("Şəkil", "Video", "Çəkmək", "Obyektiv")),
        Words("Soyuducu", "Əşya", "orta", "azerbaycan", listOf("Mətbəx", "Soyuq", "Yemək", "Buz")),
        // Çətin
        Words("Kompas", "Əşya", "cetin", "azerbaycan", listOf("Şimal", "İstiqamət", "Maqnit", "Xəritə")),
        Words("Mikroskop", "Əşya", "cetin", "azerbaycan", listOf("Kiçik", "Böyütmək", "Laboratoriya", "Hüceyrə")),
        Words("Teleskop", "Əşya", "cetin", "azerbaycan", listOf("Ulduz", "Kosmos", "Baxmaq", "Planet")),
        Words("Metronom", "Əşya", "cetin", "azerbaycan", listOf("Ritm", "Musiqi", "Temp", "Səs")),
        Words("Barometr", "Əşya", "cetin", "azerbaycan", listOf("Təzyiq", "Hava", "Ölçmək", "Atmosfer")),

        // ==================== YER (Place) ====================
        // Sadə
        Words("Məktəb", "Yer", "sade", "azerbaycan", listOf("Dərs", "Müəllim", "Şagird", "Sinif")),
        Words("Dəniz", "Yer", "sade", "azerbaycan", listOf("Su", "Dalğa", "Çimərlik", "Qum")),
        Words("Park", "Yer", "sade", "azerbaycan", listOf("Ağac", "Gəzmək", "Skamya", "Yaşıllıq")),
        Words("Bazar", "Yer", "sade", "azerbaycan", listOf("Almaq", "Satmaq", "Meyvə", "Pul")),
        Words("Meşə", "Yer", "sade", "azerbaycan", listOf("Ağac", "Heyvan", "Yaşıl", "Təbiət")),
        Words("Xəstəxana", "Yer", "sade", "azerbaycan", listOf("Həkim", "Xəstə", "Dərman", "Tibb")),
        Words("Kənd", "Yer", "sade", "azerbaycan", listOf("Şəhər", "Həyət", "Təbiət", "Ferma")),
        // Orta
        Words("Kitabxana", "Yer", "orta", "azerbaycan", listOf("Kitab", "Oxumaq", "Sakit", "Rəf")),
        Words("Hava limanı", "Yer", "orta", "azerbaycan", listOf("Təyyarə", "Uçmaq", "Səyahət", "Bilet")),
        Words("Stadion", "Yer", "orta", "azerbaycan", listOf("Futbol", "Azarkeş", "Oyun", "Meydança")),
        Words("Muzey", "Yer", "orta", "azerbaycan", listOf("Tarix", "Əsər", "Sərgi", "Qədim")),
        Words("Kinoteatr", "Yer", "orta", "azerbaycan", listOf("Film", "Ekran", "Bilet", "Popkorn")),
        Words("Səhra", "Yer", "orta", "azerbaycan", listOf("Qum", "İsti", "Susuz", "Dəvə")),
        // Çətin
        Words("Rəsədxana", "Yer", "cetin", "azerbaycan", listOf("Ulduz", "Teleskop", "Astronomiya", "Səma")),
        Words("Arxipelaq", "Yer", "cetin", "azerbaycan", listOf("Ada", "Dəniz", "Qrup", "Okean")),
        Words("Labirint", "Yer", "cetin", "azerbaycan", listOf("Yol", "Azmaq", "Divar", "Çıxış")),
        Words("Katakomba", "Yer", "cetin", "azerbaycan", listOf("Yeraltı", "Tunel", "Qədim", "Qaranlıq")),
        Words("Amfiteatr", "Yer", "cetin", "azerbaycan", listOf("Səhnə", "Qədim", "Tamaşa", "Dairəvi")),

        // ==================== YEMƏK (Food) ====================
        // Sadə
        Words("Plov", "Yemək", "sade", "azerbaycan", listOf("Düyü", "Zəfəran", "Qazmaq", "Milli")),
        Words("Dolma", "Yemək", "sade", "azerbaycan", listOf("Yarpaq", "Ət", "Bükmək", "Üzüm")),
        Words("Çörək", "Yemək", "sade", "azerbaycan", listOf("Un", "Təndir", "Bişirmək", "Süfrə")),
        Words("Alma", "Yemək", "sade", "azerbaycan", listOf("Meyvə", "Qırmızı", "Ağac", "Quba")),
        Words("Pendir", "Yemək", "sade", "azerbaycan", listOf("Süd", "Səhər", "Ağ", "Duzlu")),
        Words("Şorba", "Yemək", "sade", "azerbaycan", listOf("İsti", "Qaşıq", "Sulu", "Kasa")),
        Words("Kabab", "Yemək", "sade", "azerbaycan", listOf("Manqal", "Ət", "Şiş", "Köz")),
        // Orta
        Words("Paxlava", "Yemək", "orta", "azerbaycan", listOf("Şirniyyat", "Novruz", "Qoz", "Şərbət")),
        Words("Qutab", "Yemək", "orta", "azerbaycan", listOf("Göyərti", "Xəmir", "Sac", "Sumaq")),
        Words("Düşbərə", "Yemək", "orta", "azerbaycan", listOf("Xəmir", "Kiçik", "Ət", "Sirkə")),
        Words("Piti", "Yemək", "orta", "azerbaycan", listOf("Şəki", "Saxsı", "Noxud", "Ət")),
        Words("Dondurma", "Yemək", "orta", "azerbaycan", listOf("Soyuq", "Yay", "Şirin", "Süd")),
        Words("Xəngəl", "Yemək", "orta", "azerbaycan", listOf("Xəmir", "Qatıq", "Sarımsaq", "Qış")),
        // Çətin
        Words("Ləvəngi", "Yemək", "cetin", "azerbaycan", listOf("Qoz", "Soğan", "Toyuq", "Lənkəran")),
        Words("Tiramisu", "Yemək", "cetin", "azerbaycan", listOf("İtaliya", "Qəhvə", "Desert", "Krem")),
        Words("Suşi", "Yemək", "cetin", "azerbaycan", listOf("Yaponiya", "Balıq", "Düyü", "Çubuq")),
        Words("Krusan", "Yemək", "cetin", "azerbaycan", listOf("Fransa", "Xəmir", "Aypara", "Səhər")),
        Words("Avokado", "Yemək", "cetin", "azerbaycan", listOf("Yaşıl", "Salat", "Çəyirdək", "Tropik")),

        // ==================== HEYVAN (Animal) ====================
        // Sadə
        Words("Pişik", "Heyvan", "sade", "azerbaycan", listOf("Miyav", "Ev", "Siçan", "Bığ")),
        Words("İt", "Heyvan", "sade", "azerbaycan", listOf("Hürmək", "Sadiq", "Sümük", "Dost")),
        Words("At", "Heyvan", "sade", "azerbaycan", listOf("Minmək", "Yarış", "Yəhər", "Nal")),
        Words("İnək", "Heyvan", "sade", "azerbaycan", listOf("Süd", "Ot", "Kənd", "Buynuz")),
        Words("Şir", "Heyvan", "sade", "azerbaycan", listOf("Meşə", "Kral", "Yal", "Afrika")),
        Words("Ayı", "Heyvan", "sade", "azerbaycan", listOf("Bal", "Qış", "Yuxu", "Meşə")),
        Words("Balıq", "Heyvan", "sade", "azerbaycan", listOf("Su", "Üzmək", "Dəniz", "Üzgəc")),
        // Orta
        Words("Zürafə", "Heyvan", "orta", "azerbaycan", listOf("Uzun", "Boyun", "Afrika", "Yarpaq")),
        Words("Dəvə", "Heyvan", "orta", "azerbaycan", listOf("Səhra", "Hürgüc", "Su", "Qum")),
        Words("Tısbağa", "Heyvan", "orta", "azerbaycan", listOf("Yavaş", "Qabıq", "Sürünən", "Yaşıl")),
        Words("Qartal", "Heyvan", "orta", "azerbaycan", listOf("Uçmaq", "Dağ", "Qanad", "Yırtıcı")),
        Words("Pinqvin", "Heyvan", "orta", "azerbaycan", listOf("Buz", "Antarktida", "Quş", "Ağ-qara")),
        Words("Kenquru", "Heyvan", "orta", "azerbaycan", listOf("Avstraliya", "Tullanmaq", "Kisə", "Bala")),
        // Çətin
        Words("Xameleon", "Heyvan", "cetin", "azerbaycan", listOf("Rəng", "Dəyişmək", "Kərtənkələ", "Gizlənmək")),
        Words("Delfin", "Heyvan", "cetin", "azerbaycan", listOf("Dəniz", "Ağıllı", "Üzmək", "Məməli")),
        Words("Flaminqo", "Heyvan", "cetin", "azerbaycan", listOf("Çəhrayı", "Quş", "Ayaq", "Göl")),
        Words("Timsah", "Heyvan", "cetin", "azerbaycan", listOf("Çay", "Diş", "Yaşıl", "Sürünən")),
        Words("Bayquş", "Heyvan", "cetin", "azerbaycan", listOf("Gecə", "Quş", "Göz", "Meşə")),
        Words("Səkkizayaq", "Heyvan", "cetin", "azerbaycan", listOf("Okean", "Qol", "Mürəkkəb", "Dəniz"))
    )

    val defaultSoloWords: List<WordsSolo> = listOf(
        WordsSolo("Kitab", "azerbaycan", listOf("Oxumaq", "Səhifə", "Roman", "Müəllif", "Kitabxana", "Vərəq")),
        WordsSolo("Günəş", "azerbaycan", listOf("Səma", "İşıq", "İsti", "Sarı", "Səhər", "Ulduz")),
        WordsSolo("Dəniz", "azerbaycan", listOf("Su", "Dalğa", "Gəmi", "Qum", "Mavi", "Çimərlik")),
        WordsSolo("Pişik", "azerbaycan", listOf("Miyav", "Ev", "Bığ", "Siçan", "Süd", "Yumşaq")),
        WordsSolo("Qələm", "azerbaycan", listOf("Yazmaq", "Dəftər", "Məktəb", "Mürəkkəb", "Kağız", "Rəsm")),
        WordsSolo("Futbol", "azerbaycan", listOf("Top", "Qol", "Qapı", "Komanda", "Stadion", "Hakim")),
        WordsSolo("Yağış", "azerbaycan", listOf("Bulud", "Damcı", "Çətir", "Payız", "Su", "Hava")),
        WordsSolo("Məktəb", "azerbaycan", listOf("Müəllim", "Şagird", "Sinif", "Dərs", "Zəng", "Lövhə")),
        WordsSolo("Telefon", "azerbaycan", listOf("Zəng", "Mesaj", "Ekran", "Mobil", "Nömrə", "Tətbiq")),
        WordsSolo("Saat", "azerbaycan", listOf("Vaxt", "Dəqiqə", "Saniyə", "Əqrəb", "Qol", "Zəngli")),
        WordsSolo("Açar", "azerbaycan", listOf("Qapı", "Kilid", "Metal", "Ev", "Açmaq", "Cib")),
        WordsSolo("Alma", "azerbaycan", listOf("Meyvə", "Qırmızı", "Yaşıl", "Quba", "Ağac", "Şirin")),
        WordsSolo("Plov", "azerbaycan", listOf("Düyü", "Zəfəran", "Qazmaq", "Bayram", "Milli", "Süfrə")),
        WordsSolo("Qartal", "azerbaycan", listOf("Uçmaq", "Qanad", "Dağ", "Yırtıcı", "Səma", "Quş")),
        WordsSolo("Meşə", "azerbaycan", listOf("Ağac", "Yaşıl", "Yarpaq", "Heyvan", "Təbiət", "Oksigen")),
        WordsSolo("Güzgü", "azerbaycan", listOf("Əks", "Şüşə", "Baxmaq", "Üz", "Parlaq", "Divar")),
        WordsSolo("Çətir", "azerbaycan", listOf("Yağış", "Açmaq", "Su", "İslanmaq", "Əl", "Külək")),
        WordsSolo("Qış", "azerbaycan", listOf("Qar", "Soyuq", "Buz", "Şaxta", "Dekabr", "Fəsil")),
        WordsSolo("Bakı", "azerbaycan", listOf("Paytaxt", "Xəzər", "Külək", "Qız Qalası", "Bulvar", "Şəhər")),
        WordsSolo("Musiqi", "azerbaycan", listOf("Səs", "Not", "Mahnı", "Alət", "Ritm", "Dinləmək")),
        WordsSolo("Ulduz", "azerbaycan", listOf("Gecə", "Səma", "Parlaq", "Kosmos", "Ay", "Uzaq")),
        WordsSolo("Gəmi", "azerbaycan", listOf("Dəniz", "Kapitan", "Liman", "Səyahət", "Su", "Yelkən")),
        WordsSolo("Çörək", "azerbaycan", listOf("Un", "Təndir", "İsti", "Süfrə", "Bişirmək", "Buğda")),
        WordsSolo("Təyyarə", "azerbaycan", listOf("Uçmaq", "Qanad", "Pilot", "Səma", "Bilet", "Bulud")),
        WordsSolo("Şir", "azerbaycan", listOf("Afrika", "Kral", "Yal", "Yırtıcı", "Nərilti", "Meşə")),
        WordsSolo("Balıq", "azerbaycan", listOf("Su", "Üzmək", "Üzgəc", "Dəniz", "Çay", "Tilov")),
        WordsSolo("Kamera", "azerbaycan", listOf("Şəkil", "Video", "Çəkmək", "Flaş", "Obyektiv", "Xatirə")),
        WordsSolo("Səhra", "azerbaycan", listOf("Qum", "İsti", "Dəvə", "Günəş", "Susuz", "Kaktus")),
        WordsSolo("Həkim", "azerbaycan", listOf("Xəstəxana", "Dərman", "Ağ xalat", "Müalicə", "Sağlamlıq", "Tibb")),
        WordsSolo("Dolma", "azerbaycan", listOf("Yarpaq", "Üzüm", "Ət", "Düyü", "Qazan", "Milli"))
    )

    fun getDefaultMainWordsFiltered(searchWith: String, searchValue: String): List<Words> {
        return when (searchWith) {
            "difficulty" -> defaultMainWords.filter { it.difficulty.equals(searchValue, ignoreCase = true) }
            "category" -> defaultMainWords.filter { it.category.equals(searchValue, ignoreCase = true) }
            else -> defaultMainWords
        }
    }
}
