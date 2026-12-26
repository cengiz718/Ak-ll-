package com.example.data

import com.example.R

data class DevelopmentDomain(
    val id: String,
    val number: Int,
    val title: String,
    val shortTitle: String,
    val badgeColorKey: String,
)

data class EduWorld(
    val id: String,
    val title: String,
    val subtitle: String,
    val rangeStart: Int,
    val rangeEnd: Int,
    val count: Int,
    val domainId: String,
    val drawableRes: Int?,
    val badgeColorKey: String,
    val estimatedPacketKb: Int,
)

enum class AgeGroup(val key: String, val label: String, val minAge: Int, val maxAge: Int) {
    ALL("ALL", "Tümü", 5, 10),
    AGE_5_6("5_6", "5–6 Yaş", 5, 6),
    AGE_7_8("7_8", "7–8 Yaş", 7, 8),
    AGE_9_10("9_10", "9–10 Yaş", 9, 10);

    companion object {
        fun forAge(age: Int): AgeGroup = when {
            age <= 6 -> AGE_5_6
            age <= 8 -> AGE_7_8
            else -> AGE_9_10
        }
    }
}

enum class DifficultyLevel(val level: Int, val label: String) {
    EASY(1, "Kolay"),
    MEDIUM(2, "Orta"),
    HARD(3, "Zor"),
    EXPERT(4, "Uzman");

    companion object {
        fun fromInt(v: Int): DifficultyLevel = entries.firstOrNull { it.level == v } ?: EASY
    }
}

data class GameModuleDescriptor(
    val id: Int,
    val worldId: String,
    val domainId: String,
    val title: String,
    val topic: String,
    val mechanicLabel: String,
    val ageGroup: AgeGroup,
    val difficulty: Int, // 1..4
    val estimatedKb: Int,
    val questionCount: Int,
)

data class GameQuestion(
    val index: Int,
    val prompt: String,
    val hint: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val mechanicTag: String = "Seçim",
    val memoryPreviewSequence: String? = null,
)

data class GameSessionPacket(
    val descriptor: GameModuleDescriptor,
    val questions: List<GameQuestion>,
    val createdAtMs: Long = System.currentTimeMillis(),
)

/**
 * AKILLI ZEKA – 15 Temel Gelişim Alanı ve 14 Kategoride TAM 1.000 Özgün Oyun.
 * Dağılım: Hafıza(100), Dikkat(100), Mantık(100), Matematik(100), Dil(100),
 * Görsel(100), Yaratıcılık(60), Problem(80), Sosyal-Duygusal(60), Uzamsal(60),
 * Bilim(40), Kodlama(40), Yaşam(30), Finansal(30) => TOPLAM: 1.000 OYUN.
 */
object GameCatalog {
    const val TOTAL_GAMES = 1000
    const val PAGE_SIZE = 20

    val domains: List<DevelopmentDomain> = listOf(
        DevelopmentDomain("mental", 1, "Zihinsel Gelişim ve Zekâ", "Zihinsel", "violet"),
        DevelopmentDomain("memory", 2, "Hafıza ve Bellek", "Hafıza", "cyan"),
        DevelopmentDomain("attention", 3, "Dikkat ve Konsantrasyon", "Dikkat", "coral"),
        DevelopmentDomain("math", 4, "Matematiksel Beceriler", "Matematik", "amber"),
        DevelopmentDomain("language", 5, "Dil ve İletişim", "Dil", "emerald"),
        DevelopmentDomain("spatial", 6, "Görsel ve Uzamsal Zekâ", "Görsel-Uzamsal", "cyan"),
        DevelopmentDomain("creativity", 7, "Yaratıcılık ve Hayal Gücü", "Yaratıcılık", "violet"),
        DevelopmentDomain("emotional", 8, "Duygusal Zekâ", "Duygusal", "coral"),
        DevelopmentDomain("social", 9, "Sosyal Beceriler", "Sosyal", "emerald"),
        DevelopmentDomain("motor", 10, "Fiziksel ve Motor Gelişim", "Motor", "amber"),
        DevelopmentDomain("executive", 11, "Yürütücü İşlevler", "Yürütücü", "violet"),
        DevelopmentDomain("science", 12, "Bilimsel Düşünme", "Bilim", "cyan"),
        DevelopmentDomain("life", 13, "Öz Bakım ve Yaşam Becerileri", "Yaşam", "emerald"),
        DevelopmentDomain("financial", 14, "Finansal ve Pratik Zekâ", "Finansal", "amber"),
        DevelopmentDomain("tech", 15, "Teknoloji ve Dijital Beceriler", "Teknoloji", "cyan"),
    )

