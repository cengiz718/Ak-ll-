package com.example.data

data class EduAcademy(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val targetWorldId: String,
    val domainId: String,
    val requiredStars: Int,
    val colorKey: String,
    val extraFocus: String,
)

data class SmartCityBuilding(
    val id: String,
    val title: String,
    val district: String,
    val targetWorldId: String,
    val requiredStars: Int,
    val xFraction: Float, // 0..1 on canvas map
    val yFraction: Float, // 0..1 on canvas map
    val colorKey: String,
)

data class DiscoveryWorld(
    val id: String,
    val title: String,
    val description: String,
    val targetWorldId: String,
    val requiredStars: Int,
    val colorKey: String,
)

data class InteractiveStory(
    val id: String,
    val title: String,
    val ageLabel: String,
    val theme: String,
    val pages: List<String>,
    val reflectionQuestion: String,
    val colorKey: String,
)

data class ScreenFreeActivity(
    val id: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val materials: String,
    val instructions: String,
    val colorKey: String,
)

data class AssessmentMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val targetWorldId: String,
    val sampleGameOffset: Int,
    val badgeColorKey: String,
)

/**
 * AKILLI ZEKA platformunun 20 Eğitim Akademisi, 15 binalı 3D Akıllı Şehri,
 * 8 Keşif Dünyası, Etkileşimli Hikâyeleri, Ekran Dışı Aile Etkinlikleri ve
 * Akıllı Değerlendirme modülleri. Tüm öğeler gerçek oyun/veri akışlarına bağlıdır.
 */
object PlatformContent {

    val academies: List<EduAcademy> = listOf(
        EduAcademy("ac_math", 1, "Matematik Akademisi", "Sayılar, işlemler, geometri ve zihin problemleri", "math", "math", 0, "amber", "Zaman yönetimi & günlük hesap"),
        EduAcademy("ac_memory", 2, "Hafıza ve Dikkat Akademisi", "Kart eşleme, sıra hatırlama ve odaklanma", "memory", "memory", 0, "cyan", "Sabır ve tekrar stratejisi"),
        EduAcademy("ac_logic", 3, "Mantık ve Strateji Akademisi", "Örüntüler, çıkarım ve düşünme bulmacaları", "logic", "mental", 0, "violet", "Takım çalışması"),
        EduAcademy("ac_lang", 4, "Dil ve Kelime Akademisi", "Kelime haznesi, heceler ve okuduğunu anlama", "word", "language", 0, "emerald", "Hikâye oluşturma"),
        EduAcademy("ac_en", 5, "İngilizce ve Yabancı Dil", "Temel kelimeler ve Zeki ile İngilizce pratik", "word", "language", 1, "cyan", "Sesli iletişim"),
        EduAcademy("ac_science", 6, "Bilim ve Keşif Akademisi", "Deney mantığı, fizik ve uzay soruları", "science", "science", 1, "cyan", "Merak ve gözlem"),
        EduAcademy("ac_robotics", 7, "Robotik ve Mühendislik", "Sensörler, basit makineler ve tasarım adımları", "coding", "tech", 2, "violet", "Mekânsal düşünme"),
        EduAcademy("ac_coding", 8, "Kodlama ve Algoritma", "Döngüler, koşullar ve hata bulma", "coding", "tech", 2, "violet", "Problem parçalama"),
        EduAcademy("ac_art", 9, "Sanat ve Tasarım Akademisi", "Renkler, şekiller ve özgün çizim atölyesi", "creativity", "creativity", 0, "coral", "Yaratıcı ifade"),
        EduAcademy("ac_music", 10, "Müzik ve Ritim Akademisi", "Ritim kalıpları ve ses farkındalığı", "creativity", "creativity", 1, "amber", "İşitsel dikkat"),
        EduAcademy("ac_geo", 11, "Dünya ve Coğrafya", "Yönler, kıtalar, harita ve kültürler", "spatial", "spatial", 2, "cyan", "Küresel farkındalık"),
        EduAcademy("ac_nature", 12, "Doğa ve Çevre Akademisi", "Geri dönüşüm, mevsimler ve ekosistem", "science", "science", 1, "emerald", "Ekransız doğa görevi"),
        EduAcademy("ac_animals", 13, "Hayvanlar ve Canlılar", "Canlı türleri, yaşam alanları ve empati", "science", "science", 0, "emerald", "Canlılara saygı"),
        EduAcademy("ac_jobs", 14, "Meslekleri Keşfetme", "Farklı meslekler ve toplumda sorumluluk", "problem", "social", 2, "amber", "Hedef belirleme"),
        EduAcademy("ac_chess", 15, "Satranç ve Strateji", "Hamle planlama ve ileri görüşlülük", "logic", "executive", 3, "violet", "Öz denetim"),
        EduAcademy("ac_social", 16, "Sosyal İletişim Akademisi", "Arkadaşlık, paylaşma ve dinleme becerisi", "sel", "social", 0, "emerald", "Takım oyunu"),
        EduAcademy("ac_emotion", 17, "Duygusal Gelişim Akademisi", "Duygu tanıma, sakinleşme ve özgüven", "sel", "emotional", 0, "coral", "Kendini ifade etme"),
        EduAcademy("ac_health", 18, "Sağlıklı Yaşam ve Beslenme", "Dengeli tabak, uyku ve güvenli hareket", "life", "motor", 0, "emerald", "Hareket molası"),
        EduAcademy("ac_traffic", 19, "Trafik ve Güvenlik", "Yaya geçidi, kurallar ve güvenli internet", "life", "life", 1, "coral", "Acil yardım bilgisi"),
        EduAcademy("ac_finance", 20, "Günlük Yaşam ve Finans", "Kumbara, ihtiyaç-istek ve para hesabı", "finance", "financial", 1, "amber", "Sorumluluk bilinci"),
    )

