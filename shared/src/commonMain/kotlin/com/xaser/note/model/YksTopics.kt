package com.xaser.note.model

/**
 * TYT / AYT konu başlıkları (MEB ortaöğretim programı ve ÖSYM YKS kapsamına göre derlenen yaygın konu listesi).
 * Program hücresine konu seçerken kullanılır; liste dışı konu elle de yazılabilir.
 */
object YksTopics {
    class Subject(val name: String, val topics: List<String>)

    val ALL: List<Subject> = listOf(
        Subject("TYT Matematik", listOf(
            "Temel Kavramlar", "Sayı Basamakları", "Bölme ve Bölünebilme", "EBOB – EKOK", "Rasyonel Sayılar",
            "Basit Eşitsizlikler", "Mutlak Değer", "Üslü Sayılar", "Köklü Sayılar", "Çarpanlara Ayırma",
            "Oran – Orantı", "Denklem Çözme", "Sayı Problemleri", "Kesir Problemleri", "Yaş Problemleri",
            "Hareket Problemleri", "İşçi Problemleri", "Yüzde Problemleri", "Kâr – Zarar Problemleri",
            "Karışım Problemleri", "Grafik Problemleri", "Rutin Olmayan Problemler", "Kümeler", "Kartezyen Çarpım",
            "Mantık", "Fonksiyonlar", "Polinomlar", "2. Dereceden Denklemler", "Permütasyon", "Kombinasyon",
            "Binom", "Olasılık", "Veri – İstatistik", "Sayısal Mantık",
        )),
        Subject("AYT Matematik", listOf(
            "Fonksiyonlar", "Polinomlar", "2. Dereceden Denklemler", "Parabol", "Eşitsizlikler",
            "Permütasyon – Kombinasyon – Olasılık", "Binom", "Logaritma", "Diziler", "Seriler",
            "Trigonometri", "Karmaşık Sayılar", "Limit ve Süreklilik", "Türev", "Türev Uygulamaları",
            "İntegral", "Belirli İntegral ve Alan",
        )),
        Subject("Geometri", listOf(
            "Doğruda ve Üçgende Açılar", "Dik Üçgen", "İkizkenar ve Eşkenar Üçgen", "Üçgende Açıortay",
            "Üçgende Kenarortay", "Üçgende Eşlik ve Benzerlik", "Üçgende Alan", "Açı – Kenar Bağıntıları",
            "Çokgenler", "Dörtgenler", "Paralelkenar", "Eşkenar Dörtgen", "Dikdörtgen", "Kare", "Yamuk", "Deltoid",
            "Çember ve Daire", "Analitik Geometri – Nokta", "Analitik Geometri – Doğru", "Dönüşüm Geometrisi",
            "Çemberin Analitiği", "Katı Cisimler", "Prizmalar", "Piramitler", "Silindir – Koni – Küre",
        )),
        Subject("TYT Fizik", listOf(
            "Fizik Bilimine Giriş", "Madde ve Özellikleri", "Hareket ve Kuvvet", "Newton'un Hareket Yasaları",
            "İş, Güç ve Enerji", "Isı ve Sıcaklık", "Genleşme", "Elektrostatik", "Elektrik Akımı ve Devreler",
            "Manyetizma", "Basınç", "Kaldırma Kuvveti", "Dalgalar", "Optik – Aydınlanma", "Gölge", "Düzlem Ayna",
            "Küresel Aynalar", "Kırılma", "Mercekler", "Renkler",
        )),
        Subject("AYT Fizik", listOf(
            "Vektörler", "Bağıl Hareket", "Newton'un Hareket Yasaları", "Bir Boyutta Sabit İvmeli Hareket",
            "İki Boyutta Hareket (Atışlar)", "Enerji ve Hareket", "İtme ve Çizgisel Momentum", "Tork", "Denge",
            "Basit Makineler", "Elektriksel Kuvvet ve Alan", "Elektriksel Potansiyel", "Düzgün Elektrik Alan ve Sığa",
            "Sığaçlar", "Manyetizma ve Elektromanyetik İndüklenme", "Alternatif Akım", "Transformatörler",
            "Çembersel Hareket", "Dönerek Öteleme", "Açısal Momentum", "Kütle Çekim ve Kepler Yasaları",
            "Basit Harmonik Hareket", "Dalga Mekaniği", "Atom Fiziğine Giriş ve Radyoaktivite",
            "Modern Fizik", "Özel Görelilik", "Fotoelektrik Olay", "Compton Saçılması",
            "Modern Fiziğin Teknolojideki Uygulamaları",
        )),
        Subject("TYT Kimya", listOf(
            "Kimya Bilimi", "Atom ve Yapısı", "Periyodik Sistem", "Kimyasal Türler Arası Etkileşimler",
            "Maddenin Halleri", "Doğa ve Kimya", "Kimyanın Temel Kanunları", "Mol Kavramı",
            "Kimyasal Hesaplamalar", "Karışımlar", "Asitler, Bazlar ve Tuzlar", "Kimya Her Yerde",
        )),
        Subject("AYT Kimya", listOf(
            "Modern Atom Teorisi", "Gazlar", "Sıvı Çözeltiler ve Çözünürlük", "Kimyasal Tepkimelerde Enerji",
            "Kimyasal Tepkimelerde Hız", "Kimyasal Denge", "Asit – Baz Dengesi", "Çözünürlük Dengesi",
            "Kimya ve Elektrik (Elektrokimya)", "Karbon Kimyasına Giriş", "Organik Bileşikler",
            "Hidrokarbonlar", "Fonksiyonel Gruplar", "Enerji Kaynakları ve Bilimsel Gelişmeler",
        )),
        Subject("TYT Biyoloji", listOf(
            "Canlıların Ortak Özellikleri", "Canlıların Temel Bileşenleri", "Hücre ve Organeller",
            "Madde Geçişleri", "Canlıların Sınıflandırılması", "Hücre Bölünmeleri", "Mitoz", "Mayoz",
            "Eşeyli ve Eşeysiz Üreme", "Kalıtım", "Ekosistem Ekolojisi", "Güncel Çevre Sorunları",
        )),
        Subject("AYT Biyoloji", listOf(
            "Sinir Sistemi", "Endokrin Sistem", "Duyu Organları", "Destek ve Hareket Sistemi", "Sindirim Sistemi",
            "Dolaşım Sistemi", "Bağışıklık Sistemi", "Solunum Sistemi", "Boşaltım Sistemi", "Üreme Sistemi",
            "Komünite ve Popülasyon Ekolojisi", "Nükleik Asitler", "Genetik Şifre ve Protein Sentezi (Genden Proteine)",
            "Canlılık ve Enerji", "Fotosentez", "Kemosentez", "Hücresel Solunum", "Bitki Biyolojisi",
            "Canlılar ve Çevre",
        )),
        Subject("Türkçe", listOf(
            "Sözcükte Anlam", "Cümlede Anlam", "Paragraf", "Ses Bilgisi", "Yazım Kuralları", "Noktalama İşaretleri",
            "Sözcük Yapısı", "Sözcük Türleri", "İsimler", "Sıfatlar", "Zamirler", "Zarflar", "Edat – Bağlaç – Ünlem",
            "Fiiller", "Ek Fiil", "Fiilimsiler", "Cümlenin Ögeleri", "Cümle Türleri", "Anlatım Bozuklukları",
        )),
        Subject("Edebiyat", listOf(
            "Güzel Sanatlar ve Edebiyat", "Coşku ve Heyecanı Dile Getiren Metinler (Şiir)", "Şiir Bilgisi",
            "Söz Sanatları", "Olay Çevresinde Oluşan Metinler", "Öğretici Metinler", "İslamiyet Öncesi Türk Edebiyatı",
            "Geçiş Dönemi Edebiyatı", "Halk Edebiyatı", "Divan Edebiyatı", "Tanzimat Edebiyatı", "Servet-i Fünun",
            "Fecr-i Âti", "Milli Edebiyat", "Cumhuriyet Dönemi Edebiyatı", "Edebi Akımlar", "Dünya Edebiyatı",
        )),
        Subject("Tarih", listOf(
            "Tarih Bilimi", "İlk Çağ Uygarlıkları", "İlk Türk Devletleri", "İslam Tarihi", "Türk-İslam Devletleri",
            "Türkiye Tarihi (Selçuklu)", "Beylikten Devlete Osmanlı", "Dünya Gücü Osmanlı", "Osmanlı Kültür ve Medeniyeti",
            "Arayış Yılları", "Değişim Çağında Avrupa", "Diplomasi ve Değişim", "En Uzun Yüzyıl",
            "20. Yüzyıl Başlarında Osmanlı", "Milli Mücadele", "Atatürk İlkeleri ve İnkılapları",
            "Atatürk Dönemi Dış Politika", "II. Dünya Savaşı", "Soğuk Savaş Dönemi", "Yumuşama Dönemi", "Küreselleşen Dünya",
        )),
        Subject("Coğrafya", listOf(
            "Doğa ve İnsan", "Dünya'nın Şekli ve Hareketleri", "Harita Bilgisi", "İklim Bilgisi", "Yerin Şekillenmesi",
            "İç ve Dış Kuvvetler", "Su – Toprak – Bitki", "Nüfus", "Göç", "Yerleşme", "Ekonomik Faaliyetler",
            "Türkiye'nin Yer Şekilleri", "Bölgeler", "Uluslararası Ulaşım Hatları", "Çevre ve Toplum", "Doğal Afetler",
        )),
        Subject("Felsefe", listOf(
            "Felsefeye Giriş", "Bilgi Felsefesi", "Varlık Felsefesi", "Ahlak Felsefesi", "Sanat Felsefesi",
            "Din Felsefesi", "Siyaset Felsefesi", "Bilim Felsefesi", "Mantık", "Psikoloji", "Sosyoloji",
        )),
        Subject("Din Kültürü", listOf(
            "Bilgi ve İnanç", "Din ve İslam", "İslam ve İbadet", "Gençlik ve Değerler", "Allah İnsan İlişkisi",
            "Hz. Muhammed", "Vahiy ve Akıl", "İslam Düşüncesinde Yorumlar", "Din, Kültür ve Medeniyet",
        )),
    )