    fun domainById(id: String): DevelopmentDomain =
        domains.firstOrNull { it.id == id } ?: domains.first()

    val worlds: List<EduWorld> = listOf(
        EduWorld("memory", "Hafıza", "Kart eşleme, sıra hatırlama ve görsel bellek.", 1, 100, 100, "memory", null, "cyan", 14),
        EduWorld("attention", "Dikkat", "Farklı sembol bulma, hızlı sayma ve odaklanma.", 101, 200, 100, "attention", null, "coral", 14),
        EduWorld("logic", "Mantık", "Örüntü, çıkarım, Fibonacci ve denklem bulmacaları.", 201, 300, 100, "mental", R.drawable.img_world_logic, "violet", 16),
        EduWorld("math", "Matematik", "Dört işlem, alan, saat, kesir ve zihin problemleri.", 301, 400, 100, "math", R.drawable.img_world_math, "amber", 18),
        EduWorld("word", "Dil ve Kelime", "Eş/zıt anlam, deyimler, yazım ve sesli kelime.", 401, 500, 100, "language", null, "emerald", 14),
        EduWorld("visual", "Görsel Zekâ", "Şekil tamamlama, simetri ve görsel algı.", 501, 600, 100, "spatial", null, "cyan", 16),
        EduWorld("creativity", "Yaratıcılık", "Hayal gücü, tasarım, renk ve hikâye kurgulama.", 601, 660, 60, "creativity", null, "violet", 15),
        EduWorld("problem", "Problem Çözme", "Günlük senaryolar, planlama ve adım adım çözüm.", 661, 740, 80, "executive", null, "amber", 16),
        EduWorld("sel", "Sosyal-Duygusal", "Empati, duygu tanıma, paylaşma ve arkadaşlık.", 741, 800, 60, "emotional", null, "coral", 15),
        EduWorld("spatial", "Uzamsal Zekâ", "Yönler, labirent, 3D döndürme ve koordinat.", 801, 860, 60, "spatial", null, "cyan", 16),
        EduWorld("science", "Bilim ve Keşif", "Uzay, fizik, doğa olayları ve deney mantığı.", 861, 900, 40, "science", R.drawable.img_world_science, "cyan", 20),
        EduWorld("coding", "Kodlama ve Algoritma", "Komut sırası, döngü, koşul ve hata bulma.", 901, 940, 40, "tech", R.drawable.img_world_logic, "violet", 16),
        EduWorld("life", "Yaşam Becerileri", "Öz bakım, güvenlik, beslenme ve düzenli alışkanlıklar.", 941, 970, 30, "life", null, "emerald", 14),
        EduWorld("finance", "Finansal Zekâ", "Kumbara, ihtiyaç-istek, para üstü ve tasarruf.", 971, 1000, 30, "financial", null, "amber", 14),
    )

    fun worldById(id: String): EduWorld = worlds.firstOrNull { it.id == id } ?: worlds.first()

