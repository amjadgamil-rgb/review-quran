package com.example.data.repository

import android.content.Context
import com.example.data.model.QuranQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * آية قرآنية واحدة برقمها داخل السورة ونصها المشكّل الكامل ورقم صفحتها في مصحف المدينة النبوية.
 */
data class QuranAyahItem(
    val numberInSurah: Int,
    val text: String,
    val page: Int = 0
)

/**
 * نتيجة حساب وجلب المقطع القرآني الكامل لعدد أسطر محدد (1..15).
 */
data class LineAdjustedPassageResult(
    val stop: ComputedLineStop,
    val passageState: QuranPassageState.Success
)

/**
 * مقطع من سورة واحدة ضمن السؤال (يدعم السور المتعددة المتتالية في جزء عمّ).
 */
data class QuranSurahSection(
    val surahNumber: Int,
    val surahName: String,
    val showBasmala: Boolean,
    val ayahs: List<QuranAyahItem>
)

/**
 * حالة تحميل وعرض النص القرآني الكامل لكل سؤال.
 */
sealed interface QuranPassageState {
    data object Idle : QuranPassageState
    data object Loading : QuranPassageState
    data class Success(
        val range: QuranPassageRange,
        val sections: List<QuranSurahSection>,
        val fromCache: Boolean
    ) : QuranPassageState
    data class Error(val message: String) : QuranPassageState
}

/**
 * مستودع جلب النصوص القرآنية الكاملة تلقائياً عبر Quran API مع تخزين محلي دائم لكل سورة
 * بحيث تعمل السور المحفوظة فوراً وبدون إنترنت في المرات التالية، مع دعم حساب نقاط التوقف
 * لعدد أسطر مصحف المدينة (1..15 سطراً).
 */