    val cityBuildings: List<SmartCityBuilding> = listOf(
        SmartCityBuilding("b_math", "Matematik Okulu", "Bilgi Meydanı", "math", 0, 0.16f, 0.25f, "amber"),
        SmartCityBuilding("b_sci", "Bilim Merkezi", "Keşif Bulvarı", "science", 0, 0.48f, 0.18f, "cyan"),
        SmartCityBuilding("b_space", "Uzay İstasyonu", "Yıldız Tepesi", "science", 2, 0.82f, 0.18f, "violet"),
        SmartCityBuilding("b_zoo", "Hayvanat Bahçesi", "Yeşil Vadi", "sel", 0, 0.15f, 0.50f, "emerald"),
        SmartCityBuilding("b_lib", "Kütüphane", "Bilgi Meydanı", "word", 0, 0.42f, 0.44f, "emerald"),
        SmartCityBuilding("b_art", "Sanat Merkezi", "Hayal Sokağı", "creativity", 0, 0.68f, 0.40f, "coral"),
        SmartCityBuilding("b_music", "Müzik Okulu", "Hayal Sokağı", "creativity", 1, 0.87f, 0.45f, "amber"),
        SmartCityBuilding("b_robot", "Robot Fabrikası", "Tekno Kampüs", "coding", 1, 0.24f, 0.72f, "violet"),
        SmartCityBuilding("b_sport", "Spor Merkezi", "Yeşil Vadi", "life", 0, 0.50f, 0.68f, "emerald"),
        SmartCityBuilding("b_jobs", "Meslekler Merkezi", "Toplum Caddesi", "problem", 2, 0.78f, 0.68f, "amber"),
        SmartCityBuilding("b_en", "İngilizce Merkezi", "Bilgi Meydanı", "word", 1, 0.12f, 0.88f, "cyan"),
        SmartCityBuilding("b_nature", "Doğa Parkı", "Yeşil Vadi", "attention", 0, 0.34f, 0.88f, "emerald"),
        SmartCityBuilding("b_fin", "Finans Merkezi", "Toplum Caddesi", "finance", 2, 0.56f, 0.88f, "amber"),
        SmartCityBuilding("b_traffic", "Trafik Eğitim Parkı", "Toplum Caddesi", "life", 1, 0.74f, 0.88f, "coral"),
        SmartCityBuilding("b_lab", "Keşif Laboratuvarı", "Tekno Kampüs", "logic", 3, 0.90f, 0.86f, "cyan"),
    )