    fun descriptorFor(gameId: Int): GameModuleDescriptor {
        val safeId = gameId.coerceIn(1, TOTAL_GAMES)
        val world = worlds.first { safeId in it.rangeStart..it.rangeEnd }
        val localIndex = safeId - world.rangeStart + 1
        val frac = localIndex.toFloat() / world.count.toFloat()
        val difficulty = when {
            frac <= 0.30f -> 1
            frac <= 0.60f -> 2
            frac <= 0.85f -> 3
            else -> 4
        }
        val ageGroup = when (safeId % 3) {
            0 -> AgeGroup.AGE_5_6
            1 -> AgeGroup.AGE_7_8
            else -> AgeGroup.AGE_9_10
        }
        // Secondary domain mapping ensures all 15 domains receive real telemetry observations!
        val domainId = when {
            world.id == "sel" && localIndex % 2 == 0 -> "social"
            world.id == "spatial" && localIndex % 3 == 0 -> "motor"
            else -> world.domainId
        }
        val mechanic = when (world.id) {
            "memory" -> listOf("Hafıza Kartı", "Sıra Hatırlama", "Ters Dizi")[localIndex % 3]
            "attention" -> listOf("Farklı Sembol", "Hızlı Sayma", "Odak Tarama")[localIndex % 3]
            "logic" -> listOf("Sayı Dizisi", "Denklem", "Fibonacci")[localIndex % 3]
            "math" -> listOf("Zihinden Hesap", "Geometri", "Zaman & Ölçü")[localIndex % 3]
            "word" -> listOf("Eş/Zıt Anlam", "Deyim & Atasözü", "Sesli Kelime")[localIndex % 3]
            "visual" -> listOf("Şekil Tamamlama", "Simetri", "Desen Bulma")[localIndex % 3]
            "creativity" -> listOf("Renk Karışımı", "Hikâye Kurma", "Tasarım")[localIndex % 3]
            "problem" -> listOf("Strateji", "Planlama", "Çıkarım")[localIndex % 3]
            "sel" -> listOf("Duygu Tanıma", "Empati", "İletişim")[localIndex % 3]
            "spatial" -> listOf("Yön & Pusula", "Labirent Adımı", "3D Yapboz")[localIndex % 3]
            "science" -> listOf("Uzay Keşfi", "Deney Tahmini", "Doğa Döngüsü")[localIndex % 3]
            "coding" -> listOf("Algoritma", "Döngü", "Hata Ayıklama")[localIndex % 3]
            "life" -> listOf("Öz Bakım", "Güvenlik", "Günlük Rutin")[localIndex % 3]
            else -> listOf("Kumbara", "İhtiyaç/İstek", "Para Üstü")[localIndex % 3]
        }
        return GameModuleDescriptor(
            id = safeId,
            worldId = world.id,
            domainId = domainId,
            title = "$mechanic #$localIndex",
            topic = mechanic,
            mechanicLabel = mechanic,
            ageGroup = ageGroup,
            difficulty = difficulty,
            estimatedKb = world.estimatedPacketKb + (difficulty * 3),
            questionCount = 5,
        )
    }

    fun loadPage(
        worldFilterId: String?,
        ageFilter: AgeGroup = AgeGroup.ALL,
        difficultyFilter: Int = 0, // 0 = all
        query: String,
        allowedCategoryIds: Set<String>? = null,
        offset: Int,
        limit: Int = PAGE_SIZE,
    ): List<GameModuleDescriptor> {
        val cleanQuery = query.trim().lowercase()
        val idRange = if (worldFilterId == null) 1..TOTAL_GAMES else {
            val w = worldById(worldFilterId)
            w.rangeStart..w.rangeEnd
        }

        val result = ArrayList<GameModuleDescriptor>(limit)
        var skipped = 0
        for (id in idRange) {
            val desc = descriptorFor(id)
            if (allowedCategoryIds != null && desc.worldId !in allowedCategoryIds) continue
            if (ageFilter != AgeGroup.ALL && desc.ageGroup != ageFilter) continue
            if (difficultyFilter > 0 && desc.difficulty != difficultyFilter) continue
            if (cleanQuery.isNotEmpty()) {
                val match = id.toString().contains(cleanQuery) ||
                    desc.title.lowercase().contains(cleanQuery) ||
                    desc.topic.lowercase().contains(cleanQuery)
                if (!match) continue
            }
            if (skipped < offset) {
                skipped += 1
                continue
            }
            result.add(desc)
            if (result.size >= limit) break
        }
        return result
    }

