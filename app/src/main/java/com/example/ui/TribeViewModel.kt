package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Tribe
import com.example.data.TribeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TribeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TribeRepository

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = TribeRepository(database.tribeDao())
    }

    val allTribes = repository.allTribes
    val bookmarkedTribes = repository.bookmarkedTribes

    // Filters
    val searchQuery = MutableStateFlow("")
    val selectedRegion = MutableStateFlow("الكل") // "الكل", "الشمال", "الشرق", "الغرب", "الوسط", "جبال النوبة"
    val showOnlyBookmarks = MutableStateFlow(false)

    // Filtered Tribes
    val tribesState: StateFlow<List<Tribe>> = combine(
        allTribes,
        searchQuery,
        selectedRegion,
        showOnlyBookmarks
    ) { tribes, query, region, onlyBookmarks ->
        tribes.filter { tribe ->
            val matchesSearch = tribe.nameAr.contains(query, ignoreCase = true) ||
                    tribe.nameEn.contains(query, ignoreCase = true) ||
                    tribe.regionAr.contains(query, ignoreCase = true) ||
                    tribe.regionEn.contains(query, ignoreCase = true)
            
            val matchesRegion = region == "الكل" || 
                    tribe.regionAr.contains(region) || 
                    (region == "جبال النوبة" && tribe.id == "nuba")

            val matchesBookmark = !onlyBookmarks || tribe.isBookmarked

            matchesSearch && matchesRegion && matchesBookmark
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Selected Tribe for details
    val selectedTribeId = MutableStateFlow<String?>(null)
    val selectedTribe: StateFlow<Tribe?> = combine(allTribes, selectedTribeId) { tribes, id ->
        tribes.find { it.id == id }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Navigation state
    val currentTab = MutableStateFlow("explore") // "explore", "quiz", "culture", "bookmarks"

    // Toggle bookmark
    fun toggleBookmark(tribe: Tribe) {
        viewModelScope.launch {
            repository.updateTribe(tribe.copy(isBookmarked = !tribe.isBookmarked))
        }
    }

    // Save user notes
    fun saveUserNotes(tribe: Tribe, notes: String) {
        viewModelScope.launch {
            repository.updateTribe(tribe.copy(userNotes = notes))
        }
    }

    // Quiz State
    val quizQuestions = listOf(
        QuizQuestion(
            text = "ما هي القبيلة السودانية العريقة التي تشتهر برياضة المصارعة كأحد أهم تقاليدها السنوية؟",
            options = listOf("الجعليون", "النوبة (جبال النوبة)", "البجا", "الرشايدة"),
            correctAnswerIndex = 1,
            explanation = "تعتبر المصارعة النوبية من أقدم الرياضات التقليدية بجنوب كردفان، وتجذب آلاف المشاهدين للاحتفال بالقوة البدنية والتماسك المجتمعي."
        ),
        QuizQuestion(
            text = "ما هي القهوة التقليدية الشهيرة في شرق السودان والتي تصاحبها طقوس ومراسم اجتماعية وتقديم خاص؟",
            options = listOf("الجبنة", "القشر", "الشاي بالنعناع", "الكركديه البارد"),
            correctAnswerIndex = 0,
            explanation = "تعتبر قهوة 'الجبنة' بطقوسها ومبخرها وتقديمها رمزاً عريقاً للضيافة والكرم عند مجتمعات البجا والشرق عموماً."
        ),
        QuizQuestion(
            text = "رقصة 'المردوم' السريعة التي تعتمد على نقرات الأرجل القوية والإيقاع الحماسي هي تراث مميز لأي من المجموعات التالية؟",
            options = listOf("النوبيين في الشمال", "البقارة في كردفان ودارفور", "الرشايدة في الشرق", "الفور في جبل مرة"),
            correctAnswerIndex = 1,
            explanation = "المردوم هو فن وإيقاع سريع يخص قبائل البقارة الرعوية، ويعتمد على ضربات الأرجل المنتظمة للتعبير عن الفروسية والنشاط."
        ),
        QuizQuestion(
            text = "من هو سلطان سلطنة دارفور الإسلامية الشهير الذي اشتُهر بحفر آبار في المدينة المنورة وكسوة الكعبة المشرفة سنوياً؟",
            options = listOf("السلطان علي دينار", "السلطان تيراب", "السلطان عجبنا", "الأمير عثمان دقنة"),
            correctAnswerIndex = 0,
            explanation = "السلطان علي دينار هو آخر سلاطين دارفور، واشتهر بورعه وكرمه وحفره لآبار ميقات المدينة المنورة (أبيار علي) وإرساله المحمل السنوي لكسوة الكعبة."
        ),
        QuizQuestion(
            text = "أي المجموعات السودانية تشتهر بيوتها التقليدية المبنية من الطين بنقوش ورسومات زاهية ملونة تزين الأبواب والواجهات؟",
            options = listOf("الرشايدة البدو", "النوبيون في الشمال (المحس والدناقلة)", "الجعليين على ضفاف النيل", "البجا في التلال"),
            correctAnswerIndex = 1,
            explanation = "يشتهر النوبيون في شمال السودان بفن عمارة الطين، حيث يحرصون على تزيين وتلوين واجهات بيوتهم ببهجة ودقة هندسية فريدة."
        )
    )

    val currentQuestionIndex = MutableStateFlow(0)
    val selectedAnswerIndex = MutableStateFlow<Int?>(null)
    val showExplanation = MutableStateFlow(false)
    val quizScore = MutableStateFlow(0)
    val quizFinished = MutableStateFlow(false)

    fun selectAnswer(answerIndex: Int) {
        if (selectedAnswerIndex.value != null) return // Already answered
        selectedAnswerIndex.value = answerIndex
        showExplanation.value = true
        if (answerIndex == quizQuestions[currentQuestionIndex.value].correctAnswerIndex) {
            quizScore.value += 1
        }
    }

    fun nextQuestion() {
        showExplanation.value = false
        selectedAnswerIndex.value = null
        if (currentQuestionIndex.value < quizQuestions.size - 1) {
            currentQuestionIndex.value += 1
        } else {
            quizFinished.value = true
        }
    }

    fun restartQuiz() {
        currentQuestionIndex.value = 0
        selectedAnswerIndex.value = null
        showExplanation.value = false
        quizScore.value = 0
        quizFinished.value = false
    }
}

data class QuizQuestion(
    val text: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)
