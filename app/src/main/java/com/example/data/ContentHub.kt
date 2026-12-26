package com.example.data

import com.example.data.local.GameProgressEntity

data class FactCard(
    val id: Int,
    val category: String,
    val title: String,
    val body: String,
    val colorKey: String,
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val progressCurrent: Int,
    val progressTarget: Int,
    val unlocked: Boolean,
    val colorKey: String,
)

data class DailyMission(
    val id: String,
    val title: String,
    val rewardText: String,
    val current: Int,
    val target: Int,
    val done: Boolean,
)

/**
 * Zengin eğitim içeriği merkezi:
 * - Zeki'nin Bilim, Uzay, Matematik ve Zekâ Bilgi Kartları (24 kart)
 * - 12 Dinamik Başarım Rozeti
 * - 3 Günlük Görev
 */
object ContentHub {

    val factCards: List<FactCard> = listOf(
        FactCard(1, "Uzay", "Satürn Suda Yüzebilir!", "Satürn'ün ortalama yoğunluğu sudan düşüktür; yeterince büyük bir okyanusa konsa yüzerdi.", "amber"),
        FactCard(2, "Matematik", "9'un Sihirli Çarpımı", "9'un herhangi bir rakamla çarpımındaki basamakların toplamı her zaman 9 eder! Örn: 9×7 = 63 → 6+3 = 9.", "cyan"),
        FactCard(3, "Bilim", "Işık Hızı Rekoru", "Işık saniyede yaklaşık 300.000 km yol alır; Dünya'nın etrafını 1 saniyede 7,5 kez dönebilir.", "violet"),
        FactCard(4, "Doğa", "Bal Asla Bozulmaz", "Arkeologlar antik mezarlarda binlerce yıllık yenilebilir bal bulmuştur çünkü nem oranı çok düşüktür.", "amber"),
        FactCard(5, "İnsan", "Beynin Enerji Tüketimi", "İnsan beyni vücut ağırlığının sadece %2'si kadardır ama günlük enerjinin yaklaşık %20'sini kullanır.", "emerald"),
        FactCard(6, "Uzay", "Venüs'ün Uzun Günü", "Venüs kendi etrafında o kadar yavaş döner ki 1 günü, Güneş etrafındaki 1 yılından daha uzundur.", "coral"),
        FactCard(7, "Mantık", "Fibonacci Doğada", "Ayçiçeği çekirdekleri ve çam kozalaklarının spiral sayıları çoğunlukla Fibonacci dizisine uyar: 1,1,2,3,5,8,13...", "cyan"),
        FactCard(8, "Bilim", "Ahtapotun 3 Kalbi", "Ahtapotların üç kalbi vardır; ikisi solungaçlara, biri tüm vücuda mavi renkli kan pompalar.", "violet"),
        FactCard(9, "Teknoloji", "İlk Bilgisayar Programcısı", "Ada Lovelace, 1843 yılında bir makine için tarihin ilk algoritmasını yazan kişi olarak kabul edilir.", "emerald"),
        FactCard(10, "Matematik", "Sıfırın Gücü", "0 sayısı matematikte hem 'hiçliği' hem de basamak değeri sisteminin temelini temsil eder.", "amber"),
        FactCard(11, "Uzay", "Ay Bizden Uzaklaşıyor", "Ay her yıl Dünya'dan yaklaşık 3,8 santimetre uzaklaşmaktadır.", "cyan"),
        FactCard(12, "Doğa", "Mavi Balinanın Sesi", "Mavi balinalar okyanus altında yüzlerce kilometre öteden duyulabilen güçlü sesler üretir.", "violet"),
        FactCard(13, "Kimya", "Su Donunca Genişler", "Çoğu madde soğuyunca büzüşürken su donarken genişler; bu yüzden buz suyun üzerinde yüzer.", "cyan"),
        FactCard(14, "Dil", "Türkçede Ünlü Uyumu", "Türkçe eklemeli bir dildir; kelimenin son ünlüsüne göre gelen eklerin sesi uyumlu biçimde değişir.", "emerald"),
        FactCard(15, "Fizik", "Ses Dalgaları", "Ses, katılarda havadan çok daha hızlı yayılır; çelik içinde yaklaşık 15 kat daha hızlıdır.", "amber"),
        FactCard(16, "Tarih", "Pusula ve Keşif", "Pusulanın icadı, denizcilerin yıldızlar görünmese bile yönlerini güvenle bulmalarını sağlamıştır.", "coral"),
        FactCard(17, "Matematik", "Asal Sayıların Sonsuzluğu", "Öklid, bundan 2300 yıl önce asal sayıların sonsuz tane olduğunu zarif bir kanıtla göstermiştir.", "violet"),
        FactCard(18, "Bilim", "Güneş Işığının Yolculuğu", "Güneş'ten çıkan bir ışık demetinin Dünya'ya ulaşması yaklaşık 8 dakika 20 saniye sürer.", "amber"),
        FactCard(19, "Hafıza", "Tekrar ve Uyku", "Öğrenilen bilgilerin uzun süreli hafızaya yerleşmesinde düzenli uyku büyük rol oynar.", "emerald"),
        FactCard(20, "Doğa", "Karıncaların Gücü", "Bir karınca kendi vücut ağırlığının 10 ila 50 katı kadar yük taşıyabilir.", "coral"),
        FactCard(21, "Uzay", "Mars'ın Kızıl Rengi", "Mars yüzeyindeki demir oksit (pas) tozu gezegene karakteristik kırmızımsı rengini verir.", "coral"),
        FactCard(22, "Teknoloji", "RAM Nedir?", "RAM, aktif oyun ve uygulamaların anlık verilerini çok hızlı okumak için kullanılan geçici bellektir.", "cyan"),
        FactCard(23, "Matematik", "Üçgenin İç Açıları", "Düzlemde her üçgenin üç iç açısının toplamı her zaman 180 derecedir.", "amber"),
        FactCard(24, "Bilim", "Klorofil ve Yapraklar", "Bitkilere yeşil rengini veren klorofil maddesi güneş ışığını soğurarak fotosentezi başlatır.", "emerald"),
    )