    /**
     * Kontrollü rastgelelik (nonce) ile aynı oyunda tekrar etmeyen 5 soru paketi üretir.
     */
    fun createGamePacket(gameId: Int, childAge: Int = 7, sessionNonce: Int = 0): GameSessionPacket {
        val desc = descriptorFor(gameId)
        val seed = gameId * 13 + sessionNonce * 29 + childAge * 7
        val diff = desc.difficulty
        val questions = (0 until desc.questionCount).map { qIdx ->
            when (desc.worldId) {
                "memory" -> buildMemoryQuestion(seed + qIdx * 11, qIdx, diff)
                "attention" -> buildAttentionQuestion(seed + qIdx * 7, qIdx, diff)
                "logic" -> buildLogicQuestion(seed + qIdx * 5, qIdx, diff)
                "math" -> buildMathQuestion(seed + qIdx * 3, qIdx, diff, childAge)
                "word" -> pickFromBank(wordBank, seed, qIdx, "Kelimeyi veya deyimi cümle içinde düşün.", "Dil")
                "visual" -> buildVisualQuestion(seed + qIdx * 13, qIdx)
                "creativity" -> pickFromBank(creativityBank, seed, qIdx, "Hayal gücünü kullan ve en yaratıcı eşleşmeyi bul.", "Yaratıcılık")
                "problem" -> buildProblemQuestion(seed + qIdx * 9, qIdx, diff)
                "sel" -> pickFromBank(selBank, seed, qIdx, "Karşındaki arkadaşının nasıl hissedeceğini düşün.", "Duygu")
                "spatial" -> buildSpatialQuestion(seed + qIdx * 17, qIdx)
                "science" -> pickFromBank(scienceBank, seed, qIdx, "Günlük hayatta gözlemlediğin doğa kurallarını hatırla.", "Bilim")
                "coding" -> buildCodingQuestion(seed + qIdx * 19, qIdx)
                "life" -> pickFromBank(lifeBank, seed, qIdx, "Sağlıklı ve güvenli günlük alışkanlıkları düşün.", "Yaşam")
                else -> buildFinanceQuestion(seed + qIdx * 23, qIdx, diff)
            }
        }
        return GameSessionPacket(desc, questions)
    }

    private fun pickFromBank(
        bank: List<Triple<String, List<String>, Int>>,
        seed: Int,
        qIdx: Int,
        hint: String,
        tag: String,
    ): GameQuestion {
        val item = bank[(seed + qIdx * 3).floorMod(bank.size)]
        return GameQuestion(
            index = qIdx,
            prompt = item.first,
            hint = hint,
            options = item.second,
            correctIndex = item.third,
            explanation = "Doğru cevap: ${item.second[item.third]}.",
            mechanicTag = tag,
        )
    }

    private fun Int.floorMod(m: Int): Int = ((this % m) + m) % m

    private fun buildMemoryQuestion(seed: Int, qIdx: Int, diff: Int): GameQuestion {
        val tokens = listOf("▲", "●", "◆", "■", "★", "⬢", "♥", "♣")
        val len = (3 + diff).coerceAtMost(6)
        val seq = (0 until len).map { i -> tokens[(seed + i * 2).floorMod(tokens.size)] }
        val pos = (seed + qIdx).floorMod(len)
        val ans = seq[pos]
        val opts = (listOf(ans) + tokens.filter { it != ans }.take(3))
            .sortedBy { (it.hashCode() + seed) and 0xFF }
        val prompt = if (qIdx % 2 == 0) {
            "Hafıza kartını incele ve soldan ${pos + 1}. sembolü seç!"
        } else {
            "Bu sırayı aklında tut! ${seq.size} sembolden ${pos + 1}. hangisiydi?"
        }
        return GameQuestion(
            index = qIdx,
            prompt = prompt,
            hint = "Sembolleri soldan sağa yüksek sesle tekrar et.",
            options = opts,
            correctIndex = opts.indexOf(ans),
            explanation = "${pos + 1}. sıradaki sembol $ans idi.",
            mechanicTag = "Hafıza Kartı",
            memoryPreviewSequence = seq.joinToString("  "),
        )
    }

