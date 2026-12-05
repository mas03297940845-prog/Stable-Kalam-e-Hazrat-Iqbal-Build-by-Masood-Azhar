package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.BadgeEntity
import com.example.data.local.ByaazCollectionEntity
import com.example.data.local.ByaazItemEntity
import com.example.data.local.CourseProgressEntity
import com.example.data.local.FavoritePoemEntity
import com.example.data.local.FavoriteVerseEntity
import com.example.data.local.GameSessionEntity
import com.example.data.local.GameStatEntity
import com.example.data.local.MemoryProgressEntity
import com.example.data.local.ReadPoemEntity
import com.example.data.local.ReadingStreakDayEntity
import com.example.data.local.RecentSearchEntity
import com.example.data.local.SavedWordEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.BookmarkedVerseDetail
import com.example.data.repository.ByaazCollectionDetail
import com.example.data.repository.CourseAndSpheresCatalog
import com.example.data.repository.GuidedCourse
import com.example.data.repository.KalamRepository
import com.example.data.repository.RadifGroup
import com.example.model.BaitBaziQuestion
import com.example.model.BiographySection
import com.example.model.BookProgress
import com.example.model.BookSharhCoverage
import com.example.model.HistoricalPoemStory
import com.example.model.IqbalConceptEntry
import com.example.model.KalamBook
import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.LughatEntry
import com.example.model.MoodCuration
import com.example.model.NavDockPosition
import com.example.model.Poem
import com.example.model.PoemSearchResult
import com.example.model.ReadingSurfaceMode
import com.example.model.SharhEntry
import com.example.model.SourcesManifest
import com.example.model.StreakStatus
import com.example.model.UrduFontOption
import com.example.model.VerifiedYoutubeLink
import com.example.model.Verse
import com.example.notifications.DailySherNotificationScheduler
import com.example.ui.screens.ActiveGameRoundState
import com.example.util.CorrectionPayload
import com.example.util.GameEngine
import com.example.util.GameModeId
import com.example.util.LughatQuizItem
import com.example.util.ProsodyEntry
import com.example.util.Sm2Quality
import com.example.util.Sm2Scheduler
import com.example.util.Sm2State
import com.example.util.UrduTextNormalizer
import com.example.widget.SherAppWidgetProvider
import com.example.widget.WidgetRefreshPrefs
import org.json.JSONArray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KalamUiState(
    val preferencesLoaded: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val urduBooks: List<KalamBook> = emptyList(),
    val persianBooks: List<KalamBook> = emptyList(),
    val urduBookTitles: List<String> = emptyList(),
    val persianBookTitles: List<String> = emptyList(),
    val bookProgressById: Map<String, BookProgress> = emptyMap(),
    val streakStatus: StreakStatus = StreakStatus(
        currentStreakDays = 0,
        longestStreakDays = 0,
        readToday = false,
        totalPoemsRead = 0,
        rankTitleUrdu = "طالبِ اقبال",
        nextRankTitleUrdu = "جویائے خودی",
        poemsNeededForNextRank = 5
    ),
    val readPoemIds: Set<String> = emptySet(),
    val urduPoems: List<Poem> = emptyList(),
    val persianPoems: List<Poem> = emptyList(),
    val allBooks: List<String> = emptyList(),
    val biographySections: List<BiographySection> = emptyList(),
    val conceptsLexicon: List<IqbalConceptEntry> = emptyList(),
    val radifGroups: List<RadifGroup> = emptyList(),
    val featuredCouplet: Pair<Verse, Poem>? = null,
    val deckMood: MoodCuration = MoodCuration.ALL,
    val deckLanguageFilter: KalamLanguage? = null,
    val coupletDeck: List<Pair<Verse, Poem>> = emptyList(),
    val lastReadPoem: Poem? = null,
    val favoriteVerseIds: Set<String> = emptySet(),
    val favoritePoemIds: Set<String> = emptySet(),
    val verseNotesById: Map<String, String> = emptyMap(),
    val bookmarkedVerses: List<BookmarkedVerseDetail> = emptyList(),
    val annotatedVerses: List<BookmarkedVerseDetail> = emptyList(),
    val bookmarkedPoems: List<Poem> = emptyList(),
    val byaazCollections: List<ByaazCollectionEntity> = emptyList(),
    val byaazItems: List<ByaazItemEntity> = emptyList(),
    val byaazDetails: List<ByaazCollectionDetail> = emptyList(),
    val searchQuery: String = "",
    val searchLanguageFilter: KalamLanguage? = null,
    val searchBookFilter: String? = null,
    val searchCategoryFilter: KalamCategory? = null,
    val searchResults: List<Poem> = emptyList(),
    val searchSnippetResults: List<PoemSearchResult> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val poemIdsWithSharh: Set<String> = emptySet(),
    val sharhCoverage: List<BookSharhCoverage> = emptyList(),
    val sourcesManifest: SourcesManifest = SourcesManifest(
        manifestVersion = 1,
        appUrduName = "کلامِ حضرت اقبالؒ",
        appEnglishName = "Kalam-e-Hazrat Iqbal",
        kulliyatSourceEditionNote = "",
        datasets = emptyList()
    ),
    val urduBookFilter: String? = null,
    val persianBookFilter: String? = null,
    val urduCategoryFilter: KalamCategory? = null,
    val persianCategoryFilter: KalamCategory? = null,
    val memoryProgress: List<MemoryProgressEntity> = emptyList(),
    val savedWords: List<SavedWordEntity> = emptyList(),
    val courseProgress: List<CourseProgressEntity> = emptyList(),
    val courses: List<GuidedCourse> = emptyList(),
    val dueMemoryCount: Int = 0,
    val dueWordsCount: Int = 0,
    val gameStats: GameStatEntity? = null,
    val recentGameSessions: List<GameSessionEntity> = emptyList(),
    val unlockedBadges: List<BadgeEntity> = emptyList(),
    val activeGameRound: ActiveGameRoundState? = null,
    val reviewedProsodyCount: Int = 0
)