class QuranVersesRepository(
    context: Context? = null
) {
    private val cacheDir: File? = context?.let {
        File(it.filesDir, "quran_surah_cache").apply {
            if (!exists()) mkdirs()
        }
    }

    private val memoryCache = ConcurrentHashMap<Int, List<QuranAyahItem>>()

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    /**
     * يحسب نقطة التوقف والمقطع القرآني الكامل فورياً من الذاكرة أو التخزين المحلي (بدون شبكة).
     * يُرجع null إذا لم تكن السورة محفوظة محلياً بعد.
     */
    fun computeFromCacheOnly(
        question: QuranQuestion,
        targetLines: Int
    ): LineAdjustedPassageResult? {
        val baseRange = QuranRangeParser.parse(question.toBaseQuestion()) ?: return null
        val loadedSurahs = mutableMapOf<Int, List<QuranAyahItem>>()
        val stop = MushafLineCalculator.calculateExactStop(
            startSurahNumber = baseRange.startSurahNumber,
            startAyahNumber = baseRange.startAyah,
            targetLines = targetLines,
            loadSurah = { surahNum ->
                loadedSurahs.getOrPut(surahNum) {
                    loadSurahFromCacheOnly(surahNum) ?: return@calculateExactStop null
                }
            }
        ) ?: return null

        val sections = buildSectionsForRange(stop.range) { surahNum ->
            loadedSurahs[surahNum] ?: loadSurahFromCacheOnly(surahNum)
        } ?: return null

        return LineAdjustedPassageResult(
            stop = stop,
            passageState = QuranPassageState.Success(
                range = stop.range,
                sections = sections,
                fromCache = true
            )
        )
    }

    /**
     * يحسب نقطة التوقف الدقيقة لعدد الأسطر المحدد (1..15) مع جلب السور من الذاكرة/التخزين المحلي أو Quran API.
     */
    suspend fun computeAndFetchPassageForLines(
        question: QuranQuestion,
        targetLines: Int
    ): LineAdjustedPassageResult? = withContext(Dispatchers.IO) {
        val baseRange = QuranRangeParser.parse(question.toBaseQuestion()) ?: return@withContext null
        var allFromCache = true
        val loadedSurahs = mutableMapOf<Int, List<QuranAyahItem>>()

        try {
            val stop = MushafLineCalculator.calculateExactStop(
                startSurahNumber = baseRange.startSurahNumber,
                startAyahNumber = baseRange.startAyah,
                targetLines = targetLines,
                loadSurah = { surahNum ->
                    loadedSurahs[surahNum] ?: run {
                        val (ayahs, fromCache) = loadSurahAyahs(surahNum)
                        if (!fromCache) allFromCache = false
                        loadedSurahs[surahNum] = ayahs
                        ayahs
                    }
                }
            ) ?: return@withContext null

            val sections = buildSectionsForRange(stop.range) { surahNum ->
                loadedSurahs[surahNum] ?: run {
                    val (ayahs, fromCache) = loadSurahAyahs(surahNum)
                    if (!fromCache) allFromCache = false
                    loadedSurahs[surahNum] = ayahs
                    ayahs
                }
            } ?: return@withContext null

            LineAdjustedPassageResult(
                stop = stop,
                passageState = QuranPassageState.Success(
                    range = stop.range,
                    sections = sections,
                    fromCache = allFromCache
                )
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * يجلب النص القرآني الكامل للمقطع المطلوب في السؤال (من آية البداية إلى آية النهاية الحالية أو حسب عدد الأسطر).
     */
    suspend fun fetchPassageForQuestion(question: QuranQuestion): QuranPassageState =
        withContext(Dispatchers.IO) {
            val computed = computeAndFetchPassageForLines(question, question.lineCount)
            if (computed != null) {
                return@withContext computed.passageState
            }

            val range = QuranRangeParser.parse(question)
                ?: QuranRangeParser.parse(question.toBaseQuestion())
                ?: return@withContext QuranPassageState.Error(
                    "تعذر تحديد نطاق السورة والآيات لهذا السؤال."
                )

            if (range.startSurahNumber > range.endSurahNumber) {
                return@withContext QuranPassageState.Error(
                    "نطاق السور غير صالح لهذا السؤال."
                )
            }

            try {
                var allFromCache = true
                val sections = buildSectionsForRange(range) { surahNum ->
                    val (surahAyahs, loadedFromCache) = loadSurahAyahs(surahNum)
                    if (!loadedFromCache) {
                        allFromCache = false
                    }
                    surahAyahs
                } ?: return@withContext QuranPassageState.Error(
                    "لم يتم العثور على الآيات المطلوبة ضمن النطاق المحدد."
                )

                QuranPassageState.Success(
                    range = range,
                    sections = sections,
                    fromCache = allFromCache
                )
            } catch (_: Exception) {
                QuranPassageState.Error(
                    "تعذر الاتصال بخادم القرآن الكريم. يرجى التأكد من توفر الإنترنت للمرة الأولى ثم الضغط على إعادة المحاولة."
                )
            }
        }

    private fun buildSectionsForRange(
        range: QuranPassageRange,
        surahProvider: (Int) -> List<QuranAyahItem>?
    ): List<QuranSurahSection>? {
        val sections = mutableListOf<QuranSurahSection>()
        for (surahNum in range.startSurahNumber..range.endSurahNumber) {
            val surahAyahs = surahProvider(surahNum)?.takeIf { it.isNotEmpty() } ?: return null
            val firstAyah = if (surahNum == range.startSurahNumber) range.startAyah else 1
            val lastAyah = if (surahNum == range.endSurahNumber) {
                range.endAyah
            } else {
                surahAyahs.maxOf { it.numberInSurah }
            }

            val slice = surahAyahs.filter { it.numberInSurah in firstAyah..lastAyah }
            if (slice.isEmpty()) return null

            val shouldShowBasmala = surahNum != 1 && surahNum != 9 && firstAyah == 1
            val cleanedSlice = if (surahNum != 1 && surahNum != 9) {
                slice.map { item ->
                    if (item.numberInSurah == 1) {
                        item.copy(text = stripLeadingBasmala(item.text))
                    } else {
                        item
                    }
                }
            } else {
                slice
            }

            sections.add(
                QuranSurahSection(
                    surahNumber = surahNum,
                    surahName = QuranRangeParser.surahDisplayNames[surahNum] ?: "سورة ($surahNum)",
                    showBasmala = shouldShowBasmala,
                    ayahs = cleanedSlice
                )
            )
        }
        return sections
    }

    private fun loadSurahFromCacheOnly(surahNumber: Int): List<QuranAyahItem>? {
        memoryCache[surahNumber]?.let { cached ->
            if (cached.isNotEmpty()) return cached
        }
        readSurahFromDisk(surahNumber)?.let { diskAyahs ->
            if (diskAyahs.isNotEmpty()) {
                memoryCache[surahNumber] = diskAyahs
                return diskAyahs
            }
        }
        return null
    }

    /**
     * يحمّل آيات السورة من الذاكرة أو التخزين المحلي الدائم، وإلا يجلبها عبر Quran API ويحفظها محلياً.
     */
    private fun loadSurahAyahs(surahNumber: Int): Pair<List<QuranAyahItem>, Boolean> {
        loadSurahFromCacheOnly(surahNumber)?.let { cached ->
            return cached to true
        }

        val fetched = fetchFromAlQuranCloud(surahNumber)
            ?: fetchFromQuranComApi(surahNumber)
            ?: throw IllegalStateException("All Quran API endpoints failed for surah $surahNumber")

        memoryCache[surahNumber] = fetched
        writeSurahToDisk(surahNumber, fetched)
        return fetched to false
    }

    /**
     * المصدر الأساسي: Al-Quran Cloud API (نص قرآني كامل بالتشكيل برواية حفص عن عاصم مع رقم صفحة مصحف المدينة).
     */
    private fun fetchFromAlQuranCloud(surahNumber: Int): List<QuranAyahItem>? {
        val url = "https://api.alquran.cloud/v1/surah/$surahNumber/quran-simple"
        val body = executeGet(url) ?: return null
        return runCatching {
            val root = JSONObject(body)
            if (root.optInt("code", 0) != 200) return null
            val ayahsArray = root.getJSONObject("data").getJSONArray("ayahs")
            buildList(ayahsArray.length()) {
                for (i in 0 until ayahsArray.length()) {
                    val obj = ayahsArray.getJSONObject(i)
                    val num = obj.getInt("numberInSurah")
                    val text = obj.getString("text").trim()
                    val page = obj.optInt("page", 0)
                    if (text.isNotEmpty()) {
                        add(QuranAyahItem(numberInSurah = num, text = text, page = page))
                    }
                }
            }.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    /**
     * المصدر الاحتياطي التلقائي: Quran.com API v4 (الرسم الإملائي المشكّل الواضح).
     */
    private fun fetchFromQuranComApi(surahNumber: Int): List<QuranAyahItem>? {
        val url = "https://api.quran.com/api/v4/quran/verses/imlaei?chapter_number=$surahNumber"
        val body = executeGet(url) ?: return null
        return runCatching {
            val root = JSONObject(body)
            val versesArray = root.getJSONArray("verses")
            buildList(versesArray.length()) {
                for (i in 0 until versesArray.length()) {
                    val obj = versesArray.getJSONObject(i)
                    val verseKey = obj.getString("verse_key") // مثال: "67:1"
                    val ayahNum = verseKey.substringAfter(':').toIntOrNull() ?: (i + 1)
                    val text = obj.getString("text_imlaei").trim()
                    if (text.isNotEmpty()) {
                        add(
                            QuranAyahItem(
                                numberInSurah = ayahNum,
                                text = text,
                                page = MushafLineCalculator.estimateMushafPage(surahNumber, ayahNum)
                            )
                        )
                    }
                }
            }.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    private fun executeGet(url: String): String? {
        return runCatching {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                response.body?.string()
            }
        }.getOrNull()
    }

    private fun readSurahFromDisk(surahNumber: Int): List<QuranAyahItem>? {
        val file = cacheDir?.let { File(it, "surah_$surahNumber.json") } ?: return null
        if (!file.exists()) return null
        return runCatching {
            val array = JSONArray(file.readText(Charsets.UTF_8))
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        QuranAyahItem(
                            numberInSurah = obj.getInt("n"),
                            text = obj.getString("t"),
                            page = obj.optInt("p", 0)
                        )
                    )
                }
            }
        }.getOrNull()
    }

    private fun writeSurahToDisk(surahNumber: Int, ayahs: List<QuranAyahItem>) {
        val file = cacheDir?.let { File(it, "surah_$surahNumber.json") } ?: return
        runCatching {
            val array = JSONArray()
            ayahs.forEach { item ->
                array.put(
                    JSONObject()
                        .put("n", item.numberInSurah)
                        .put("t", item.text)
                        .put("p", item.page)
                )
            }
            file.writeText(array.toString(), Charsets.UTF_8)
        }
    }

    companion object {
        const val BASMALA_DISPLAY = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"

        private val diacriticsOnlyRegex = Regex("""[\u064B-\u065F\u0670\u0640]""")

        /**
         * يزيل البسملة المدمجة في بداية الآية الأولى القادمة من بعض واجهات Quran API
         * لتُعرض كسطر بسملة مستقل وأنيق أعلى السورة دون تكرار.
         */
        fun stripLeadingBasmala(ayahText: String): String {
            val trimmed = ayahText.trim()
            val words = trimmed.split(Regex("""\s+"""))
            if (words.size <= 4) return trimmed

            val firstFourNormalized = words.take(4).joinToString(" ") { w ->
                w.replace(diacriticsOnlyRegex, "")
                    .replace("ٱ", "ا")
                    .replace("أ", "ا")
                    .replace("إ", "ا")
            }

            return if (firstFourNormalized == "بسم الله الرحمن الرحيم") {
                words.drop(4).joinToString(" ").trim()
            } else {
                trimmed
            }
        }
    }
}