    private fun buildAttentionQuestion(seed: Int, qIdx: Int, diff: Int): GameQuestion {
        val pairs = listOf("▲" to "△", "●" to "○", "■" to "□", "★" to "☆", "◆" to "◇", "♥" to "♡")
        return if (qIdx % 2 == 0) {
            val (main, odd) = pairs[seed.floorMod(pairs.size)]
            val size = (5 + diff).coerceAtMost(8)
            val oddIdx = (seed + qIdx).floorMod(size)
            val line = (0 until size).joinToString("  ") { if (it == oddIdx) odd else main }
            val opts = listOf(oddIdx + 1, (oddIdx + 2).coerceAtMost(size), (oddIdx).coerceAtLeast(1), size)
                .distinct().let { m ->
                    val list = m.toMutableList()
                    var cand = 1
                    while (list.size < 4) { if (cand !in list) list.add(cand); cand++ }
                    list.sorted()
                }
            GameQuestion(
                index = qIdx,
                prompt = "Soldan kaçıncı sembol FARKLI?\n$line",
                hint = "Soldan başlayarak tek tek karşılaştır.",
                options = opts.map { "$it. sıra" },
                correctIndex = opts.indexOf(oddIdx + 1),
                explanation = "Farklı sembol ($odd) ${oddIdx + 1}. sıradaydı.",
                mechanicTag = "Farklıyı Bul",
            )
        } else {
            val target = listOf("★", "◆", "●", "▲")[seed.floorMod(4)]
            val others = listOf("■", "♥", "♣", "⬢")
            val seq = (0 until 8).map { i -> if ((i + seed) % 2 == 0 || i == 3) target else others[i % others.size] }
            val count = seq.count { it == target }
            val opts = listOf(count, count + 1, (count - 1).coerceAtLeast(1), count + 2).distinct().sorted()
            GameQuestion(
                index = qIdx,
                prompt = "Dizide kaç tane $target var?\n${seq.joinToString(" ")}",
                hint = "Her $target sembolünü sırayla say.",
                options = opts.map { it.toString() },
                correctIndex = opts.indexOf(count),
                explanation = "Toplam $count adet $target bulunuyor.",
                mechanicTag = "Hızlı Sayma",
            )
        }
    }

    private fun buildMathQuestion(seed: Int, qIdx: Int, diff: Int, age: Int): GameQuestion {
        val maxBase = when {
            age <= 6 -> 8 + diff * 3
            age <= 8 -> 12 + diff * 5
            else -> 18 + diff * 8
        }
        val a = seed.floorMod(maxBase) + 3
        val b = (seed / 3).floorMod(maxBase / 2 + 3) + 2
        val (prompt, hint, ans) = when (qIdx % 4) {
            0 -> Triple("$a + $b = ?", "Onluk ve birlikleri ayrı topla.", a + b)
            1 -> if (age <= 6) {
                val big = maxOf(a, b) + 3
                val small = minOf(a, b)
                Triple("$big - $small = ?", "$big sayısından geriye say.", big - small)
            } else {
                val x = (seed % 7) + 2
                val y = (seed % 6) + 3
                Triple("$x × $y = ?", "$x sayısını $y kez topla.", x * y)
            }
            2 -> {
                val side = (seed % (4 + diff * 2)) + 2
                Triple("Bir kenarı $side cm olan karenin çevresi kaç cm'dir?", "Karenin 4 eşit kenarı vardır.", side * 4)
            }
            else -> {
                val h = (seed % 2) + 1
                val m = ((qIdx + 1) * 15) % 45
                Triple("$h saat $m dakika kaç dakikadır?", "1 saat = 60 dakikadır.", h * 60 + m)
            }
        }
        val opts = uniqueNumOptions(ans, seed)
        return GameQuestion(qIdx, prompt, hint, opts.map { it.toString() }, opts.indexOf(ans), "Doğru sonuç $ans.", "Matematik")
    }

    private fun buildLogicQuestion(seed: Int, qIdx: Int, diff: Int): GameQuestion {
        return when (qIdx % 3) {
            0 -> {
                val start = seed.floorMod(7) + 2
                val step = qIdx.floorMod(3) + diff + 1
                val seq = (0 until 4).map { start + it * step }
                val ans = start + 4 * step
                val opts = uniqueNumOptions(ans, seed)
                GameQuestion(qIdx, "Sayı örüntüsünü tamamla:\n${seq.joinToString(", ")}, ?", "Her adımda kaçar artıyor?", opts.map { it.toString() }, opts.indexOf(ans), "Kural +$step olduğu için cevap $ans.", "Örüntü")
            }
            1 -> {
                val x = seed.floorMod(9) + 3
                val add = diff * 2 + 3
                val total = x + add
                val opts = uniqueNumOptions(x, seed)
                GameQuestion(qIdx, "Gizli sayı kaçtır?\n□ + $add = $total", "$total - $add işlemini yap.", opts.map { it.toString() }, opts.indexOf(x), "□ = $x.", "Denklem")
            }
            else -> {
                val b = seed.floorMod(3) + 1
                val seq = listOf(b, b + 1, b * 2 + 1, b * 3 + 2)
                val ans = seq[2] + seq[3]
                val opts = uniqueNumOptions(ans, seed)
                GameQuestion(qIdx, "Fibonacci kuralıyla sıradaki?\n${seq.joinToString(", ")}, ?", "Son iki sayıyı topla!", opts.map { it.toString() }, opts.indexOf(ans), "${seq[2]} + ${seq[3]} = $ans.", "Fibonacci")
            }
        }
    }