    val discoveryWorlds: List<DiscoveryWorld> = listOf(
        DiscoveryWorld("w_dino", "Dinozorlar Dünyası", "Fosil ipuçları, zaman sıralaması ve canlı türleri", "attention", 0, "amber"),
        DiscoveryWorld("w_ocean", "Okyanus Dünyası", "Deniz canlıları, renkler ve hafıza eşleşmesi", "memory", 0, "cyan"),
        DiscoveryWorld("w_space", "Uzay Keşif Dünyası", "Gezegenler, yörüngeler ve bilim soruları", "science", 2, "violet"),
        DiscoveryWorld("w_word", "Kelime Ormanı", "Hece köprüleri, eş anlam ve hikâye kapıları", "word", 0, "emerald"),
        DiscoveryWorld("w_robot", "Robotik Şehir", "Komut kartları, döngüler ve algoritmik rotalar", "coding", 1, "violet"),
        DiscoveryWorld("w_math", "Matematik Şehri", "Kule problemleri, kesirler ve şekil pazarı", "math", 0, "amber"),
        DiscoveryWorld("w_eco", "Doğa ve Çevre Dünyası", "Geri dönüşüm, su tasarrufu ve bitki bakımı", "life", 0, "emerald"),
        DiscoveryWorld("w_sci", "Bilim Dünyası", "Işık, ses, mıknatıs ve deney gözlemleri", "logic", 1, "cyan"),
    )

    val stories: List<InteractiveStory> = listOf(
        InteractiveStory(
            id = "st_zeki_star",
            title = "Zeki'nin Kayıp Yıldızı",
            ageLabel = "5–7 Yaş",
            theme = "Paylaşma ve Yardımlaşma",
            pages = listOf(
                "Zeki sabah uyandığında gökyüzündeki parlak yıldız haritasının bir parçasının eksik olduğunu gördü.",
                "Bahçede arkadaşları Ela ve Mert ile buluştu. 'Tek başıma ararsam uzun sürer, birlikte arayalım!' dedi.",
                "Her biri bahçenin farklı bir köşesine baktı. Mert yaprakların altında parlayan yıldızı buldu.",
                "Yıldızı haritaya geri koyduklarında bütün şehir neşeyle ışıldadı. Takım olunca her iş kolaylaşmıştı!",
            ),
            reflectionQuestion = "Zeki yıldızı tek başına aramak yerine neden arkadaşlarından yardım istedi?",
            colorKey = "amber",
        ),
        InteractiveStory(
            id = "st_bridge",
            title = "Sayı Köprüsü Macerası",
            ageLabel = "7–8 Yaş",
            theme = "Sabır ve Problem Çözme",
            pages = listOf(
                "Kelime Ormanı'nın kenarındaki derenin üstünde yalnızca doğru örüntüyle açılan bir köprü vardı.",
                "Taşlarda şu sayılar yazıyordu: 2, 4, 6, ... Sıradaki taşı yanlış seçtiklerinde köprü sakince başa döndü.",
                "Zeki 'Hiç sorun değil! İkişer ikişer saydığımızda hangi sayı gelir?' diye sordu.",
                "8 sayısına bastıklarında köprü parladı ve karşı kıyıdaki kütüphaneye ulaştılar.",
            ),
            reflectionQuestion = "Köprü ilk denemede açılmadığında ne yapmak işe yaradı?",
            colorKey = "cyan",
        ),
        InteractiveStory(
            id = "st_piggy",
            title = "Kumbaradaki Büyük Plan",
            ageLabel = "8–10 Yaş",
            theme = "İhtiyaç, İstek ve Tasarruf",
            pages = listOf(
                "Defne elindeki harçlığıyla hem renkli kalemler hem de hemen biten bir şeker almak istiyordu.",
                "Annesi ile birlikte bir kâğıda 'İhtiyaç' ve 'İstek' olmak üzere iki sütun çizdi.",
                "Kalemlerin resim projesi için uzun süre işe yarayacağını görünce önce biriktirmeye karar verdi.",
                "İki hafta sonra hem kalemlerini aldı hem de kumbarasında biraz para kaldı!",
            ),
            reflectionQuestion = "Senin için bir 'ihtiyaç' ile bir 'istek' arasındaki fark nedir?",
            colorKey = "emerald",
        ),
    )

