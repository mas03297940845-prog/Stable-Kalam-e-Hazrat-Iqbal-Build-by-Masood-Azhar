package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.BookmarkDao
import com.example.data.local.ByaazCollectionEntity
import com.example.data.local.ByaazItemEntity
import com.example.data.local.CorpusAndSharhSeeder
import com.example.data.local.CorrectionDraftEntity
import com.example.data.local.FavoritePoemEntity
import com.example.data.local.FavoriteVerseEntity
import com.example.data.local.ReadPoemEntity
import com.example.data.local.ReadingStreakDayEntity
import com.example.data.local.RecentSearchEntity
import com.example.data.local.SearchDao
import com.example.data.local.SharhDao
import com.example.data.local.SharhEntryEntity
import com.example.model.BaitBaziQuestion
import com.example.model.BiographySection
import com.example.model.BookProgress
import com.example.model.BookSharhCoverage
import com.example.model.HistoricalPoemStory
import com.example.model.HistoricalRefLink
import com.example.model.IqbalConceptEntry
import com.example.model.KalamBook
import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.LughatEntry
import com.example.model.MoodCuration
import com.example.model.Poem
import com.example.model.PoemSearchResult
import com.example.model.QuranRef
import com.example.model.SharhEntry
import com.example.model.SharhReviewStatus
import com.example.model.SharhWord
import com.example.model.SourcesManifest
import com.example.model.StreakStatus
import com.example.model.VerifiedYoutubeLink
import com.example.model.Verse
import com.example.util.CorrectionPayload
import com.example.util.UrduTextNormalizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.util.Calendar
import java.util.TimeZone
import kotlin.random.Random

data class BookmarkedVerseDetail(
    val entity: FavoriteVerseEntity,
    val verse: Verse,
    val poem: Poem
)

data class ByaazCollectionDetail(
    val collection: ByaazCollectionEntity,
    val verses: List<Pair<Verse, Poem>>
)

data class RadifGroup(
    val letter: String,
    val entries: List<Pair<String, Poem>>
)