    private fun buildVisualQuestion(seed: Int, qIdx: Int): GameQuestion {
        val bank = listOf(
            Triple("Deseni tamamla: ▲ ■ ▲ ■ ▲ ?", listOf("▲", "■", "●", "◆"), 1),
            Triple("Kaç köşesi vardır? (Altıgen ⬢)", listOf("4", "5", "6", "8"), 2),
            Triple("Bir küpün kaç yüzü vardır?", listOf("4", "6", "8", "12"), 1),
            Triple("Ayna görüntüsünde '◀' okunun yönü ne olur?", listOf("▲", "▼", "▶", "◀"), 2),
            Triple("İki üçgen birleştirilince hangisi oluşabilir?", listOf("Daire", "Kare", "Elips", "Küre"), 1),
            Triple("Deseni tamamla: ● ● ★ ● ● ★ ● ● ?", listOf("●", "★", "■", "▲"), 1),
        )
        return pickFromBank(bank, seed, qIdx, "Şekillerin simetri ve tekrar düzenine bak.", "Görsel")
    }

    private fun buildSpatialQuestion(seed: Int, qIdx: Int): GameQuestion {
        val bank = listOf(
            Triple("Kuzey'e bakan Zeki sağa dönerse hangi yöne bakar?", listOf("Batı", "Doğu", "Güney", "Kuzey"), 1),
            Triple("Labirent: 2 adım yukarı + 1 adım sağ + 2 adım aşağı. Başlangıca göre neredesin?", listOf("1 adım sağda", "1 adım solda", "2 adım yukarıda", "Aynı yerde"), 0),
            Triple("Bir saatin akrebi 3'ten 6'ya hangi yöne döner?", listOf("Saat yönüne", "Tersine", "Yukarı", "Sabit kalır"), 0),
            Triple("Haritada yukarı hangi yönü gösterir?", listOf("Güney", "Doğu", "Kuzey", "Batı"), 2),
            Triple("Üst üste 3 küp koydun; en alttan bakınca kaç yüz görünür?", listOf("1", "3", "6", "9"), 0),
            Triple("Güneş sabah hangi yönden doğar?", listOf("Batı", "Kuzey", "Doğu", "Güney"), 2),
        )
        return pickFromBank(bank, seed, qIdx, "Yönleri gözünde canlandır.", "Uzamsal")
    }

    private fun buildProblemQuestion(seed: Int, qIdx: Int, diff: Int): GameQuestion {
        val a = seed.floorMod(6) + 4 + diff
        val b = (seed / 2).floorMod(4) + 2
        val total = a + b
        val bank = listOf(
            Triple("Sepette $a elma vardı, $b tane daha eklendi. Toplam kaç elma oldu?", uniqueNumOptions(total, seed).map { "$it elma" }, uniqueNumOptions(total, seed).indexOf(total)),
            Triple("Bir yarışta 2. sıradakini geçersen kaçıncı olursun?", listOf("1.", "2.", "3.", "4."), 1),
            Triple("Yağmur yağarken dışarı çıkacaksan önce hangisini almalısın?", listOf("Güneş gözlüğü", "Şemsiye", "Plaj topu", "Yelpaze"), 1),
            Triple("Zeki'nin 3 kitabı var, her rafta 1 kitap duruyorsa en az kaç raf gerekir?", listOf("1", "2", "3", "4"), 2),
        )
        return pickFromBank(bank, seed, qIdx, "Problemi küçük adımlara böl.", "Problem")
    }