    val screenFreeActivities: List<ScreenFreeActivity> = listOf(
        ScreenFreeActivity("sf_nature", "Renkli Yaprak Koleksiyonu", "Doğa Gözlemi", 15, "Kâğıt, 3 farklı yaprak", "Bahçeden veya parktan dökülmüş 3 farklı yaprak toplayıp şekillerini ve damarlarını karşılaştırın.", "emerald"),
        ScreenFreeActivity("sf_math", "Mutfakta Ölçü Oyunu", "Aileyle Matematik", 10, "Bardak, kaşık, kuru bakliyat", "Bir bardağın kaç kaşık dolduğunu tahmin edip sayarak ölçün.", "amber"),
        ScreenFreeActivity("sf_balance", "Tek Ayak Denge Yarışı", "Spor ve Hareket", 8, "Güvenli boş alan", "Güvenli bir yerde önce sağ, sonra sol ayakta 10'a kadar sayarak dengede durun.", "coral"),
        ScreenFreeActivity("sf_read", "Birlikte Hikâye Saati", "Okuma Görevi", 15, "Seçilen bir çocuk kitabı", "Hikâyeden bir sayfayı okuyup 'Kahramanın yerinde olsan ne yapardın?' sorusunu konuşun.", "cyan"),
        ScreenFreeActivity("sf_craft", "Kâğıt Gemi Deneyi", "Evde Bilim", 12, "Kâğıt, su dolu geniş kap", "Bir kâğıt gemi katlayın, suda yüzdürün ve üzerine kaç küçük boncuk koyabileceğinizi deneyin.", "violet"),
        ScreenFreeActivity("sf_room", "5 Dakika Oda Düzeni", "Yaşam Becerisi", 5, "Oyuncak sepeti", "Müzik eşliğinde 5 dakikada kitap ve oyuncakları türüne göre ayırıp yerleştirin.", "amber"),
    )

    val assessmentModes: List<AssessmentMode> = listOf(
        AssessmentMode("as_start", "Başlangıç Değerlendirmesi", "Yaşa uygun hafif keşif turu", "memory", 0, "cyan"),
        AssessmentMode("as_daily", "Günlük Hızlı Kontrol", "5 soruluk kısa pekiştirme", "attention", 5, "emerald"),
        AssessmentMode("as_weekly", "Haftalık Değerlendirme", "Haftanın karışık mantık turu", "logic", 12, "violet"),
        AssessmentMode("as_monthly", "Aylık Gelişim Turu", "Matematik ve problem çözme özeti", "math", 20, "amber"),
        AssessmentMode("as_reading", "Okuduğunu Anlama", "Kelime, anlam ve çıkarım", "word", 8, "emerald"),
        AssessmentMode("as_visual", "Görsel Algı Kontrolü", "Şekil, simetri ve uzamsal dikkat", "visual", 15, "cyan"),
    )
}