    fun byName(n: String) = ALL.firstOrNull { it.name == n }

    /**
     * Satır adına en uygun ders listeleri ("AYT Fizik" → AYT Fizik; "Kimya" → TYT + AYT Kimya;
     * "Dil Bilgisi / Sosyal" → Türkçe, Tarih, Coğrafya, Felsefe, Din).
     */
    fun forRow(row: String): List<Subject> {
        val r = row.lowercase()
        val tyt = "tyt" in r; val ayt = "ayt" in r
        fun pick(vararg names: String) = names.mapNotNull { byName(it) }
        fun level(base: String) = when {
            tyt -> pick("TYT $base"); ayt -> pick("AYT $base"); else -> pick("TYT $base", "AYT $base")
        }
        return when {
            "geo" in r -> pick("Geometri")
            "mat" in r -> level("Matematik")
            "fiz" in r -> level("Fizik")
            "kim" in r -> level("Kimya")
            "biy" in r -> level("Biyoloji")
            "edeb" in r -> pick("Edebiyat")
            "tarih" in r -> pick("Tarih")
            "coğ" in r || "cog" in r -> pick("Coğrafya")
            "felse" in r -> pick("Felsefe")
            "din" in r && "dil" !in r -> pick("Din Kültürü")
            "türk" in r || "turk" in r || "dil" in r || "paragraf" in r -> pick("Türkçe") + if ("sosyal" in r) pick("Tarih", "Coğrafya", "Felsefe", "Din Kültürü") else emptyList()
            "sosyal" in r -> pick("Tarih", "Coğrafya", "Felsefe", "Din Kültürü")
            else -> emptyList()
        }
    }

    /** Satır ekleme penceresindeki hazır ders adları */
    val ROW_PRESETS = listOf(
        "TYT Matematik", "AYT Matematik", "Geometri", "TYT Fizik", "AYT Fizik", "Kimya", "TYT Kimya", "AYT Kimya",
        "Biyoloji", "TYT Biyoloji", "AYT Biyoloji", "Türkçe", "Paragraf", "Dil Bilgisi / Sosyal", "Edebiyat",
        "Tarih", "Coğrafya", "Felsefe", "Din Kültürü", "Tarih-Coğrafya-Felsefe", "Deneme",
    )
}