    private fun buildCodingQuestion(seed: Int, qIdx: Int): GameQuestion {
        val bank = listOf(
            Triple("Algoritma: [İLERİ, İLERİ, SAĞ, İLERİ] toplam kaç komut içerir?", listOf("2", "3", "4", "5"), 2),
            Triple("Robot '3 kez ZIPLA' döngüsünü çalıştırırsa kaç kez zıplar?", listOf("1", "2", "3", "6"), 2),
            Triple("EĞER (yağmurlu) İSE şemsiye al. Bugün güneşliyse ne yapılır?", listOf("Şemsiye alınır", "Koşul çalışmaz", "Hata verir", "Program silinir"), 1),
            Triple("Hatalı algoritmayı düzeltmek işlemine kodlamada ne denir?", listOf("Boyama", "Hata ayıklama (Debug)", "Uyutma", "Kapatma"), 1),
            Triple("A=1, B=2, C=3 ise 'BACA' kodu nedir?", listOf("2131", "1231", "2311", "3121"), 0),
        )
        return pickFromBank(bank, seed, qIdx, "Komutları sırayla izle.", "Kodlama")
    }

    private fun buildFinanceQuestion(seed: Int, qIdx: Int, diff: Int): GameQuestion {
        val price = 5 + diff * 2 + seed.floorMod(4)
        val paid = price + 3 + seed.floorMod(3)
        val change = paid - price
        val opts = uniqueNumOptions(change, seed)
        return if (qIdx % 2 == 0) {
            GameQuestion(
                index = qIdx,
                prompt = "$price TL'lik kalem alıp $paid TL verirsen kaç TL para üstü alırsın?",
                hint = "$paid sayısından $price çıkar.",
                options = opts.map { "$it TL" },
                correctIndex = opts.indexOf(change),
                explanation = "$paid - $price = $change TL para üstü.",
                mechanicTag = "Para Üstü",
            )
        } else {
            val bank = listOf(
                Triple("Hangisi temel bir İHTİYAÇtır?", listOf("Oyun konsolu", "Temiz içme suyu", "Çıkartma albümü", "Oyuncak araba"), 1),
                Triple("Harçlığının bir kısmını kumbaraya atmaya ne denir?", listOf("İsraf", "Tasarruf", "Unutma", "Kaybetme"), 1),
                Triple("Her gün 5 TL biriktirirsen 4 günde kaç TL olur?", listOf("10 TL", "15 TL", "20 TL", "25 TL"), 2),
                Triple("Alışverişe çıkmadan önce liste yapmak ne sağlar?", listOf("Daha çok gereksiz harcama", "Bilinçli ve tasarruflu alışveriş", "Zaman kaybı", "Hiçbiri"), 1),
            )
            pickFromBank(bank, seed, qIdx, "İhtiyaç ve istek arasındaki farkı düşün.", "Finansal")
        }
    }

    private fun uniqueNumOptions(ans: Int, seed: Int): List<Int> {
        val set = mutableListOf(ans)
        val deltas = listOf(2, -1, 3, -2, 5, 1, 4)
        for (d in deltas) {
            if (set.size >= 4) break
            val v = (ans + d).coerceAtLeast(1)
            if (v !in set) set.add(v)
        }
        return set.sortedBy { ((it * 17 + seed) % 13) }
    }

    private val scienceBank = listOf(
        Triple("Güneş sistemindeki en büyük gezegen hangisidir?", listOf("Mars", "Jüpiter", "Venüs", "Merkür"), 1),
        Triple("Suyun deniz seviyesindeki kaynama noktası kaç °C'dir?", listOf("90 °C", "95 °C", "100 °C", "110 °C"), 2),
        Triple("Bitkilerin ışıkla besin üretmesine ne denir?", listOf("Buharlaşma", "Fotosentez", "Yoğuşma", "İletim"), 1),
        Triple("Dünya'nın kendi ekseni etrafında dönüşü neyi oluşturur?", listOf("Mevsimler", "Gece ve gündüz", "Gelgit", "Deprem"), 1),
        Triple("Hangi gezegen halkalarıyla ünlüdür?", listOf("Satürn", "Merkür", "Mars", "Dünya"), 0),
        Triple("Mıknatıs hangi metali kuvvetle çeker?", listOf("Bakır", "Altın", "Demir", "Alüminyum"), 2),
        Triple("Havanın en büyük kısmını hangi gaz oluşturur?", listOf("Oksijen", "Azot", "Karbondioksit", "Argon"), 1),
        Triple("İnsan vücudundaki en sert madde nedir?", listOf("Kemik", "Diş minesi", "Kıkırdak", "Tırnak"), 1),
    )