    fun computeBadges(
        progress: List<GameProgressEntity>,
        totalStars: Int,
        totalScore: Int,
        hasRunBenchmark: Boolean,
        totalPurgedAssets: Long,
        bestStreak: Int,
    ): List<AchievementBadge> {
        val completed = progress.count { it.stars > 0 }
        val mathDone = progress.count { it.worldId == "math" && it.stars > 0 }
        val scienceDone = progress.count { it.worldId == "science" && it.stars > 0 }
        val logicDone = progress.count { it.worldId == "logic" && it.stars > 0 }
        val wordDone = progress.count { it.worldId == "word" && it.stars > 0 }
        val memoryDone = progress.count { it.worldId == "memory" && it.stars > 0 }

        return listOf(
            AchievementBadge("first_win", "İlk Zafer", "1 oyun modülünü tamamla", "star", completed.coerceAtMost(1), 1, completed >= 1, "amber"),
            AchievementBadge("five_games", "Hızlı Öğrenci", "5 farklı modül tamamla", "rocket", completed.coerceAtMost(5), 5, completed >= 5, "cyan"),
            AchievementBadge("ten_games", "Zekâ Ustası", "10 farklı modül tamamla", "trophy", completed.coerceAtMost(10), 10, completed >= 10, "violet"),
            AchievementBadge("streak_3", "Alevli Seri", "Art arda 3 doğru yap", "fire", bestStreak.coerceAtMost(3), 3, bestStreak >= 3, "coral"),
            AchievementBadge("streak_5", "Kombo Efsanesi", "Art arda 5 doğru yap", "bolt", bestStreak.coerceAtMost(5), 5, bestStreak >= 5, "amber"),
            AchievementBadge("math_hero", "Sayı Pilotu", "2 Matematik oyunu bitir", "math", mathDone.coerceAtMost(2), 2, mathDone >= 2, "amber"),
            AchievementBadge("sci_hero", "Bilim Kâşifi", "2 Bilim oyunu bitir", "science", scienceDone.coerceAtMost(2), 2, scienceDone >= 2, "cyan"),
            AchievementBadge("logic_hero", "Mantık Mimarı", "2 Mantık oyunu bitir", "logic", logicDone.coerceAtMost(2), 2, logicDone >= 2, "violet"),
            AchievementBadge("word_hero", "Kelime Avcısı", "2 Kelime oyunu bitir", "word", wordDone.coerceAtMost(2), 2, wordDone >= 2, "emerald"),
            AchievementBadge("mem_hero", "Hafıza Şampiyonu", "2 Dikkat oyunu bitir", "memory", memoryDone.coerceAtMost(2), 2, memoryDone >= 2, "coral"),
            AchievementBadge("bench_pro", "Performans Uzmanı", "1 Mikro-Test çalıştır", "speed", if (hasRunBenchmark) 1 else 0, 1, hasRunBenchmark, "cyan"),
            AchievementBadge("clean_ram", "Bellek Koruyucusu", "5 varlığı temizle (Purge)", "clean", totalPurgedAssets.toInt().coerceAtMost(5), 5, totalPurgedAssets >= 5, "emerald"),
            AchievementBadge("star_15", "Yıldız Toplayıcı", "15 yıldız kazan", "star", totalStars.coerceAtMost(15), 15, totalStars >= 15, "amber"),
            AchievementBadge("score_500", "Puan Avcısı", "500 toplam puana ulaş", "trophy", totalScore.coerceAtMost(500), 500, totalScore >= 500, "emerald"),
        )
    }

    fun computeDailyMissions(
        completedCount: Int,
        bestStreak: Int,
        hasRunBenchmark: Boolean,
    ): List<DailyMission> = listOf(
        DailyMission(
            id = "m_play",
            title = "Günün İlk Modülünü Bitir",
            rewardText = "+1 Yıldız Hedefi",
            current = completedCount.coerceAtMost(1),
            target = 1,
            done = completedCount >= 1,
        ),
        DailyMission(
            id = "m_streak",
            title = "3'lü Doğru Seri Yakala",
            rewardText = "Kombo Bonusu",
            current = bestStreak.coerceAtMost(3),
            target = 3,
            done = bestStreak >= 3,
        ),
        DailyMission(
            id = "m_bench",
            title = "Cihaz Mikro-Testini Çalıştır",
            rewardText = "Otomatik Profil",
            current = if (hasRunBenchmark) 1 else 0,
            target = 1,
            done = hasRunBenchmark,
        ),
    )
}