@OptIn(FlowPreview::class)
class KalamViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferencesRepository = UserPreferencesRepository(application)
    private val db = AppDatabase.getInstance(application)
    private val learningDao = db.learningDao()
    private val gameDao = db.gameDao()
    private val bundledCourses: List<GuidedCourse> = CourseAndSpheresCatalog.loadCourses(appContext)
    private val repository = KalamRepository(
        bookmarkDao = db.bookmarkDao(),
        context = application,
        searchDao = db.searchDao(),
        sharhDao = db.sharhDao()
    )

    private val featuredCoupletFlow = MutableStateFlow(repository.getRandomUrduCouplet())
    private val deckMoodFlow = MutableStateFlow(MoodCuration.ALL)
    private val deckLanguageFlow = MutableStateFlow<KalamLanguage?>(null)
    private val coupletDeckFlow = MutableStateFlow<List<Pair<Verse, Poem>>>(emptyList())
    private val radifGroupsFlow = MutableStateFlow<List<RadifGroup>>(emptyList())
    private val activeGameRoundFlow = MutableStateFlow<ActiveGameRoundState?>(null)
    private val reviewedProsodyFlow = MutableStateFlow<List<ProsodyEntry>>(emptyList())
    private val lughatQuizPoolFlow = MutableStateFlow<List<LughatQuizItem>>(emptyList())
    private val shownTutorialModes = mutableSetOf<GameModeId>()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureDatabaseSeeded(db)
            coupletDeckFlow.value = repository.buildCoupletDeck(deckMoodFlow.value, deckLanguageFlow.value, 40)
            radifGroupsFlow.value = repository.getRadifIndexGroups(null)
            repository.warmupLughat()
            reviewedProsodyFlow.value = GameEngine.getReviewedProsodyEntries(appContext)
            lughatQuizPoolFlow.value = repository.lughatRepository.getQuizItems(100)
        }
    }

    private val searchQueryFlow = MutableStateFlow("")
    private val searchLangFlow = MutableStateFlow<KalamLanguage?>(null)
    private val searchBookFlow = MutableStateFlow<String?>(null)
    private val searchCategoryFlow = MutableStateFlow<KalamCategory?>(null)
    private val urduBookFlow = MutableStateFlow<String?>(null)
    private val persianBookFlow = MutableStateFlow<String?>(null)
    private val urduCategoryFlow = MutableStateFlow<KalamCategory?>(null)
    private val persianCategoryFlow = MutableStateFlow<KalamCategory?>(null)

    private data class ListFilters(
        val searchLang: KalamLanguage?,
        val searchBook: String?,
        val searchCat: KalamCategory?,
        val urduBook: String?,
        val persianBook: String?,
        val urduCat: KalamCategory?,
        val persianCat: KalamCategory?
    )

    private data class DeckSnapshot(
        val mood: MoodCuration,
        val language: KalamLanguage?,
        val deck: List<Pair<Verse, Poem>>
    )

    private val deckSnapshotFlow = combine(
        deckMoodFlow,
        deckLanguageFlow,
        coupletDeckFlow
    ) { mood, lang, deck ->
        DeckSnapshot(mood, lang, deck)
    }

    private val listFiltersFlow = combine(
        combine(searchLangFlow, searchBookFlow, searchCategoryFlow) { l, b, c -> Triple(l, b, c) },
        combine(urduBookFlow, persianBookFlow, urduCategoryFlow, persianCategoryFlow) { ub, pb, uc, pc ->
            arrayOf<Any?>(ub, pb, uc, pc)
        }
    ) { searchTriple, kalamArr ->
        ListFilters(
            searchLang = searchTriple.first,
            searchBook = searchTriple.second,
            searchCat = searchTriple.third,
            urduBook = kalamArr[0] as String?,
            persianBook = kalamArr[1] as String?,
            urduCat = kalamArr[2] as KalamCategory?,
            persianCat = kalamArr[3] as KalamCategory?
        )
    }

    private val searchResultsFlow: Flow<List<PoemSearchResult>> = combine(
        searchQueryFlow.debounce(90),
        searchLangFlow,
        searchBookFlow,
        searchCategoryFlow
    ) { query, lang, book, cat ->
        repository.searchPoemsFast(
            language = lang,
            category = cat,
            bookUrdu = book,
            query = query
        )
    }.flowOn(Dispatchers.IO)

    private val roomLibraryFlow = combine(
        repository.observeFavoriteVerses(),
        repository.observeFavoritePoems(),
        repository.observeByaazCollections(),
        repository.observeAllByaazItems(),
        repository.observeReadPoems()
    ) { favVerses: List<FavoriteVerseEntity>,
        favPoems: List<FavoritePoemEntity>,
        collections: List<ByaazCollectionEntity>,
        items: List<ByaazItemEntity>,
        readPoems: List<ReadPoemEntity> ->
        RoomSnapshot(favVerses, favPoems, collections, items, readPoems)
    }

    private data class RoomSnapshot(
        val favVerses: List<FavoriteVerseEntity>,
        val favPoems: List<FavoritePoemEntity>,
        val collections: List<ByaazCollectionEntity>,
        val items: List<ByaazItemEntity>,
        val readPoems: List<ReadPoemEntity>
    )

    private data class SharhAndRecentSnapshot(
        val recentSearches: List<RecentSearchEntity>,
        val poemIdsWithSharh: Set<String>,
        val sharhCoverage: List<BookSharhCoverage>
    )

    private val sharhAndRecentFlow = combine(
        repository.observeRecentSearches(),
        repository.observePoemIdsWithSharh(),
        repository.observeAllSharhCoverage()
    ) { recents, sharhIds, coverage ->
        SharhAndRecentSnapshot(recents, sharhIds, coverage)
    }

    private data class SearchAndFilterSnapshot(
        val featured: Pair<Verse, Poem>,
        val deckSnapshot: DeckSnapshot,
        val query: String,
        val snippetResults: List<PoemSearchResult>,
        val filters: ListFilters
    )

    private data class LearningSnapshot(
        val memoryProgress: List<MemoryProgressEntity>,
        val savedWords: List<SavedWordEntity>,
        val courseProgress: List<CourseProgressEntity>
    )

    private data class GameSnapshot(
        val stats: GameStatEntity?,
        val sessions: List<GameSessionEntity>,
        val badges: List<BadgeEntity>,
        val activeRound: ActiveGameRoundState?,
        val reviewedProsodyCount: Int
    )

    private val gameFlow = combine(
        gameDao.observeGlobalStats(),
        gameDao.observeRecentSessions(),
        gameDao.observeBadges(),
        activeGameRoundFlow,
        reviewedProsodyFlow
    ) { stats, sessions, badges, activeRound, prosody ->
        GameSnapshot(stats, sessions, badges, activeRound, prosody.size)
    }

    private val learningFlow = combine(
        learningDao.observeAllMemoryProgress(),
        learningDao.observeSavedWords(),
        learningDao.observeCourseProgress()
    ) { mem, words, coursesProg ->
        LearningSnapshot(mem, words, coursesProg)
    }

    private val learningAndGameFlow = combine(learningFlow, gameFlow) { l, g -> l to g }

    val uiState: StateFlow<KalamUiState> = combine(
        combine(
            preferencesRepository.preferencesFlow,
            roomLibraryFlow,
            repository.observeStreakDays(),
            sharhAndRecentFlow
        ) { prefs, room, streakDays, sharhRecent ->
            Quad(prefs, room, streakDays, sharhRecent)
        },
        combine(
            featuredCoupletFlow,
            deckSnapshotFlow,
            searchQueryFlow,
            searchResultsFlow,
            listFiltersFlow
        ) { featured, deckSnap, query, snippetResults, filters ->
            SearchAndFilterSnapshot(featured, deckSnap, query, snippetResults, filters)
        },
        radifGroupsFlow,
        learningAndGameFlow
    ) { (prefs, room, streakDays, sharhRecent), sf: SearchAndFilterSnapshot, radifGroups: List<RadifGroup>, (learning, game) ->

        val bookmarkedVerseDetails = room.favVerses.mapNotNull { entity ->
            repository.getVerseWithPoem(entity.verseId)?.let { (verse, poem) ->
                BookmarkedVerseDetail(entity = entity, verse = verse, poem = poem)
            }
        }
        val annotatedList = bookmarkedVerseDetails.filter { it.entity.personalNote.isNotBlank() }
        val verseNotesMap = room.favVerses
            .filter { it.personalNote.isNotBlank() }
            .associate { it.verseId to it.personalNote }

        val bookmarkedPoemList = room.favPoems.mapNotNull { entity ->
            repository.getPoemById(entity.poemId)
        }
        val lastRead = prefs.lastReadPoemId?.let { repository.getPoemById(it) }

        val byaazDetails = room.collections.map { col ->
            val colItems = room.items.filter { it.collectionId == col.id }
            val verses = colItems.mapNotNull { repository.getVerseWithPoem(it.verseId) }
            ByaazCollectionDetail(collection = col, verses = verses)
        }

        val readIds = room.readPoems.map { it.poemId }.toSet()
        val bookProgressMap = repository.computeBookProgress(readIds).associateBy { it.book.id }
        val streakStatus = repository.computeStreakStatus(streakDays, readIds.size)

        val todayDay = Sm2Scheduler.currentEpochDay()
        val dueMemCount = learning.memoryProgress.count { it.dueEpochDay <= todayDay }
        val dueWordCount = learning.savedWords.count { it.dueEpochDay <= todayDay }

        KalamUiState(
            preferencesLoaded = true,
            preferences = prefs,
            urduBooks = repository.urduBooks,
            persianBooks = repository.persianBooks,
            urduBookTitles = repository.urduBookTitles,
            persianBookTitles = repository.persianBookTitles,
            bookProgressById = bookProgressMap,
            streakStatus = streakStatus,
            readPoemIds = readIds,
            urduPoems = repository.getPoems(
                language = KalamLanguage.URDU,
                category = sf.filters.urduCat,
                bookUrdu = sf.filters.urduBook
            ),
            persianPoems = repository.getPoems(
                language = KalamLanguage.PERSIAN,
                category = sf.filters.persianCat,
                bookUrdu = sf.filters.persianBook
            ),
            allBooks = repository.getUniqueBooks(),
            biographySections = repository.biographySections,
            conceptsLexicon = repository.conceptsLexicon,
            radifGroups = radifGroups,
            featuredCouplet = sf.featured,
            deckMood = sf.deckSnapshot.mood,
            deckLanguageFilter = sf.deckSnapshot.language,
            coupletDeck = sf.deckSnapshot.deck,
            lastReadPoem = lastRead,
            favoriteVerseIds = room.favVerses.map { it.verseId }.toSet(),
            favoritePoemIds = room.favPoems.map { it.poemId }.toSet(),
            verseNotesById = verseNotesMap,
            bookmarkedVerses = bookmarkedVerseDetails,
            annotatedVerses = annotatedList,
            bookmarkedPoems = bookmarkedPoemList,
            byaazCollections = room.collections,
            byaazItems = room.items,
            byaazDetails = byaazDetails,
            searchQuery = sf.query,
            searchLanguageFilter = sf.filters.searchLang,
            searchBookFilter = sf.filters.searchBook,
            searchCategoryFilter = sf.filters.searchCat,
            searchResults = sf.snippetResults.map { it.poem },
            searchSnippetResults = sf.snippetResults,
            recentSearches = sharhRecent.recentSearches.map { it.queryText },
            poemIdsWithSharh = sharhRecent.poemIdsWithSharh,
            sharhCoverage = sharhRecent.sharhCoverage,
            sourcesManifest = repository.sourcesManifest,
            urduBookFilter = sf.filters.urduBook,
            persianBookFilter = sf.filters.persianBook,
            urduCategoryFilter = sf.filters.urduCat,
            persianCategoryFilter = sf.filters.persianCat,
            memoryProgress = learning.memoryProgress,
            savedWords = learning.savedWords,
            courseProgress = learning.courseProgress,
            courses = bundledCourses,
            dueMemoryCount = dueMemCount,
            dueWordsCount = dueWordCount,
            gameStats = game.stats,
            recentGameSessions = game.sessions,
            unlockedBadges = game.badges,
            activeGameRound = game.activeRound,
            reviewedProsodyCount = game.reviewedProsodyCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KalamUiState(
            preferencesLoaded = false,
            urduBooks = repository.urduBooks,
            persianBooks = repository.persianBooks,
            urduBookTitles = repository.urduBookTitles,
            persianBookTitles = repository.persianBookTitles,
            urduPoems = repository.urduPoems,
            persianPoems = repository.persianPoems,
            allBooks = repository.getUniqueBooks(),
            biographySections = repository.biographySections,
            conceptsLexicon = repository.conceptsLexicon,
            radifGroups = emptyList(),
            featuredCouplet = featuredCoupletFlow.value,
            coupletDeck = emptyList(),
            searchResults = repository.allPoems,
            sourcesManifest = repository.sourcesManifest,
            courses = bundledCourses
        )
    )

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    fun getPoemById(poemId: String): Poem? = repository.getPoemById(poemId)

    fun getVerseWithPoem(verseId: String): Pair<Verse, Poem>? = repository.getVerseWithPoem(verseId)

    fun getPoemsInBook(bookUrdu: String): List<Poem> = repository.getPoemsInBook(bookUrdu)

    fun getHistoricalStory(poemId: String): HistoricalPoemStory? = repository.getHistoricalStory(poemId)

    fun getVerifiedYoutubeLink(poemId: String): VerifiedYoutubeLink? = repository.getVerifiedYoutubeLink(poemId)

    fun getClosingReflectionQuestion(poem: Poem): String = repository.getClosingReflectionQuestion(poem)

    fun observeSharhForPoem(poemId: String): Flow<List<SharhEntry>> =
        repository.observeSharhForPoem(poemId)

    fun lookupWord(
        word: String,
        verse: Verse? = null,
        language: KalamLanguage = KalamLanguage.URDU
    ): LughatEntry = repository.lookupWord(word, verse, language)

    fun buildBaitBaziQuestions(count: Int = 5): List<BaitBaziQuestion> =
        repository.buildBaitBaziQuestions(uiState.value.readPoemIds, count)

    fun refreshFeaturedCouplet() {
        val currentId = featuredCoupletFlow.value.first.id
        featuredCoupletFlow.value = repository.getRandomUrduCouplet(excludeVerseId = currentId)
    }

    fun selectDeckMood(mood: MoodCuration) {
        deckMoodFlow.value = mood
        coupletDeckFlow.value = repository.buildCoupletDeck(mood, deckLanguageFlow.value, 40)
    }

    fun setDeckLanguageFilter(language: KalamLanguage?) {
        deckLanguageFlow.value = language
        coupletDeckFlow.value = repository.buildCoupletDeck(deckMoodFlow.value, language, 40)
    }

    fun reshuffleDeck() {
        coupletDeckFlow.value = repository.buildCoupletDeck(deckMoodFlow.value, deckLanguageFlow.value, 40)
    }

    fun markPoemAsRead(poemId: String) {
        viewModelScope.launch {
            preferencesRepository.setLastReadPoemId(poemId)
            repository.markPoemReadAndTrackStreak(poemId)
        }
    }

    fun setAppLanguage(language: com.example.model.AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setAppLanguage(language)
            SherAppWidgetProvider.updateAllWidgets(appContext)
        }
    }

    fun setSurfaceMode(mode: ReadingSurfaceMode) {
        viewModelScope.launch {
            preferencesRepository.setSurfaceMode(mode)
        }
    }

    fun cycleSurfaceMode(effectiveDark: Boolean) {
        val next = when (uiState.value.preferences.surfaceMode) {
            ReadingSurfaceMode.LIGHT -> ReadingSurfaceMode.SEPIA
            ReadingSurfaceMode.SEPIA -> ReadingSurfaceMode.DARK
            ReadingSurfaceMode.DARK -> ReadingSurfaceMode.LIGHT
            ReadingSurfaceMode.SYSTEM -> if (effectiveDark) ReadingSurfaceMode.LIGHT else ReadingSurfaceMode.SEPIA
        }
        setSurfaceMode(next)
    }

    fun setUseDynamicColors(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setUseDynamicWallpaperColors(enabled)
        }
    }

    fun setUrduFont(option: UrduFontOption) {
        viewModelScope.launch {
            preferencesRepository.setUrduFont(option)
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch {
            preferencesRepository.setFontScale(scale)
        }
    }

    fun setLineSpacingMultiplier(multiplier: Float) {
        viewModelScope.launch {
            preferencesRepository.setLineSpacingMultiplier(multiplier)
        }
    }

    fun setShowUrduForPersian(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowUrduTranslationForPersian(show)
        }
    }

    fun setShowEnglishTranslation(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowEnglishTranslation(show)
        }
    }

    fun setUseUrduNumerals(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setUseUrduNumerals(enabled)
        }
    }

    fun setNavDockPosition(position: NavDockPosition) {
        viewModelScope.launch {
            preferencesRepository.setNavDockPosition(position)
        }
    }

    fun setReduceEffects(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setReduceEffects(enabled)
        }
    }

    fun markSplashSeen(versionCode: Int) {
        viewModelScope.launch {
            preferencesRepository.setLastSplashedVersionCode(versionCode)
        }
    }

    fun setWidgetAutoRefreshOnUnlock(enabled: Boolean) {
        WidgetRefreshPrefs.setAutoRefreshOnUnlock(appContext, enabled)
        viewModelScope.launch {
            preferencesRepository.setWidgetAutoRefreshOnUnlock(enabled)
        }
    }

    fun setShowSpecialDaysBanner(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowSpecialDaysBanner(show)
        }
    }

    fun setDyslexiaFriendlyReading(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDyslexiaFriendlyReading(enabled)
        }
    }

    fun setWeeklyReadingGoal(goal: Int) {
        viewModelScope.launch {
            preferencesRepository.setWeeklyReadingGoal(goal)
        }
    }

    fun setDailyNotification(enabled: Boolean, hour: Int = 8, minute: Int = 0) {
        viewModelScope.launch {
            preferencesRepository.setDailyNotification(enabled, hour, minute)
            if (enabled) {
                DailySherNotificationScheduler.scheduleDaily(appContext, hour, minute)
            } else {
                DailySherNotificationScheduler.cancelDaily(appContext)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun recordRecentSearch(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.recordRecentSearch(query)
        }
    }

    fun deleteRecentSearch(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteRecentSearch(query)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearRecentSearches()
        }
    }

    fun updateSearchLanguageFilter(language: KalamLanguage?) {
        searchLangFlow.value = language
    }

    fun updateSearchBookFilter(bookUrdu: String?) {
        searchBookFlow.value = bookUrdu
    }

    fun updateSearchCategoryFilter(category: KalamCategory?) {
        searchCategoryFlow.value = category
    }

    fun updateUrduBookFilter(bookUrdu: String?) {
        urduBookFlow.value = bookUrdu
    }

    fun updatePersianBookFilter(bookUrdu: String?) {
        persianBookFlow.value = bookUrdu
    }

    fun updateUrduCategoryFilter(category: KalamCategory?) {
        urduCategoryFlow.value = category
    }

    fun updatePersianCategoryFilter(category: KalamCategory?) {
        persianCategoryFlow.value = category
    }

    fun toggleFavoriteVerse(verse: Verse) {
        val isSaved = uiState.value.favoriteVerseIds.contains(verse.id)
        viewModelScope.launch {
            repository.toggleFavoriteVerse(verse, isSaved)
        }
    }

    fun savePersonalNote(verse: Verse, note: String) {
        viewModelScope.launch {
            repository.savePersonalNoteForVerse(verse, note)
        }
    }

    fun updateVerseNote(verseId: String, note: String) {
        viewModelScope.launch {
            repository.updateVerseNote(verseId, note)
        }
    }

    fun removeFavoriteVerse(verseId: String) {
        viewModelScope.launch {
            repository.removeFavoriteVerse(verseId)
        }
    }

    fun toggleFavoritePoem(poemId: String) {
        val isSaved = uiState.value.favoritePoemIds.contains(poemId)
        viewModelScope.launch {
            repository.toggleFavoritePoem(poemId, isSaved)
        }
    }

    fun createByaazCollection(nameUrdu: String) {
        viewModelScope.launch {
            repository.createByaazCollection(nameUrdu)
        }
    }

    fun deleteByaazCollection(collectionId: Long) {
        viewModelScope.launch {
            repository.deleteByaazCollection(collectionId)
        }
    }

    fun addVerseToByaaz(collectionId: Long, verse: Verse) {
        viewModelScope.launch {
            repository.addVerseToByaaz(collectionId, verse.id, verse.poemId)
        }
    }

    fun removeVerseFromByaaz(collectionId: Long, verse: Verse) {
        viewModelScope.launch {
            repository.removeVerseFromByaaz(collectionId, verse.id)
        }
    }

    fun saveCorrectionDraft(payload: CorrectionPayload) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveCorrectionDraft(payload)
        }
    }

    // Phase 4: Memorization (Hifz-e-Sher)
    fun getStarterMemorizationCouplets(): List<Pair<Verse, Poem>> {
        val preferredPoemIds = listOf(
            "urdu_001_001", "urdu_001_039", "urdu_001_106",
            "urdu_002_001", "urdu_002_119", "urdu_002_137",
            "urdu_003_001", "persian_asrar_khodi_001"
        )
        val picked = preferredPoemIds.mapNotNull { pid ->
            repository.getPoemById(pid)?.let { poem ->
                poem.verses.firstOrNull()?.let { v -> v to poem }
            }
        }
        return if (picked.isNotEmpty()) picked else listOf(repository.getRandomUrduCouplet())
    }

    fun addVerseToMemory(verse: Verse, poemId: String = verse.poemId) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = learningDao.getMemoryProgress(verse.id)
            if (existing == null) {
                learningDao.upsertMemoryProgress(
                    MemoryProgressEntity(
                        verseId = verse.id,
                        poemId = poemId,
                        repetitions = 0,
                        intervalDays = 0,
                        easeFactor = 2.5f,
                        dueEpochDay = Sm2Scheduler.currentEpochDay(),
                        lastStage = 1,
                        totalReviews = 0,
                        lastReviewedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun rateMemoryCouplet(verse: Verse, poem: Poem, stageLevel: Int, quality: Sm2Quality) {
        viewModelScope.launch(Dispatchers.IO) {
            val today = Sm2Scheduler.currentEpochDay()
            val existing = learningDao.getMemoryProgress(verse.id)
            val currentState = if (existing != null) {
                Sm2State(
                    repetitions = existing.repetitions,
                    intervalDays = existing.intervalDays,
                    easeFactor = existing.easeFactor,
                    dueEpochDay = existing.dueEpochDay
                )
            } else {
                Sm2State()
            }
            val next = Sm2Scheduler.scheduleNext(currentState, quality, today)
            learningDao.upsertMemoryProgress(
                MemoryProgressEntity(
                    verseId = verse.id,
                    poemId = poem.id,
                    repetitions = next.repetitions,
                    intervalDays = next.intervalDays,
                    easeFactor = next.easeFactor,
                    dueEpochDay = next.dueEpochDay,
                    lastStage = stageLevel.coerceIn(1, 5),
                    totalReviews = (existing?.totalReviews ?: 0) + 1,
                    lastReviewedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun removeVerseFromMemory(verseId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            learningDao.deleteMemoryProgress(verseId)
        }
    }

    // Phase 4: Saved Lughat Flashcards
    fun saveWordToFlashcards(entry: LughatEntry) {
        val meanings = entry.dictionaryRecords.firstOrNull()?.meaningsUrdu?.ifEmpty { entry.meaningsUrdu }
            ?: entry.meaningsUrdu
        if (meanings.isEmpty()) return
        val headword = entry.dictionaryRecords.firstOrNull()?.headword?.ifBlank { entry.word } ?: entry.word
        val normalized = UrduTextNormalizer.normalize(headword).ifBlank { headword.trim() }
        val origin = entry.dictionaryRecords.firstOrNull()?.origin?.ifBlank { entry.origin } ?: entry.origin
        val dictLabel = entry.dictionaryRecords.firstOrNull()?.dictLabel ?: "بنیادی فرہنگ"
        val meaningsJson = JSONArray().apply { meanings.forEach { put(it) } }.toString()

        viewModelScope.launch(Dispatchers.IO) {
            val existing = learningDao.getSavedWord(normalized)
            learningDao.upsertSavedWord(
                SavedWordEntity(
                    normalizedKey = normalized,
                    headword = headword,
                    meaningsJson = meaningsJson,
                    origin = origin,
                    dictLabel = dictLabel,
                    repetitions = existing?.repetitions ?: 0,
                    intervalDays = existing?.intervalDays ?: 0,
                    easeFactor = existing?.easeFactor ?: 2.5f,
                    dueEpochDay = existing?.dueEpochDay ?: Sm2Scheduler.currentEpochDay(),
                    savedAt = existing?.savedAt ?: System.currentTimeMillis()
                )
            )
        }
    }

    fun rateSavedWord(entity: SavedWordEntity, quality: Sm2Quality) {
        viewModelScope.launch(Dispatchers.IO) {
            val today = Sm2Scheduler.currentEpochDay()
            val next = Sm2Scheduler.scheduleNext(
                current = Sm2State(
                    repetitions = entity.repetitions,
                    intervalDays = entity.intervalDays,
                    easeFactor = entity.easeFactor,
                    dueEpochDay = entity.dueEpochDay
                ),
                quality = quality,
                todayEpochDay = today
            )
            learningDao.upsertSavedWord(
                entity.copy(
                    repetitions = next.repetitions,
                    intervalDays = next.intervalDays,
                    easeFactor = next.easeFactor,
                    dueEpochDay = next.dueEpochDay
                )
            )
        }
    }

    fun deleteSavedWord(normalizedKey: String) {
        viewModelScope.launch(Dispatchers.IO) {
            learningDao.deleteSavedWord(normalizedKey)
        }
    }

    fun addStarterWordsToFlashcards() {
        val starterWords = listOf("خودی", "شاہین", "عشق", "مردِ مومن", "قلندر", "لا الہ", "درویش")
        viewModelScope.launch(Dispatchers.IO) {
            for (word in starterWords) {
                val entry = repository.lookupWord(word, null, KalamLanguage.URDU)
                if (entry.isFound && entry.meaningsUrdu.isNotEmpty()) {
                    saveWordToFlashcards(entry)
                }
            }
        }
    }

    // Phase 4: Guided Learning Paths
    fun toggleCourseLesson(courseId: String, lessonId: String, completed: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (completed) {
                learningDao.upsertCourseProgress(
                    CourseProgressEntity(
                        courseId = courseId,
                        lessonId = lessonId,
                        completedAt = System.currentTimeMillis()
                    )
                )
            } else {
                learningDao.deleteCourseProgress(courseId, lessonId)
            }
        }
    }

    // Phase 5: 13-Game Games Hub
    fun startGame(mode: GameModeId) {
        viewModelScope.launch(Dispatchers.IO) {
            if (reviewedProsodyFlow.value.isEmpty()) {
                reviewedProsodyFlow.value = GameEngine.getReviewedProsodyEntries(appContext)
            }
            if (lughatQuizPoolFlow.value.isEmpty()) {
                lughatQuizPoolFlow.value = repository.lughatRepository.getQuizItems(100)
            }
            val questions = GameEngine.buildQuestions(
                mode = mode,
                poems = repository.allPoems,
                concepts = repository.conceptsLexicon,
                lughatQuizPool = lughatQuizPoolFlow.value,
                reviewedProsody = reviewedProsodyFlow.value
            )
            val firstTimeTutorial = shownTutorialModes.add(mode)
            activeGameRoundFlow.value = ActiveGameRoundState(
                mode = mode,
                questions = questions,
                showTutorial = firstTimeTutorial
            )
        }
    }

    fun selectGameOption(optionIndex: Int) {
        val current = activeGameRoundFlow.value ?: return
        if (current.isFinished || current.isPaused || current.selectedOptionIndex != null) return
        val q = current.questions.getOrNull(current.currentIndex) ?: return
        val isCorrect = optionIndex == q.correctIndex
        val nextStreak = if (isCorrect) current.currentStreak + 1 else 0
        val bestStreak = maxOf(current.bestRunStreak, nextStreak)
        activeGameRoundFlow.value = current.copy(
            selectedOptionIndex = optionIndex,
            score = if (isCorrect) current.score + 1 else current.score,
            currentStreak = nextStreak,
            bestRunStreak = bestStreak
        )
    }

    fun nextGameQuestion() {
        val current = activeGameRoundFlow.value ?: return
        val q = current.questions.getOrNull(current.currentIndex)
        val suddenDeathFailed = current.mode == GameModeId.SUDDEN_DEATH &&
            q != null &&
            current.selectedOptionIndex != null &&
            current.selectedOptionIndex != q.correctIndex
        if (suddenDeathFailed || current.currentIndex >= current.questions.lastIndex) {
            finalizeGameRound(current)
        } else {
            activeGameRoundFlow.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOptionIndex = null
            )
        }
    }

    fun toggleGamePause() {
        val current = activeGameRoundFlow.value ?: return
        if (!current.isFinished) {
            activeGameRoundFlow.value = current.copy(isPaused = !current.isPaused)
        }
    }

    fun dismissGameTutorial() {
        val current = activeGameRoundFlow.value ?: return
        activeGameRoundFlow.value = current.copy(showTutorial = false)
    }

    fun showGameTutorial() {
        val current = activeGameRoundFlow.value ?: return
        activeGameRoundFlow.value = current.copy(showTutorial = true)
    }

    fun tickGameTimer() {
        val current = activeGameRoundFlow.value ?: return
        if (current.mode.timeLimitSeconds <= 0 || current.isPaused || current.isFinished || current.showTutorial) {
            return
        }
        val nextRemaining = current.remainingSeconds - 1
        if (nextRemaining <= 0) {
            finalizeGameRound(current.copy(remainingSeconds = 0))
        } else {
            activeGameRoundFlow.value = current.copy(remainingSeconds = nextRemaining)
        }
    }

    fun quitGameRound() {
        activeGameRoundFlow.value = null
    }

    private fun finalizeGameRound(round: ActiveGameRoundState) {
        val earnedXp = round.score * round.mode.xpPerCorrect +
            if (round.score == round.questions.size && round.questions.isNotEmpty()) 20 else 0
        val elapsedSec = ((System.currentTimeMillis() - round.startedAtMs) / 1000L).toInt().coerceAtLeast(1)
        val todayDay = Sm2Scheduler.currentEpochDay()
        val isDaily = round.mode == GameModeId.DAILY_CHALLENGE

        viewModelScope.launch(Dispatchers.IO) {
            val prevStats = gameDao.getGlobalStats() ?: GameStatEntity()
            val newTotalXp = prevStats.totalXp + earnedXp
            val newGamesPlayed = prevStats.gamesPlayed + 1
            val newBestStreak = maxOf(prevStats.bestStreak, round.bestRunStreak)
            val newDailyDay = if (isDaily) todayDay else prevStats.dailyCompletedDay

            gameDao.insertSession(
                GameSessionEntity(
                    gameModeId = round.mode.id,
                    score = round.score,
                    totalQuestions = round.questions.size,
                    xpEarned = earnedXp,
                    durationSeconds = elapsedSec,
                    isDailyChallenge = isDaily
                )
            )
            gameDao.upsertGlobalStats(
                prevStats.copy(
                    totalXp = newTotalXp,
                    gamesPlayed = newGamesPlayed,
                    bestStreak = newBestStreak,
                    dailyCompletedDay = newDailyDay,
                    lastPlayedAt = System.currentTimeMillis()
                )
            )

            val existingBadgeIds = uiState.value.unlockedBadges.map { it.badgeId }.toSet()
            val evaluated = GameEngine.evaluateUnlockedBadges(
                totalXp = newTotalXp,
                gamesPlayed = newGamesPlayed,
                bestStreak = newBestStreak,
                modeId = round.mode.id,
                score = round.score,
                totalQuestions = round.questions.size,
                isDailyCompleted = newDailyDay == todayDay
            )
            val newlyUnlocked = evaluated.filter { it.badgeId !in existingBadgeIds }
            newlyUnlocked.forEach { gameDao.insertBadge(it) }

            activeGameRoundFlow.value = round.copy(
                isFinished = true,
                xpEarned = earnedXp,
                newlyUnlockedBadges = newlyUnlocked
            )
        }
    }
}