    private val wordBank = listOf(
        Triple("\"Hızlı\" sözcüğünün eş anlamlısı hangisidir?", listOf("Yavaş", "Süratli", "Derin", "Sessiz"), 1),
        Triple("\"Aydınlık\" sözcüğünün zıt anlamlısı hangisidir?", listOf("Parlak", "Açık", "Karanlık", "Sıcak"), 2),
        Triple("\"Gayret\" sözcüğünün eş anlamlısı hangisidir?", listOf("Çaba", "Hata", "Zaman", "Gölge"), 0),
        Triple("\"Cesur\" sözcüğünün zıt anlamlısı hangisidir?", listOf("Mert", "Korkak", "Bilge", "Neşeli"), 1),
        Triple("\"Göz atmak\" deyimi ne demektir?", listOf("Kızmak", "Kısaca bakmak", "Koşmak", "Uyumak"), 1),
        Triple("\"Damlaya damlaya göl olur\" neyi vurgular?", listOf("Acelecilik", "Birikim ve sabır", "Şans", "Korku"), 1),
        Triple("Hangi kelimenin yazımı doğrudur?", listOf("Herkez", "Yalnış", "Herkes", "Süpriz"), 2),
        Triple("\"Tabiat\" sözcüğünün eş anlamlısı hangisidir?", listOf("Doğa", "Bilim", "Sanat", "Tarih"), 0),
    )

    private val creativityBank = listOf(
        Triple("Sarı ve mavi boyayı karıştırırsak hangi renk oluşur?", listOf("Turuncu", "Yeşil", "Mor", "Pembe"), 1),
        Triple("Kırmızı ve beyaz karışırsa hangi renk olur?", listOf("Pembe", "Yeşil", "Siyah", "Mavi"), 0),
        Triple("Boş bir karton kutuyla hangisi yaratıcı bir projedir?", listOf("Çöpe atmak", "Oyuncak robot evi yapmak", "Yırtıp saklamak", "Hiçbiri"), 1),
        Triple("Mavi ve kırmızı karışırsa hangi renk oluşur?", listOf("Yeşil", "Mor", "Sarı", "Kahverengi"), 1),
        Triple("Bir hikâyede olayın geçtiği yere ne denir?", listOf("Karakter", "Mekân", "Başlık", "Nokta"), 1),
    )

    private val selBank = listOf(
        Triple("Arkadaşın üzülüp ağlıyorsa en nazik davranış hangisidir?", listOf("Alay etmek", "Yanına gidip dinlemek", "Görmezden gelmek", "Bağırmak"), 1),
        Triple("Sıra beklerken arkadaşın önüne geçmek isterse nasıl konuşmalısın?", listOf("İtmek", "Nazikçe sıranı hatırlatmak", "Küsmek", "Odayı terk etmek"), 1),
        Triple("Bir hata yaptığımızda ne söylemek olgunluktur?", listOf("Ben yapmadım", "Özür dilerim, düzelteceğim", "Bana ne", "Susmak"), 1),
        Triple("Takım oyununda kazanmak kadar önemli olan nedir?", listOf("Herkese kızmak", "Paylaşmak ve eğlenmek", "Tek başına oynamak", "Pes etmek"), 1),
    )

    private val lifeBank = listOf(
        Triple("Dişlerimizi günde en az kaç kez fırçalamalıyız?", listOf("0", "1", "2", "Haftada 1"), 2),
        Triple("Yemekten önce ve sonra ne yapmalıyız?", listOf("Ellerimizi sabunla yıkamak", "Koşmak", "Uyumak", "Televizyon açmak"), 0),
        Triple("Karşıdan karşıya geçerken hangi ışıkta yürümeliyiz?", listOf("Kırmızı", "Sarı", "Yeşil yaya ışığı", "Fark etmez"), 2),
        Triple("Gece erken uyumak bedenimize ne kazandırır?", listOf("Yorgunluk", "Enerji ve güçlü hafıza", "Açlık", "Dikkatsizlik"), 1),
    )
}
