package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Tribe
import com.example.ui.TribeViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Force Right-to-Left (RTL) layout direction for Arabic localized look and feel
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        SudanTribesApp()
                    }
                }
            }
        }
    }
}

@Composable
fun SudanTribesApp(viewModel: TribeViewModel = viewModel()) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val selectedTribe by viewModel.selectedTribe.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (selectedTribe == null) {
                SudanBottomBar(
                    currentTab = currentTab,
                    onTabSelected = { viewModel.currentTab.value = it }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen switching based on the active tab
            when (currentTab) {
                "explore" -> ExploreScreen(viewModel)
                "bookmarks" -> BookmarksScreen(viewModel)
                "culture" -> CultureShowcaseScreen()
                "quiz" -> QuizScreen(viewModel)
            }

            // Slide-in Tribe detail view overlay
            AnimatedVisibility(
                visible = selectedTribe != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
            ) {
                selectedTribe?.let { tribe ->
                    TribeDetailScreen(
                        tribe = tribe,
                        onClose = { viewModel.selectedTribeId.value = null },
                        onToggleBookmark = { viewModel.toggleBookmark(tribe) },
                        onSaveNote = { notes -> viewModel.saveUserNotes(tribe, notes) }
                    )
                }
            }
        }
    }
}

@Composable
fun SudanBottomBar(currentTab: String, onTabSelected: (String) -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NavigationBarItem(
            selected = currentTab == "explore",
            onClick = { onTabSelected("explore") },
            icon = {
                Icon(
                    imageVector = if (currentTab == "explore") Icons.Filled.Explore else Icons.Outlined.Explore,
                    contentDescription = "القبائل"
                )
            },
            label = { Text("القبائل", fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_explore")
        )

        NavigationBarItem(
            selected = currentTab == "bookmarks",
            onClick = { onTabSelected("bookmarks") },
            icon = {
                Icon(
                    imageVector = if (currentTab == "bookmarks") Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "المحفوظات"
                )
            },
            label = { Text("المحفوظات", fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_bookmarks")
        )

        NavigationBarItem(
            selected = currentTab == "culture",
            onClick = { onTabSelected("culture") },
            icon = {
                Icon(
                    imageVector = if (currentTab == "culture") Icons.Filled.AccountBalance else Icons.Outlined.AccountBalance,
                    contentDescription = "التراث"
                )
            },
            label = { Text("التراث", fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_culture")
        )

        NavigationBarItem(
            selected = currentTab == "quiz",
            onClick = { onTabSelected("quiz") },
            icon = {
                Icon(
                    imageVector = if (currentTab == "quiz") Icons.Filled.Quiz else Icons.Outlined.Quiz,
                    contentDescription = "الاختبار"
                )
            },
            label = { Text("الاختبار", fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_quiz")
        )
    }
}

@Composable
fun ExploreScreen(viewModel: TribeViewModel) {
    val tribes by viewModel.tribesState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedRegion by viewModel.selectedRegion.collectAsStateWithLifecycle()

    val regions = listOf("الكل", "الشمال", "الشرق", "الغرب", "الوسط", "جبال النوبة")

    Column(modifier = Modifier.fillMaxSize()) {
        // Sand Dune Art Canvas Banner
        SudanArtHeader()

        // Filters Container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input"),
                placeholder = { Text("ابحث عن اسم القبيلة، المنطقة، أو الموطن...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "مسح")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background
                )
            )

            // Horizontal Region Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                regions.forEach { region ->
                    val isSelected = selectedRegion == region
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectedRegion.value = region },
                        label = { Text(region, fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            labelColor = MaterialTheme.colorScheme.primary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("region_chip_$region")
                    )
                }
            }
        }

        // Tribes List / Grid
        if (tribes.isEmpty()) {
            EmptyStateView(
                title = "لم نجد أي نتائج",
                subtitle = "جرب تغيير كلمات البحث أو تصفح منطقة أخرى لاستكشاف التراث السوداني.",
                icon = Icons.Outlined.SearchOff
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tribes) { tribe ->
                    TribeRowCard(
                        tribe = tribe,
                        onClick = { viewModel.selectedTribeId.value = tribe.id },
                        onBookmarkClick = { viewModel.toggleBookmark(tribe) }
                    )
                }
            }
        }
    }
}

@Composable
fun BookmarksScreen(viewModel: TribeViewModel) {
    val bookmarkedTribes by viewModel.bookmarkedTribes.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(modifier = Modifier.fillMaxSize()) {
        // Styled Static Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(vertical = 32.dp, horizontal = 16.dp)
        ) {
            Column {
                Text(
                    text = "المحفوظات المعرفية",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "قبائلك المفضلة وملاحظاتك التراثية المدونة محلياً",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        if (bookmarkedTribes.isEmpty()) {
            EmptyStateView(
                title = "مجلد المحفوظات فارغ",
                subtitle = "احفظ القبائل التي تود العودة إليها وإضافة ملاحظات وتوثيقات عائلية خاصة بها بالضغط على أيقونة القلب.",
                icon = Icons.Outlined.FavoriteBorder
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bookmarkedTribes) { tribe ->
                    TribeRowCard(
                        tribe = tribe,
                        onClick = { viewModel.selectedTribeId.value = tribe.id },
                        onBookmarkClick = { viewModel.toggleBookmark(tribe) }
                    )
                }
            }
        }
    }
}

@Composable
fun TribeRowCard(tribe: Tribe, onClick: () -> Unit, onBookmarkClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("tribe_card_${tribe.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular Avatar Letter representing the Tribe
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tribe.nameAr.first().toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text Content
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tribe.nameAr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    // Region tag
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = tribe.regionAr,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = tribe.lifestyleAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = tribe.historyAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Bookmark Toggle Icon Button
            IconButton(
                onClick = { onBookmarkClick() },
                modifier = Modifier.testTag("bookmark_btn_${tribe.id}")
            ) {
                Icon(
                    imageVector = if (tribe.isBookmarked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "حفظ",
                    tint = if (tribe.isBookmarked) Color.Red else Color.Gray
                )
            }
        }
    }
}

@Composable
fun CultureShowcaseScreen() {
    val culturalPillars = listOf(
        CulturalPillar(
            title = "كرم الضيافة وطقوس (الجبنة)",
            desc = "تعتبر قهوة 'الجبنة' السودانية رمزاً عريقاً للتواصل والترابط المجتمعي في شتى بقاع السودان وخصوصاً في الشرق. تُحضر القهوة على موقد الجمر في إناء فخاري خاص (الجبنة)، وتصاحب عملية التحميص والتقديم روائح اللبان والبخور الذكية، وتُقدم للضيوف تعبيراً عن الترحاب والتقدير والاحترام.",
            icon = Icons.Outlined.Coffee,
            color = Color(0xFFD97706)
        ),
        CulturalPillar(
            title = "مراسم (الجرتق) وتراث الأعراس",
            desc = "الجرتق هو طقس سوداني قديم وضارب في عمق التاريخ يمارس في ليلة الزفاف لمباركة العروسين وحمايتهما. يرتدي العروسان الحرير الأحمر والذهب التقليدي (الهلال والفركة)، ويجلسان على سرير مغطى بالقطيفة الحمراء، وتتخلل المراسم رش الحليب كرمز للسلام والنقاء والخير والبركة في حياتهما الجديدة.",
            icon = Icons.Outlined.Celebration,
            color = Color(0xFF8D3B25)
        ),
        CulturalPillar(
            title = "إيقاع (الدلوكة) وفن (العرضة)",
            desc = "تعتبر 'الدلوكة' الآلة الإيقاعية الجلدية الأبرز في التراث السوداني، وتصاحب الأغاني الحماسية التي تمدح الفروسية والشجاعة والشهامة. وفي الغرب يشتهر إيقاع 'المردوم' السريع، بينما يمارس الرجال رقصة 'العرضة' التقليدية بالسيف والقفزات المتناسقة للتعبير عن القوة والجلد والفخر والهيبة.",
            icon = Icons.Outlined.MusicNote,
            color = Color(0xFFF59E0B)
        ),
        CulturalPillar(
            title = "شهامة ومساندة (النفير)",
            desc = "النفير هو منظومة تكافل اجتماعي سودانية عفوية رائعة، حيث يتنادى أهل القرية أو الحي لمساعدة فرد أو عائلة في حصاد المحاصيل، أو بناء منزل انهار جراء الأمطار، أو إنجاز عمل عام. يُعبر النفير عن التلاحم الوطني الخالص ونبذ الأنانية وتجذر حب الخير والمساعدة في الهوية السودانية.",
            icon = Icons.Outlined.People,
            color = Color(0xFF4A1407)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(vertical = 32.dp, horizontal = 16.dp)
        ) {
            Column {
                Text(
                    text = "أعمدة التراث السوداني",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "مظاهر اجتماعية وعادات عريقة تجمع وجدان الشعب السوداني",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            culturalPillars.forEach { pillar ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(pillar.color.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = pillar.icon,
                                    contentDescription = pillar.title,
                                    tint = pillar.color
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = pillar.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = pillar.color
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = pillar.desc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}

data class CulturalPillar(
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun QuizScreen(viewModel: TribeViewModel) {
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsStateWithLifecycle()
    val selectedAnswerIndex by viewModel.selectedAnswerIndex.collectAsStateWithLifecycle()
    val showExplanation by viewModel.showExplanation.collectAsStateWithLifecycle()
    val quizScore by viewModel.quizScore.collectAsStateWithLifecycle()
    val quizFinished by viewModel.quizFinished.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(vertical = 32.dp, horizontal = 16.dp)
        ) {
            Column {
                Text(
                    text = "اختبار التراث والثقافة",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "اختبر معلوماتك التاريخية والاجتماعية حول قبائل السودان العريقة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!quizFinished) {
                val currentQuestion = viewModel.quizQuestions[currentQuestionIndex]

                // Progress Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "السؤال ${currentQuestionIndex + 1} من ${viewModel.quizQuestions.size}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "النقاط: $quizScore",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Question Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = currentQuestion.text,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Answers List
                        currentQuestion.options.forEachIndexed { idx, option ->
                            val isSelected = selectedAnswerIndex == idx
                            val isCorrect = idx == currentQuestion.correctAnswerIndex
                            
                            val optionBgColor = when {
                                selectedAnswerIndex == null -> MaterialTheme.colorScheme.surface
                                isSelected && isCorrect -> Color(0xFFE8F5E9)
                                isSelected && !isCorrect -> Color(0xFFFFEBEE)
                                isCorrect -> Color(0xFFE8F5E9) // Show correct even if user picked wrong
                                else -> MaterialTheme.colorScheme.surface
                            }

                            val optionBorderColor = when {
                                selectedAnswerIndex == null -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                isSelected && isCorrect -> Color(0xFF2E7D32)
                                isSelected && !isCorrect -> Color(0xFFC62828)
                                isCorrect -> Color(0xFF2E7D32)
                                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(optionBgColor)
                                    .border(1.dp, optionBorderColor, RoundedCornerShape(12.dp))
                                    .clickable(enabled = selectedAnswerIndex == null) {
                                        viewModel.selectAnswer(idx)
                                    }
                                    .padding(16.dp)
                                    .testTag("quiz_option_$idx"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                
                                if (selectedAnswerIndex != null) {
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Filled.CheckCircle else if (isSelected) Icons.Filled.Error else Icons.Filled.Circle,
                                        contentDescription = null,
                                        tint = if (isCorrect) Color(0xFF2E7D32) else if (isSelected) Color(0xFFC62828) else Color.LightGray
                                    )
                                }
                            }
                        }

                        // Explanation Card (Visible after answering)
                        AnimatedVisibility(visible = showExplanation) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f))
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "معلومة تراثية:",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentQuestion.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        // Next Button
                        if (selectedAnswerIndex != null) {
                            Button(
                                onClick = { viewModel.nextQuestion() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 20.dp)
                                    .height(48.dp)
                                    .testTag("next_question_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (currentQuestionIndex < viewModel.quizQuestions.size - 1) "السؤال التالي" else "إنهاء الاختبار وعرض النتيجة",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            } else {
                // Quiz Results Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MilitaryTech,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(80.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val pct = (quizScore.toFloat() / viewModel.quizQuestions.size) * 100
                        val msg = when {
                            pct == 100f -> "ما شاء الله! إجابات مثالية! أنت خبير حقيقي بالتراث السوداني الشامخ وبطل الهوية!"
                            pct >= 60f -> "أداء متميز ورائع للغاية! لديك أساس معرفي قوي بتنوع بلادنا وثقافاتها!"
                            else -> "بداية جيدة ومحاولة موفقة! استمر في تصفح دليل القبائل والتعلم عن ماضينا المجيد!"
                        }

                        Text(
                            text = "اكتمل الاختبار بنجاح!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "لقد حصلت على: $quizScore من ${viewModel.quizQuestions.size} إجابات صحيحة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = msg,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.restartQuiz() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("restart_quiz_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("أعد الاختبار من جديد", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TribeDetailScreen(
    tribe: Tribe,
    onClose: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSaveNote: (String) -> Unit
) {
    var notesText by remember(tribe.id) { mutableStateOf(tribe.userNotes) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Detail Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                        )
                    )
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Back Button
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                }

                Text(
                    text = "تفاصيل القبيلة",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                // Bookmark
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (tribe.isBookmarked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "مفضلة",
                        tint = if (tribe.isBookmarked) Color.Red else Color.White
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Main Card (Title + Badges)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = tribe.nameAr,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = tribe.nameEn,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BadgeItem(label = "المنطقة: ${tribe.regionAr}", color = MaterialTheme.colorScheme.primary)
                        BadgeItem(label = "نمط الحياة: ${tribe.lifestyleAr}", color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            // Info Blocks
            DetailInfoBlock(
                title = "التاريخ والنشأة",
                desc = tribe.historyAr,
                englishDesc = tribe.historyEn,
                icon = Icons.Default.History
            )

            DetailInfoBlock(
                title = "الانتشار والتوزيع الجغرافي",
                desc = tribe.locationsAr,
                englishDesc = tribe.locationsEn,
                icon = Icons.Default.Place
            )

            DetailInfoBlock(
                title = "العادات والتقاليد الفريدة",
                desc = tribe.traditionsAr,
                englishDesc = tribe.traditionsEn,
                icon = Icons.Default.WorkspacePremium
            )

            DetailInfoBlock(
                title = "اللغات واللهجات المحلية",
                desc = tribe.languagesAr,
                englishDesc = tribe.languagesEn,
                icon = Icons.Default.Translate
            )

            // User Journal / Notes Section (Room Backed)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "مفكرة التراث الشخصية",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "دَوِّن معلومات إضافية، عادات عائلتك الخاصة، أو تاريخاً فريداً تود حفظه لهذه القبيلة محلياً:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .testTag("notes_text_field"),
                        placeholder = { Text("اكتب تدوينك هنا...", fontSize = 14.sp) },
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            onSaveNote(notesText)
                            Toast.makeText(context, "تم حفظ ملاحظاتك التراثية بنجاح!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("save_note_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("حفظ التدوين", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailInfoBlock(title: String, desc: String, englishDesc: String, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Arabic Description (Dominant)
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )

            if (englishDesc.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(8.dp))
                
                // English Description (RTL layout wrapper keeps text aligned elegantly)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = englishDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        lineHeight = 18.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun BadgeItem(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun EmptyStateView(title: String, subtitle: String, icon: ImageVector) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            lineHeight = 20.sp
        )
    }
}

@Composable
fun SudanArtHeader(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Glowing desert sun
            drawCircle(
                color = Color(0xFFFBBF24).copy(alpha = 0.15f),
                radius = 160.dp.toPx(),
                center = Offset(width * 0.15f, height * 0.2f)
            )
            drawCircle(
                color = Color(0xFFFBBF24).copy(alpha = 0.3f),
                radius = 80.dp.toPx(),
                center = Offset(width * 0.15f, height * 0.2f)
            )

            // Sand dunes
            val dune1Path = Path().apply {
                moveTo(0f, height)
                cubicTo(
                    width * 0.25f, height * 0.75f,
                    width * 0.5f, height * 1.1f,
                    width, height * 0.85f
                )
                lineTo(width, height)
                close()
            }
            drawPath(
                path = dune1Path,
                color = Color(0xFF9E3D24).copy(alpha = 0.5f)
            )

            val dune2Path = Path().apply {
                moveTo(0f, height)
                cubicTo(
                    width * 0.35f, height * 0.9f,
                    width * 0.7f, height * 0.65f,
                    width, height * 0.95f
                )
                lineTo(width, height)
                close()
            }
            drawPath(
                path = dune2Path,
                color = Color(0xFF702816).copy(alpha = 0.7f)
            )

            // Stylized Meroe Pyramids
            val py1Path = Path().apply {
                moveTo(width * 0.65f, height * 0.8f)
                lineTo(width * 0.75f, height * 0.45f)
                lineTo(width * 0.85f, height * 0.8f)
                close()
            }
            drawPath(
                path = py1Path,
                color = Color(0xFFFCD34D).copy(alpha = 0.5f)
            )

            val py2Path = Path().apply {
                moveTo(width * 0.77f, height * 0.83f)
                lineTo(width * 0.85f, height * 0.53f)
                lineTo(width * 0.93f, height * 0.83f)
                close()
            }
            drawPath(
                path = py2Path,
                color = Color(0xFFFBBF24).copy(alpha = 0.35f)
            )
        }

        // Overlay Title and subtitle
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text(
                text = "قبائل السودان وثقافاتها",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Text(
                text = "دليل معرفي تفاعلي للتراث والهوية السودانية الأصيلة",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.85f)
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