class KalamRepository(
    private val bookmarkDao: BookmarkDao,
    private val context: Context? = null,
    private val searchDao: SearchDao? = null,
    private val sharhDao: SharhDao? = null
) {

    val allPoems: List<Poem> = KulliyatLoader.loadAllPoems(context).ifEmpty {
        UrduKalamCatalog.poems + PersianKalamCatalog.poems
    }
    val urduPoems: List<Poem> = allPoems.filter { it.language == KalamLanguage.URDU }
    val persianPoems: List<Poem> = allPoems.filter { it.language == KalamLanguage.PERSIAN }
    val urduBooks: List<KalamBook> = KulliyatLoader.buildBooks(allPoems, KalamLanguage.URDU)
    val persianBooks: List<KalamBook> = KulliyatLoader.buildBooks(allPoems, KalamLanguage.PERSIAN)
    val allBookObjects: List<KalamBook> = urduBooks + persianBooks
    val urduBookTitles: List<String> = urduBooks.map { it.titleUrdu }
    val persianBookTitles: List<String> = persianBooks.map { it.titleUrdu }
    val biographySections: List<BiographySection> = BiographyCatalog.sections
    val conceptsLexicon: List<IqbalConceptEntry> = IqbalArchiveCatalog.conceptsLexicon
    val lughatRepository: LughatRepository = LughatRepository(context)
    val sourcesManifest: SourcesManifest by lazy { SourcesManifestRepository.loadManifest(context) }

    private val seedSharhByPoemId: Map<String, List<SharhEntry>> by lazy {
        SharhSeedLoader.loadValidatedSeed(context).entries.groupBy { it.poemId }
    }

    private val poemById: Map<String, Poem> = allPoems.associateBy { it.id }
    private val allCouplets: List<Pair<Verse, Poem>> = allPoems
        .flatMap { poem -> poem.verses.map { verse -> verse to poem } }
    private val urduCouplets: List<Pair<Verse, Poem>> = urduPoems
        .flatMap { poem -> poem.verses.map { verse -> verse to poem } }
    private val verseById: Map<String, Pair<Verse, Poem>> =
        allCouplets.associateBy { it.first.id }

    // Pre-normalized search blobs used for instant snippet extraction & unit-test/fallback scanning
    private val normalizedUrduSearchBlob: Map<String, String> by lazy {
        allPoems.associate { poem ->
            val raw = buildString(512) {
                append(poem.titleUrdu).append('\n')
                append(poem.bookUrdu).append('\n')
                append(poem.category.titleUrdu).append('\n')
                for (v in poem.verses) {
                    for (line in v.originalLines) append(line).append('\n')
                    v.urduTranslation?.forEach { append(it).append('\n') }
                }
            }
            poem.id to UrduTextNormalizer.buildFtsUrduColumn(raw)
        }
    }

    private val englishAndRomanBlob: Map<String, String> by lazy {
        allPoems.associate { poem ->
            val rawEn = buildString(256) {
                append(poem.titleEnglish).append(' ')
                append(poem.bookEnglish).append(' ')
                for (v in poem.verses) {
                    for (line in v.englishTranslation) append(line).append(' ')
                }
            }
            val rawRoman = UrduTextNormalizer.toRomanUrduTokens(
                poem.titleUrdu + " " + poem.verses.take(6).joinToString(" ") {
                    it.originalLines.joinToString(" ")
                }
            )
            poem.id to (rawEn.lowercase() + " " + rawRoman)
        }
    }

    suspend fun ensureDatabaseSeeded(db: AppDatabase) {
        CorpusAndSharhSeeder.ensureSeeded(db = db, poems = allPoems, context = context)
    }

    fun getPoemById(poemId: String): Poem? = poemById[poemId]

    fun getVerseWithPoem(verseId: String): Pair<Verse, Poem>? = verseById[verseId]

    fun getAdjacentPoemsInBook(poem: Poem): Pair<Poem?, Poem?> {
        val bookPoems = allPoems.filter { it.bookUrdu == poem.bookUrdu }
        val idx = bookPoems.indexOfFirst { it.id == poem.id }
        if (idx < 0) return null to null
        return bookPoems.getOrNull(idx - 1) to bookPoems.getOrNull(idx + 1)
    }

    fun getPoemsInBook(bookUrdu: String): List<Poem> =
        allPoems.filter { it.bookUrdu == bookUrdu }

    fun getHistoricalStory(poemId: String): HistoricalPoemStory? =
        IqbalArchiveCatalog.getHistoricalStory(poemId)

    fun getVerifiedYoutubeLink(poemId: String): VerifiedYoutubeLink? =
        IqbalArchiveCatalog.getVerifiedYoutubeLink(poemId)

    fun getClosingReflectionQuestion(poem: Poem): String =
        IqbalArchiveCatalog.getClosingReflectionQuestion(poem)

    fun lookupWord(
        word: String,
        verse: Verse? = null,
        language: KalamLanguage = KalamLanguage.URDU
    ): LughatEntry = lughatRepository.lookupWord(word, verse, language)

    fun warmupLughat() {
        lughatRepository.warmup()
    }

    fun buildCoupletDeck(
        mood: MoodCuration,
        language: KalamLanguage? = null,
        limit: Int = 40
    ): List<Pair<Verse, Poem>> {
        val basePool = when (language) {
            KalamLanguage.URDU -> urduCouplets
            KalamLanguage.PERSIAN -> allCouplets.filter { it.second.language == KalamLanguage.PERSIAN }
            null -> allCouplets
        }
        val filtered = basePool.filter { (verse, poem) ->
            poem.category in mood.categories && verse.originalLines.isNotEmpty()
        }
        val source = filtered.ifEmpty { basePool }
        return source.shuffled().take(limit)
    }

    fun getRandomUrduCouplet(excludeVerseId: String? = null): Pair<Verse, Poem> {
        val pool = urduCouplets.ifEmpty { allCouplets }
        val candidates = if (excludeVerseId != null && pool.size > 1) {
            pool.filterNot { it.first.id == excludeVerseId }
        } else {
            pool
        }
        return candidates[Random.nextInt(candidates.size)]
    }

    fun getRandomCouplet(excludeVerseId: String? = null): Pair<Verse, Poem> =
        getRandomUrduCouplet(excludeVerseId)

    fun getUniqueBooks(): List<String> =
        allPoems.map { it.bookUrdu }.distinct()

    /**
     * Synchronous filter & normalized multi-word search (used by KalamListScreen and unit tests).
     */
    fun getPoems(
        language: KalamLanguage? = null,
        category: KalamCategory? = null,
        bookUrdu: String? = null,
        query: String = ""
    ): List<Poem> {
        val trimmed = query.trim()
        val normalizedQuery = UrduTextNormalizer.normalize(trimmed)
        val tokens = normalizedQuery.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val lowerTokens = trimmed.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return allPoems.filter { poem ->
            val langMatch = language == null || poem.language == language
            val catMatch = category == null || poem.category == category
            val bookMatch = bookUrdu == null || poem.bookUrdu == bookUrdu
            if (!langMatch || !catMatch || !bookMatch) return@filter false
            if (trimmed.isEmpty()) return@filter true

            val urduBlob = normalizedUrduSearchBlob[poem.id].orEmpty()
            val enRomanBlob = englishAndRomanBlob[poem.id].orEmpty()
            val matchesUrdu = tokens.isNotEmpty() && tokens.all { urduBlob.contains(it, ignoreCase = true) }
            val matchesEnOrRoman = lowerTokens.isNotEmpty() && lowerTokens.all { enRomanBlob.contains(it) }
            matchesUrdu || matchesEnOrRoman
        }
    }

    /**
     * Fast Room FTS4-backed search returning highlighted snippet context.
     * Falls back seamlessly to normalized in-memory scan if FTS index is still seeding or null.
     */
    suspend fun searchPoemsFast(
        language: KalamLanguage? = null,
        category: KalamCategory? = null,
        bookUrdu: String? = null,
        query: String = ""
    ): List<PoemSearchResult> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return getPoems(language, category, bookUrdu, "").map { PoemSearchResult(it) }
        }

        val ftsMatch = UrduTextNormalizer.buildFtsMatchQuery(trimmed)
        val dao = searchDao
        val candidatePoems: List<Poem> = if (dao != null && ftsMatch.isNotBlank() && dao.getIndexedPoemCount() > 0) {
            val ftsIds = runCatching { dao.searchPoemIdsFts(ftsMatch) }.getOrDefault(emptyList())
            val fromFts = ftsIds.mapNotNull { poemById[it] }.filter { poem ->
                (language == null || poem.language == language) &&
                    (category == null || poem.category == category) &&
                    (bookUrdu == null || poem.bookUrdu == bookUrdu)
            }
            fromFts.ifEmpty { getPoems(language, category, bookUrdu, trimmed) }
        } else {
            getPoems(language, category, bookUrdu, trimmed)
        }

        return candidatePoems.map { poem ->
            extractSnippetForPoem(poem, trimmed)
        }
    }

    private fun extractSnippetForPoem(poem: Poem, rawQuery: String): PoemSearchResult {
        val tokens = UrduTextNormalizer.normalize(rawQuery)
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        val lowerTokens = rawQuery.lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }

        for (verse in poem.verses) {
            for (line in verse.originalLines) {
                val normLine = UrduTextNormalizer.normalize(line)
                if (tokens.any { normLine.contains(it) }) {
                    return PoemSearchResult(poem = poem, snippetUrdu = line, matchedFieldUrdu = "متن")
                }
            }
            verse.urduTranslation?.forEach { tr ->
                val normTr = UrduTextNormalizer.normalize(tr)
                if (tokens.any { normTr.contains(it) }) {
                    return PoemSearchResult(poem = poem, snippetUrdu = tr, matchedFieldUrdu = "اردو ترجمہ")
                }
            }
            verse.englishTranslation.forEach { en ->
                if (lowerTokens.any { en.lowercase().contains(it) }) {
                    return PoemSearchResult(poem = poem, snippetUrdu = en, matchedFieldUrdu = "انگریزی ترجمہ")
                }
            }
        }

        val firstLine = poem.verses.firstOrNull()?.originalLines?.firstOrNull().orEmpty()
        return PoemSearchResult(poem = poem, snippetUrdu = firstLine, matchedFieldUrdu = "عنوان")
    }

    // Recent Searches
    fun observeRecentSearches(): Flow<List<RecentSearchEntity>> =
        searchDao?.observeRecentSearches() ?: flowOf(emptyList())

    suspend fun recordRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.length < 2 || searchDao == null) return
        searchDao.upsertRecentSearch(RecentSearchEntity(queryText = clean, lastSearchedAt = System.currentTimeMillis()))
    }

    suspend fun deleteRecentSearch(queryText: String) {
        searchDao?.deleteRecentSearch(queryText)
    }

    suspend fun clearRecentSearches() {
        searchDao?.clearRecentSearches()
    }

    // Sharh & Corrections
    fun observePoemIdsWithSharh(): Flow<Set<String>> {
        val dao = sharhDao ?: return flowOf(seedSharhByPoemId.keys)
        return dao.observePoemIdsWithSharh().map { list ->
            if (list.isEmpty()) seedSharhByPoemId.keys else list.toSet()
        }
    }

    fun observeAllSharhCoverage(): Flow<List<BookSharhCoverage>> {
        val dao = sharhDao ?: return flowOf(computeBookSharhCoverage(seedSharhByPoemId.values.flatten()))
        return dao.observeAllSharhEntries().map { entities ->
            val domainEntries = if (entities.isEmpty()) {
                seedSharhByPoemId.values.flatten()
            } else {
                entities.map { entity ->
                    SharhEntry(
                        id = entity.id,
                        poemId = entity.poemId,
                        coupletIndex = entity.coupletIndex,
                        language = entity.language,
                        mafhoom = entity.mafhoom,
                        tashreeh = entity.tashreeh,
                        background = entity.background,
                        words = emptyList(),
                        quranicRefs = emptyList(),
                        historicalRefs = emptyList(),
                        conceptIds = emptyList(),
                        sourceId = entity.sourceId,
                        authorLabel = entity.authorLabel,
                        reviewStatus = SharhReviewStatus.fromRaw(entity.reviewStatus),
                        sourceTitleUrdu = sourcesManifest.findById(entity.sourceId)?.titleUrdu.orEmpty()
                    )
                }
            }
            computeBookSharhCoverage(domainEntries)
        }
    }

    fun computeBookSharhCoverage(entries: List<SharhEntry>): List<BookSharhCoverage> {
        val groupedByPoem = entries.groupBy { it.poemId }
        return allBookObjects.map { book ->
            val bookPoems = allPoems.filter { it.bookUrdu == book.titleUrdu }
            val withSharh = bookPoems.filter { groupedByPoem.containsKey(it.id) }
            val bookEntries = withSharh.flatMap { groupedByPoem[it.id].orEmpty() }
            val authCount = bookEntries.count { it.reviewStatus.isAuthoritative }
            val draftCount = bookEntries.count { !it.reviewStatus.isAuthoritative }
            BookSharhCoverage(
                bookUrdu = book.titleUrdu,
                totalPoems = bookPoems.size,
                poemsWithSharh = withSharh.size,
                authoritativeCount = authCount,
                draftOrReviewCount = draftCount
            )
        }
    }

    fun observeSharhForPoem(poemId: String): Flow<List<SharhEntry>> {
        val dao = sharhDao ?: return flowOf(seedSharhByPoemId[poemId].orEmpty())
        return dao.observeSharhForPoem(poemId).map { entities ->
            if (entities.isEmpty()) {
                seedSharhByPoemId[poemId].orEmpty()
            } else {
                entities.map { mapSharhEntity(it) }
            }
        }
    }

    suspend fun getSharhForPoem(poemId: String): List<SharhEntry> {
        val dao = sharhDao ?: return seedSharhByPoemId[poemId].orEmpty()
        val entities = dao.getSharhForPoem(poemId)
        if (entities.isEmpty()) return seedSharhByPoemId[poemId].orEmpty()
        return entities.map { mapSharhEntity(it) }
    }

    private fun mapSharhEntity(entity: SharhEntryEntity): SharhEntry {
        val words = runCatching { SharhSeedLoader.parseWords(JSONArray(entity.lughatNotesJson)) }
            .getOrDefault(emptyList())
        val quranRefs = runCatching {
            val arr = JSONArray(entity.quranicRefsJson)
            val list = mutableListOf<QuranRef>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val src = obj.optString("sourceId").trim()
                val arabic = obj.optString("arabicText").trim()
                val surah = obj.optString("surah").trim()
                if (src.isNotEmpty() && arabic.isNotEmpty() && surah.isNotEmpty()) {
                    list.add(
                        QuranRef(
                            id = obj.optString("id"),
                            surah = surah,
                            ayah = obj.optString("ayah"),
                            arabicText = arabic,
                            urduMeaning = obj.optString("urduMeaning"),
                            sourceId = src
                        )
                    )
                }
            }
            list
        }.getOrDefault(emptyList())
        val histRefs = runCatching {
            SharhSeedLoader.parseHistoricalRefs(JSONArray(entity.historicalRefsJson))
        }.getOrDefault(emptyList())
        val conceptIds = runCatching {
            SharhSeedLoader.parseStringArray(JSONArray(entity.conceptIdsJson))
        }.getOrDefault(emptyList())
        val dataset = sourcesManifest.findById(entity.sourceId)

        val seedMatch = seedSharhByPoemId[entity.poemId]
            ?.firstOrNull { it.id == entity.id || it.coupletIndex == entity.coupletIndex }

        return SharhEntry(
            id = entity.id,
            poemId = entity.poemId,
            coupletIndex = entity.coupletIndex,
            language = entity.language,
            mafhoom = entity.mafhoom,
            tashreeh = entity.tashreeh,
            background = entity.background,
            words = words,
            quranicRefs = quranRefs,
            historicalRefs = histRefs,
            conceptIds = conceptIds,
            sourceId = entity.sourceId,
            authorLabel = entity.authorLabel.ifBlank { dataset?.author.orEmpty() },
            reviewStatus = SharhReviewStatus.fromRaw(entity.reviewStatus),
            sourceTitleUrdu = dataset?.titleUrdu.orEmpty(),
            sourceUrl = seedMatch?.sourceUrl?.ifBlank { dataset?.url.orEmpty() }
                ?: dataset?.url.orEmpty(),
            mafhoomEnglish = seedMatch?.mafhoomEnglish.orEmpty()
        )
    }

    suspend fun saveCorrectionDraft(payload: CorrectionPayload): Long {
        val dao = sharhDao ?: return -1L
        return dao.insertCorrectionDraft(
            CorrectionDraftEntity(
                targetType = payload.targetType.name,
                bookUrdu = payload.bookUrdu,
                poemId = payload.poemId,
                poemTitleUrdu = payload.poemTitleUrdu,
                coupletIndex = payload.coupletIndex,
                excerpt = payload.excerpt,
                userNote = payload.userNote
            )
        )
    }

    /**
     * Alphabetical Radif / First-Line index ("ردیف کے مطابق فہرست") grouped by opening letter of the first hemistich.
     */
    fun getRadifIndexGroups(language: KalamLanguage? = null): List<RadifGroup> {
        val targetPoems = when (language) {
            KalamLanguage.URDU -> urduPoems
            KalamLanguage.PERSIAN -> persianPoems
            null -> allPoems
        }
        val grouped = LinkedHashMap<String, MutableList<Pair<String, Poem>>>()
        for (poem in targetPoems) {
            val firstLine = poem.verses.firstOrNull()?.originalLines?.firstOrNull()?.trim() ?: poem.titleUrdu
            val firstChar = firstLine.firstOrNull { !it.isWhitespace() }?.toString() ?: "ا"
            val normalizedChar = when (firstChar) {
                "آ", "أ", "إ" -> "ا"
                else -> firstChar
            }
            grouped.getOrPut(normalizedChar) { mutableListOf() }.add(firstLine to poem)
        }
        return grouped.entries
            .sortedBy { it.key }
            .map { (letter, list) ->
                RadifGroup(
                    letter = letter,
                    entries = list.sortedBy { it.first }
                )
            }
    }

    // Bookmarks & Notes
    fun observeFavoriteVerses(): Flow<List<FavoriteVerseEntity>> =
        bookmarkDao.observeFavoriteVerses()

    fun observeFavoritePoems(): Flow<List<FavoritePoemEntity>> =
        bookmarkDao.observeFavoritePoems()

    suspend fun toggleFavoriteVerse(verse: Verse, currentlySaved: Boolean) {
        if (currentlySaved) {
            bookmarkDao.deleteFavoriteVerse(verse.id)
        } else {
            val existing = bookmarkDao.getFavoriteVerse(verse.id)
            bookmarkDao.insertFavoriteVerse(
                FavoriteVerseEntity(
                    verseId = verse.id,
                    poemId = verse.poemId,
                    personalNote = existing?.personalNote.orEmpty()
                )
            )
        }
    }

    suspend fun savePersonalNoteForVerse(verse: Verse, note: String) {
        val clean = note.trim()
        val existing = bookmarkDao.getFavoriteVerse(verse.id)
        if (existing != null) {
            bookmarkDao.updateVerseNote(verse.id, clean)
        } else if (clean.isNotEmpty()) {
            bookmarkDao.insertFavoriteVerse(
                FavoriteVerseEntity(
                    verseId = verse.id,
                    poemId = verse.poemId,
                    personalNote = clean
                )
            )
        }
    }

    suspend fun updateVerseNote(verseId: String, note: String) {
        bookmarkDao.updateVerseNote(verseId, note)
    }

    suspend fun removeFavoriteVerse(verseId: String) {
        bookmarkDao.deleteFavoriteVerse(verseId)
    }

    suspend fun toggleFavoritePoem(poemId: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            bookmarkDao.deleteFavoritePoem(poemId)
        } else {
            bookmarkDao.insertFavoritePoem(FavoritePoemEntity(poemId = poemId))
        }
    }

    // ذاتی بیاض (Custom Folders)
    fun observeByaazCollections(): Flow<List<ByaazCollectionEntity>> =
        bookmarkDao.observeByaazCollections()

    fun observeAllByaazItems(): Flow<List<ByaazItemEntity>> =
        bookmarkDao.observeAllByaazItems()

    suspend fun createByaazCollection(nameUrdu: String): Long {
        val clean = nameUrdu.trim()
        if (clean.isEmpty()) return -1L
        return bookmarkDao.insertByaazCollection(ByaazCollectionEntity(nameUrdu = clean))
    }

    suspend fun deleteByaazCollection(collectionId: Long) {
        bookmarkDao.deleteByaazItemsForCollection(collectionId)
        bookmarkDao.deleteByaazCollection(collectionId)
    }

    suspend fun addVerseToByaaz(collectionId: Long, verseId: String, poemId: String = verseById[verseId]?.second?.id.orEmpty()) {
        bookmarkDao.insertByaazItem(
            ByaazItemEntity(
                collectionId = collectionId,
                verseId = verseId,
                poemId = poemId
            )
        )
    }

    suspend fun removeVerseFromByaaz(collectionId: Long, verseId: String) {
        bookmarkDao.deleteByaazItem(collectionId = collectionId, verseId = verseId)
    }

    // Reading Progress & Streak System
    fun observeReadPoems(): Flow<List<ReadPoemEntity>> = bookmarkDao.observeReadPoems()

    fun observeStreakDays(): Flow<List<ReadingStreakDayEntity>> = bookmarkDao.observeStreakDays()

    suspend fun markPoemReadAndTrackStreak(poemId: String) {
        val now = System.currentTimeMillis()
        val existing = bookmarkDao.getReadPoem(poemId)
        bookmarkDao.upsertReadPoem(
            ReadPoemEntity(
                poemId = poemId,
                firstReadAt = existing?.firstReadAt ?: now,
                lastReadAt = now,
                readCount = (existing?.readCount ?: 0) + 1
            )
        )
        val todayEpochDay = currentLocalEpochDay()
        val existingDay = bookmarkDao.getStreakDay(todayEpochDay)
        bookmarkDao.upsertStreakDay(
            ReadingStreakDayEntity(
                epochDay = todayEpochDay,
                poemsReadOnDay = (existingDay?.poemsReadOnDay ?: 0) + 1
            )
        )
    }

    fun computeStreakStatus(
        streakDays: List<ReadingStreakDayEntity>,
        readPoemsCount: Int,
        todayEpochDay: Long = currentLocalEpochDay()
    ): StreakStatus {
        val daySet = streakDays.map { it.epochDay }.toSet()
        val readToday = todayEpochDay in daySet

        var currentStreak = 0
        var cursor = if (readToday) todayEpochDay else (todayEpochDay - 1L)
        while (cursor in daySet) {
            currentStreak++
            cursor--
        }

        val sortedDays = daySet.sorted()
        var longest = 0
        var run = 0
        var prev: Long? = null
        for (d in sortedDays) {
            run = if (prev != null && d == prev + 1L) run + 1 else 1
            if (run > longest) longest = run
            prev = d
        }

        val rankInfo = when {
            readPoemsCount >= 100 -> Triple("مردِ قلندر", null, 0)
            readPoemsCount >= 50 -> Triple("محرمِ اسرار", "مردِ قلندر", 100 - readPoemsCount)
            readPoemsCount >= 20 -> Triple("مسافرِ لاہور", "محرمِ اسرار", 50 - readPoemsCount)
            readPoemsCount >= 5 -> Triple("جویائے خودی", "مسافرِ لاہور", 20 - readPoemsCount)
            else -> Triple("طالبِ اقبال", "جویائے خودی", 5 - readPoemsCount)
        }

        return StreakStatus(
            currentStreakDays = currentStreak,
            longestStreakDays = longest,
            readToday = readToday,
            totalPoemsRead = readPoemsCount,
            rankTitleUrdu = rankInfo.first,
            nextRankTitleUrdu = rankInfo.second,
            poemsNeededForNextRank = rankInfo.third.coerceAtLeast(0)
        )
    }

    fun computeBookProgress(readPoemIds: Set<String>): List<BookProgress> {
        return allBookObjects.map { book ->
            val count = allPoems.count { it.bookUrdu == book.titleUrdu && it.id in readPoemIds }
            BookProgress(book = book, readPoemCount = count)
        }
    }

    /**
     * Generates Bait-Bazi verse completion questions STRICTLY from poems the user has already read.
     */
    fun buildBaitBaziQuestions(readPoemIds: Set<String>, count: Int = 5): List<BaitBaziQuestion> {
        val eligiblePoems = allPoems.filter { it.id in readPoemIds }
        val eligibleCouplets = eligiblePoems.flatMap { p ->
            p.verses.filter { it.originalLines.size >= 2 }.map { v -> v to p }
        }
        if (eligibleCouplets.isEmpty()) return emptyList()

        val allSecondLines = allCouplets
            .mapNotNull { it.first.originalLines.getOrNull(1)?.trim() }
            .filter { it.isNotBlank() }
            .distinct()

        val picked = eligibleCouplets.shuffled().take(count)
        return picked.map { (verse, poem) ->
            val firstLine = verse.originalLines[0].trim()
            val correctSecondLine = verse.originalLines[1].trim()
            val distractors = allSecondLines
                .filter { it != correctSecondLine }
                .shuffled()
                .take(3)
            val combined = (distractors + correctSecondLine).shuffled()
            BaitBaziQuestion(
                poemId = poem.id,
                poemTitleUrdu = poem.titleUrdu,
                bookUrdu = poem.bookUrdu,
                verseId = verse.id,
                firstHemistich = firstLine,
                options = combined,
                correctIndex = combined.indexOf(correctSecondLine).coerceAtLeast(0)
            )
        }
    }

    fun currentLocalEpochDay(): Long {
        val cal = Calendar.getInstance()
        val offsetMillis = TimeZone.getDefault().getOffset(cal.timeInMillis)
        return (cal.timeInMillis + offsetMillis) / 86_400_000L
    }
}
