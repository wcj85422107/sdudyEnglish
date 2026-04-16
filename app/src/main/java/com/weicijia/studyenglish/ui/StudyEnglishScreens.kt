@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.weicijia.studyenglish.ui

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.weicijia.studyenglish.data.CourseStatus
import com.weicijia.studyenglish.data.CourseSummary
import com.weicijia.studyenglish.data.LearningState
import com.weicijia.studyenglish.data.VocabItemEntity
import com.weicijia.studyenglish.data.WordOverview
import com.weicijia.studyenglish.dictionary.PronunciationVariant
import java.util.Locale

private val HeroIndigo = Color(0xFF5B5CE2)
private val HeroOrange = Color(0xFFFF8A52)
private val Mist = Color(0xFFF6F7FB)
private val Slate = Color(0xFF171B2C)
private val SoftSlate = Color(0xFF697086)
private val ReviewBackground = Color(0xFF111422)
private val ReviewCard = Color(0xFF1A2032)

@Composable
fun StudyEnglishApp(
    navController: NavHostController,
    viewModel: StudyEnglishViewModel
) {
    val courses by viewModel.courseSummaries().collectAsStateWithLifecycle(initialValue = emptyList())
    val allReviewItems by viewModel.allReviewItems().collectAsStateWithLifecycle(initialValue = emptyList())
    val allWords by viewModel.allAcceptedWordOverviews().collectAsStateWithLifecycle(initialValue = emptyList())
    val context = LocalContext.current
    var showImportDeepSeekDialog by remember { mutableStateOf(false) }
    var importDeepSeekApiKey by remember { mutableStateOf(viewModel.deepSeekApiKey()) }
    val picker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        viewModel.importDocument(context.contentResolver, uri) { courseId ->
            navController.navigate("cleanup/$courseId")
        }
    }

    if (showImportDeepSeekDialog) {
        AlertDialog(
            onDismissRequest = { showImportDeepSeekDialog = false },
            title = { Text("先配置 DeepSeek") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("导入时会先把文档内容交给 DeepSeek 生成词条。", color = SoftSlate)
                    OutlinedTextField(
                        value = importDeepSeekApiKey,
                        onValueChange = { importDeepSeekApiKey = it },
                        label = { Text("DeepSeek API key") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.saveDeepSeekApiKey(importDeepSeekApiKey)
                        showImportDeepSeekDialog = false
                        picker.launch(
                            arrayOf(
                                "application/pdf",
                                "application/msword",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                            )
                        )
                    }
                ) {
                    Text("保存并导入")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDeepSeekDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    HomeScreen(
        courses = courses.filter { it.status == CourseStatus.Active },
        reviewCount = allReviewItems.size,
        wordCount = allWords.size,
        isImporting = viewModel.isImporting,
        notice = viewModel.notice,
        onDismissNotice = viewModel::consumeNotice,
        onImport = {
            if (viewModel.deepSeekApiKey().isBlank()) {
                importDeepSeekApiKey = ""
                showImportDeepSeekDialog = true
            } else {
                picker.launch(
                    arrayOf(
                        "application/pdf",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    )
                )
            }
        },
        onOpenReview = { navController.navigate("review") },
        onOpenWords = { navController.navigate("words") },
        onCourseClick = { navController.navigate("course/$it") },
        onDeleteCourse = viewModel::deleteCourse
    )
}

@Composable
private fun HomeScreen(
    courses: List<CourseSummary>,
    reviewCount: Int,
    wordCount: Int,
    isImporting: Boolean,
    notice: String?,
    onDismissNotice: () -> Unit,
    onImport: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenWords: () -> Unit,
    onCourseClick: (Long) -> Unit,
    onDeleteCourse: (Long) -> Unit
) {
    var pendingDeleteCourse by remember { mutableStateOf<CourseSummary?>(null) }

    pendingDeleteCourse?.let { course ->
        AlertDialog(
            onDismissRequest = { pendingDeleteCourse = null },
            title = { Text("删除课程") },
            text = { Text("长按后将删除“${course.title}”及其全部单词记录。这个操作不能撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCourse(course.id)
                        pendingDeleteCourse = null
                    }
                ) {
                    Text("删除")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteCourse = null }) {
                    Text("取消")
                }
            }
        )
    }

    Scaffold(containerColor = Mist) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("背单词", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                    Text("导入词表，记忆单词，复习发音和释义", color = SoftSlate)
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = HeroIndigo),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(0.74f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("今日待复习", color = Color.White.copy(alpha = 0.82f))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = reviewCount.toString(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("词", color = Color.White.copy(alpha = 0.82f), modifier = Modifier.padding(bottom = 8.dp))
                            }
                            Button(
                                onClick = onOpenReview,
                                enabled = reviewCount > 0,
                                shape = RoundedCornerShape(24.dp),
                                contentPadding = PaddingValues(vertical = 14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (reviewCount > 0) "开始复习" else "今天已全部完成")
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(108.dp)
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickEntryCard(
                        modifier = Modifier.weight(1f),
                        title = "全部单词",
                        subtitle = "统一查看入口",
                        value = wordCount.toString(),
                        tint = Color(0xFF3D7AF7),
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        onClick = onOpenWords
                    )
                    QuickEntryCard(
                        modifier = Modifier.weight(1f),
                        title = "今日待复习",
                        subtitle = "直接开始",
                        value = reviewCount.toString(),
                        tint = HeroOrange,
                        icon = Icons.Default.Public,
                        onClick = onOpenReview
                    )
                }
            }

            item {
                Card(
                    onClick = onImport,
                    enabled = !isImporting,
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, HeroIndigo.copy(alpha = 0.12f), RoundedCornerShape(28.dp))
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(HeroIndigo.copy(alpha = 0.11f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = HeroIndigo)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (isImporting) "导入中..." else "导入文档", fontWeight = FontWeight.Bold)
                            Text("支持 PDF / Word，自动抽取词汇进入整理流程", color = SoftSlate)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftSlate)
                    }
                }
            }

            if (notice != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = HeroOrange.copy(alpha = 0.14f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(notice, modifier = Modifier.weight(1f), color = Slate)
                            TextButton(onClick = onDismissNotice) {
                                Text("关闭")
                            }
                        }
                    }
                }
            }

            item {
                Text("最近导入", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            if (courses.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "还没有课程",
                        description = "导入第一份 Word 或 PDF 后，这里会生成可进入学习和复习的课程卡片。"
                    )
                }
            } else {
                items(courses, key = { it.id }) { course ->
                    CourseSummaryCard(
                        course = course,
                        onClick = { onCourseClick(course.id) },
                        onLongClick = { pendingDeleteCourse = course }
                    )
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun CourseSummaryCard(
    course: CourseSummary,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(HeroIndigo.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoStories, contentDescription = null, tint = HeroIndigo)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(course.title, fontWeight = FontWeight.Bold, color = Slate)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip("${sourceTypeLabel(course.sourceName)} 文档")
                    MetricChip("新词 ${course.newCount}")
                    MetricChip("待复习 ${course.reviewCount}", accent = HeroOrange)
                }
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftSlate)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseScreen(
    navController: NavHostController,
    viewModel: StudyEnglishViewModel,
    courseId: Long
) {
    val summary by viewModel.courseSummary(courseId).collectAsStateWithLifecycle(initialValue = null)
    val acceptedItems by viewModel.acceptedItems(courseId).collectAsStateWithLifecycle(initialValue = emptyList())
    val now = System.currentTimeMillis()

    val newCount = acceptedItems.count { it.learningState == LearningState.New }
    val dueReviewCount = acceptedItems.count {
        it.learningState != LearningState.New &&
            it.learningState != LearningState.Mastered &&
            it.dueAt <= now
    }
    val learningCount = acceptedItems.count {
        it.learningState != LearningState.New &&
            it.learningState != LearningState.Mastered &&
            it.dueAt > now
    }
    val masteredCount = acceptedItems.count { it.learningState == LearningState.Mastered }

    Scaffold(
        containerColor = Mist,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(summary?.title ?: "课程") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = HeroIndigo, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = HeroIndigo)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = summary?.title ?: "课程",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip(sourceTypeLabel(summary?.sourceName.orEmpty()), onColor = HeroIndigo, accent = Color.White.copy(alpha = 0.18f))
                            MetricChip("${acceptedItems.size} 个词条", onColor = HeroIndigo, accent = Color.White.copy(alpha = 0.18f))
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Default.Description, contentDescription = null, tint = HeroIndigo) },
                            value = newCount,
                            label = "未学习新词"
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = HeroOrange) },
                            value = dueReviewCount,
                            label = "待复习"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Default.School, contentDescription = null, tint = Color(0xFF3D7AF7)) },
                            value = learningCount,
                            label = "记忆中"
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Default.Psychology, contentDescription = null, tint = Color(0xFF36B37E)) },
                            value = masteredCount,
                            label = "已掌握"
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionCard(
                        title = "开始复习",
                        subtitle = "先复习，记忆效率更稳",
                        count = dueReviewCount,
                        tint = HeroOrange,
                        enabled = dueReviewCount > 0,
                        onClick = { navController.navigate("review/$courseId") }
                    )
                    ActionCard(
                        title = "学新词",
                        subtitle = "卡片式学习，支持滑动处理",
                        count = newCount,
                        tint = HeroIndigo,
                        enabled = newCount > 0,
                        onClick = { navController.navigate("learn/$courseId") }
                    )
                    if ((summary?.pendingCount ?: 0) > 0) {
                        ActionCard(
                            title = "继续整理课程",
                            subtitle = "还有未确认的解析结果",
                            count = summary?.pendingCount ?: 0,
                            tint = Color(0xFF3D7AF7),
                            enabled = true,
                            onClick = { navController.navigate("cleanup/$courseId") }
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("这份词单更适合作为学习来源管理，不建议在这里堆词条列表。", color = Slate, fontWeight = FontWeight.Medium)
                        Text("需要统一查词、看音标和网络释义时，直接去“全部单词”入口。", color = SoftSlate)
                        OutlinedButton(
                            onClick = { navController.navigate("words") },
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text("去全部单词")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordsScreen(
    navController: NavHostController,
    viewModel: StudyEnglishViewModel
) {
    val words by viewModel.allAcceptedWordOverviews().collectAsStateWithLifecycle(initialValue = emptyList())
    var selectedTab by remember { mutableStateOf(0) }
    val filters = listOf("全部", "新词", "待复习", "记忆中", "已掌握", "收藏")
    val now = System.currentTimeMillis()
    val filteredWords = words.filter { word ->
        when (selectedTab) {
            1 -> word.learningState == LearningState.New
            2 -> word.learningState != LearningState.New && word.learningState != LearningState.Mastered && word.dueAt <= now
            3 -> word.learningState != LearningState.New && word.learningState != LearningState.Mastered && word.dueAt > now
            4 -> word.learningState == LearningState.Mastered
            5 -> word.isFavorite
            else -> true
        }
    }

    Scaffold(
        containerColor = Mist,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("全部单词") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Mist,
                edgePadding = 12.dp
            ) {
                filters.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(label) }
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.FilterList, contentDescription = null, tint = HeroIndigo)
                            Text(
                                "当前共 ${words.size} 个单词，本页显示 ${filteredWords.size} 个。点击词条可查看网络释义、音标和发音。",
                                color = SoftSlate,
                                modifier = Modifier.weight(1f)
                            )
                            if (selectedTab == 5 && filteredWords.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { navController.navigate("favorites/random") },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Default.Shuffle, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("随机收藏")
                                }
                            }
                        }
                    }
                }

                if (filteredWords.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "当前筛选下没有单词",
                            description = "换一个状态标签，或者先导入并整理一份新的词表。"
                        )
                    }
                } else {
                    items(filteredWords, key = { it.id }) { word ->
                        WordOverviewCard(
                            word = word,
                            onClick = { navController.navigate("word/${word.id}") },
                            onToggleFavorite = { viewModel.setFavorite(word.id, !word.isFavorite) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordDetailScreen(
    navController: NavHostController,
    viewModel: StudyEnglishViewModel,
    wordId: Long
) {
    val item by viewModel.item(wordId).collectAsStateWithLifecycle(initialValue = null)
    val allWords by viewModel.allAcceptedWordOverviews().collectAsStateWithLifecycle(initialValue = emptyList())
    val audioPlayer = rememberAudioPlayer()
    val lookupState = viewModel.wordLookupState(item?.term.orEmpty())

    LaunchedEffect(item?.term) {
        item?.term?.takeIf { it.isNotBlank() }?.let(viewModel::lookupWord)
    }

    Scaffold(
        containerColor = Mist,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("单词详情") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    item?.let { word ->
                        IconButton(onClick = { viewModel.setFavorite(word.id, !word.isFavorite) }) {
                            Icon(
                                if (word.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = if (word.isFavorite) "取消收藏" else "收藏"
                            )
                        }
                        word.term.takeIf { it.isNotBlank() }?.let { term ->
                            TextButton(onClick = { viewModel.lookupWord(term, forceRefresh = true) }) {
                                Text("刷新")
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        val word = item
        if (word == null) {
            EmptyStateScaffold(
                modifier = Modifier.padding(padding),
                title = "没有找到这个单词",
                description = "它可能已经被删除，或者当前数据还没准备好。",
                actionLabel = "返回",
                onAction = { navController.popBackStack() }
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = HeroIndigo)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(word.term, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = Color.White)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (word.partOfSpeech.isNotBlank()) {
                                MetricChip(word.partOfSpeech, accent = Color.White.copy(alpha = 0.16f), onColor = HeroIndigo)
                            }
                            MetricChip(learningStateLabel(word), accent = Color.White.copy(alpha = 0.16f), onColor = HeroIndigo)
                            MetricChip(word.ipa.ifBlank { lookupState.entry?.phonetic ?: "音标待补充" }, accent = Color.White.copy(alpha = 0.16f), onColor = HeroIndigo)
                        }
                    }
                }
            }

            item {
                InfoBlockCard(
                    title = "本地记忆信息",
                    icon = Icons.AutoMirrored.Filled.MenuBook
                ) {
                    DetailLine("中文含义", word.translation.ifBlank { "暂无" })
                    if (word.alternativeTranslation.isNotBlank()) {
                        DetailLine("其他释义", word.alternativeTranslation)
                    }
                    DetailLine("来源词单", allWords.firstOrNull { it.id == word.id }?.courseTitle ?: "未知")
                    if (word.grammarHint.isNotBlank()) {
                        DetailLine("补充说明", word.grammarHint)
                    }
                    if (word.exampleSentence.isNotBlank()) {
                        DetailLine("DeepSeek 例句", word.exampleSentence)
                    }
                }
            }

            item {
                InfoBlockCard(
                    title = "网络词典",
                    icon = Icons.Default.Public
                ) {
                    when {
                        lookupState.isLoading -> Text("正在查询 Free Dictionary API...", color = SoftSlate)
                        lookupState.error != null -> Text(lookupState.error.orEmpty(), color = HeroOrange)
                        lookupState.entry == null -> Text("暂无网络词典结果", color = SoftSlate)
                        else -> {
                            val entry = lookupState.entry
                            if (entry.origin.isNotBlank()) {
                                DetailLine("词源", entry.origin)
                            }
                            if (entry.pronunciations.isNotEmpty()) {
                                Text("发音与音标", fontWeight = FontWeight.Bold, color = Slate)
                                Spacer(Modifier.height(8.dp))
                                entry.pronunciations.forEach { pronunciation ->
                                    PronunciationCard(
                                        pronunciation = pronunciation,
                                        fallbackPhonetic = entry.phonetic,
                                        onPlay = {
                                            if (pronunciation.audioUrl.isNotBlank()) {
                                                audioPlayer.play(pronunciation.audioUrl)
                                            }
                                        }
                                    )
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                            if (entry.meanings.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Text("英文释义", fontWeight = FontWeight.Bold, color = Slate)
                                Spacer(Modifier.height(8.dp))
                                entry.meanings.forEach { meaning ->
                                    MeaningCard(meaning = meaning)
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CleanupScreen(
    navController: NavHostController,
    viewModel: StudyEnglishViewModel,
    courseId: Long
) {
    val context = LocalContext.current
    val items by viewModel.draftItems(courseId).collectAsStateWithLifecycle(initialValue = emptyList())
    var showDeepSeekDialog by remember { mutableStateOf(false) }
    var deepSeekApiKey by remember { mutableStateOf(viewModel.deepSeekApiKey()) }
    var showImportedList by remember { mutableStateOf(false) }

    if (showDeepSeekDialog) {
        AlertDialog(
            onDismissRequest = { showDeepSeekDialog = false },
            title = { Text("配置 DeepSeek") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("填入 DeepSeek API key 后，可直接用 AI 重新整理当前草稿词条。", color = SoftSlate)
                    OutlinedTextField(
                        value = deepSeekApiKey,
                        onValueChange = { deepSeekApiKey = it },
                        label = { Text("DeepSeek API key") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.saveDeepSeekApiKey(deepSeekApiKey)
                        showDeepSeekDialog = false
                        viewModel.processDraftCourseWithDeepSeek(context.contentResolver, courseId)
                    }
                ) {
                    Text("保存并整理")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeepSeekDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    Scaffold(
        containerColor = Mist,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("课程整理") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(
                        enabled = !viewModel.isAiProcessing,
                        onClick = { showDeepSeekDialog = true }
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = "使用 DeepSeek 整理")
                    }
                    IconButton(
                        onClick = {
                            viewModel.exportDraftCourseForDeepSeek(context.contentResolver, courseId) { payload ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "DeepSeek 词条整理")
                                    putExtra(Intent.EXTRA_TEXT, payload)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "导出到 DeepSeek"))
                            }
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "导出给 DeepSeek")
                    }
                }
            )
        },
        bottomBar = {
            if (items.isNotEmpty()) {
                Surface(shadowElevation = 12.dp, color = Color.White) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .navigationBarsPadding(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.discardDraftCourse(courseId)
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("取消导入")
                        }
                        Button(
                            onClick = {
                                viewModel.acceptAllDraftItems(courseId)
                                navController.navigate("course/$courseId") {
                                    popUpTo("cleanup/$courseId") { inclusive = true }
                                }
                            },
                            modifier = Modifier.weight(1.4f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("加入词库")
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            EmptyStateScaffold(
                modifier = Modifier.padding(padding),
                title = "导入结果已准备好",
                description = "当前没有待加入词库的词条，可以返回课程开始学习。",
                actionLabel = "进入课程",
                onAction = { navController.navigate("course/$courseId") }
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("导入结果", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (viewModel.isAiProcessing) {
                                "DeepSeek 正在重新整理这份文档，请稍等。"
                            } else {
                                "这次共提取出 ${items.size} 条词条。无需逐条确认；如果想检查结果，可展开紧凑列表快速浏览。"
                            },
                            color = SoftSlate
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { showImportedList = !showImportedList },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(if (showImportedList) "收起词条列表" else "查看词条列表")
                            }
                            if (!viewModel.isAiProcessing) {
                                OutlinedButton(
                                    onClick = { showDeepSeekDialog = true },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Default.Psychology, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("重新 AI 整理")
                                }
                            }
                        }
                    }
                }
            }

            if (showImportedList) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items.forEach { item ->
                                ImportedCompactRow(item = item)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraftVocabularyEditor(
    item: VocabItemEntity,
    onChange: (VocabItemEntity) -> Unit,
    onAccept: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetricChip("置信度 ${(item.parseConfidence * 100).toInt()}%", accent = HeroOrange.copy(alpha = 0.16f))
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "删除", tint = SoftSlate)
                }
            }
            OutlinedTextField(
                value = item.term,
                onValueChange = { onChange(item.copy(term = it)) },
                label = { Text("英文词条") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )
            OutlinedTextField(
                value = item.translation,
                onValueChange = { onChange(item.copy(translation = it)) },
                label = { Text("中文翻译") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = item.partOfSpeech,
                    onValueChange = { onChange(item.copy(partOfSpeech = it)) },
                    label = { Text("词性") },
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(18.dp)
                )
                OutlinedTextField(
                    value = item.ipa,
                    onValueChange = { onChange(item.copy(ipa = it)) },
                    label = { Text("音标") },
                    modifier = Modifier.weight(1.1f),
                    shape = RoundedCornerShape(18.dp)
                )
            }
            OutlinedTextField(
                value = item.grammarHint,
                onValueChange = { onChange(item.copy(grammarHint = it)) },
                label = { Text("记忆提示") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )
            OutlinedTextField(
                value = item.exampleSentence,
                onValueChange = { onChange(item.copy(exampleSentence = it)) },
                label = { Text("例句") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            )
            if (item.sourceLine.isNotBlank()) {
                Text("来源：${item.sourceLine}", color = SoftSlate)
            }
            Button(
                onClick = onAccept,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("确认这条")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    navController: NavHostController,
    viewModel: StudyEnglishViewModel,
    courseId: Long
) {
    val items by viewModel.newItems(courseId).collectAsStateWithLifecycle(initialValue = emptyList())
    val current = items.firstOrNull()
    val tts = rememberTts()
    var dragOffset by remember(current?.id) { mutableStateOf(0f) }
    val animatedOffset by animateFloatAsState(targetValue = dragOffset, label = "learnCardOffset")

    Scaffold(
        containerColor = Mist,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("学新词") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        if (current == null) {
            EmptyStateScaffold(
                modifier = Modifier.padding(padding),
                title = "新词已经学完",
                description = "这门课程当前没有未学习的新词，可以回到课程页进入复习。",
                actionLabel = "返回课程",
                onAction = { navController.popBackStack() }
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                MetricChip("剩余 ${items.size} 词", accent = HeroIndigo.copy(alpha = 0.14f))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(34.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            translationX = animatedOffset
                            rotationZ = animatedOffset / 36f
                        }
                        .pointerInput(current.id) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, amount ->
                                    change.consume()
                                    dragOffset += amount
                                },
                                onDragEnd = {
                                    when {
                                        dragOffset > 160f -> viewModel.markNewWordLearned(current.id)
                                        dragOffset < -160f -> viewModel.postponeNewWord(current.id)
                                    }
                                    dragOffset = 0f
                                }
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        MetricChip(current.partOfSpeech.ifBlank { "词条" }, accent = HeroIndigo.copy(alpha = 0.12f))
                        if (current.ipa.isNotBlank()) {
                            MetricChip(current.ipa, accent = HeroIndigo.copy(alpha = 0.12f))
                        }
                        if (current.isFavorite) {
                            MetricChip("已收藏", accent = HeroOrange.copy(alpha = 0.14f))
                        }
                        Text(current.term, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = Slate)
                        if (current.translation.isNotBlank()) {
                            Text(current.translation, style = MaterialTheme.typography.headlineSmall, color = SoftSlate, textAlign = TextAlign.Center)
                        }
                        if (current.alternativeTranslation.isNotBlank()) {
                            Text(current.alternativeTranslation, color = SoftSlate, textAlign = TextAlign.Center)
                        }
                        IconButton(
                            onClick = { tts.speak(current.term, TextToSpeech.QUEUE_FLUSH, null, current.id.toString()) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(HeroIndigo.copy(alpha = 0.1f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "朗读", tint = HeroIndigo)
                        }
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Mist)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = HeroOrange)
                                    Spacer(Modifier.width(8.dp))
                                    Text("例句与提示", fontWeight = FontWeight.Bold)
                                }
                                if (current.exampleSentence.isNotBlank()) {
                                    Text(current.exampleSentence, color = Slate)
                                }
                                if (current.grammarHint.isNotBlank()) {
                                    Text(current.grammarHint, color = SoftSlate)
                                }
                            }
                        }
                        Text("左滑稍后处理，右滑加入复习", color = SoftSlate)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundActionButton(
                    icon = Icons.Default.Close,
                    tint = HeroOrange,
                    onClick = { viewModel.postponeNewWord(current.id) }
                )
                RoundActionButton(
                    icon = Icons.Default.Check,
                    tint = Color(0xFF2FB171),
                    onClick = { viewModel.markNewWordLearned(current.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    navController: NavHostController,
    viewModel: StudyEnglishViewModel,
    courseId: Long?
) {
    val items by if (courseId == null) {
        viewModel.allReviewItems().collectAsStateWithLifecycle(initialValue = emptyList())
    } else {
        viewModel.reviewItems(courseId).collectAsStateWithLifecycle(initialValue = emptyList())
    }
    val current = items.firstOrNull()
    var revealAnswer by remember(current?.id) { mutableStateOf(false) }

    Scaffold(
        containerColor = ReviewBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (courseId == null) "今日复习" else "课程复习") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = ReviewBackground,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (current == null) {
            EmptyStateScaffold(
                modifier = Modifier
                    .padding(padding)
                    .background(ReviewBackground),
                title = "复习完成",
                description = "所有到期单词都处理完了。",
                actionLabel = "返回",
                onAction = { navController.popBackStack() },
                textColor = Color.White,
                containerColor = ReviewBackground
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                MetricChip("剩余 ${items.size} 词", accent = Color.White.copy(alpha = 0.12f), onColor = ReviewBackground)
            }

            Card(
                shape = RoundedCornerShape(34.dp),
                colors = CardDefaults.cardColors(containerColor = ReviewCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(current.term, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = Color.White)
                    AnimatedVisibility(visible = revealAnswer) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                            if (current.partOfSpeech.isNotBlank()) {
                                MetricChip(current.partOfSpeech, accent = HeroIndigo.copy(alpha = 0.18f), onColor = ReviewCard)
                            }
                            if (current.translation.isNotBlank()) {
                                Text(current.translation, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            }
                            if (current.alternativeTranslation.isNotBlank()) {
                                Text(current.alternativeTranslation, color = Color.White.copy(alpha = 0.82f))
                            }
                            if (current.exampleSentence.isNotBlank()) {
                                Text(current.exampleSentence, color = Color.White.copy(alpha = 0.88f))
                            }
                            if (current.grammarHint.isNotBlank()) {
                                Text(current.grammarHint, color = Color.White.copy(alpha = 0.66f))
                            }
                        }
                    }
                }
            }

            if (!revealAnswer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { revealAnswer = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Text("没记住")
                    }
                    Button(
                        onClick = { viewModel.markRemembered(current.id) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Text("记住了")
                    }
                }
            } else {
                Button(
                    onClick = {
                        viewModel.markForgotten(current.id)
                        revealAnswer = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text("继续，稍后复习")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteShuffleScreen(
    navController: NavHostController,
    viewModel: StudyEnglishViewModel
) {
    val favorites by viewModel.favoriteItems().collectAsStateWithLifecycle(initialValue = emptyList())
    var currentId by remember { mutableStateOf<Long?>(null) }
    val current = favorites.firstOrNull { it.id == currentId } ?: favorites.randomOrNull().also { currentId = it?.id }
    val tts = rememberTts()

    Scaffold(
        containerColor = Mist,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("随机收藏") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        if (current == null) {
            EmptyStateScaffold(
                modifier = Modifier.padding(padding),
                title = "还没有收藏单词",
                description = "先在单词列表或详情里收藏几个词，再来随机抽背。",
                actionLabel = "去全部单词",
                onAction = { navController.navigate("words") }
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (current.partOfSpeech.isNotBlank()) {
                            MetricChip(current.partOfSpeech)
                        }
                        if (current.ipa.isNotBlank()) {
                            MetricChip(current.ipa)
                        }
                        MetricChip("收藏随机", accent = HeroIndigo.copy(alpha = 0.08f))
                    }
                    Text(current.term, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = Slate)
                    if (current.translation.isNotBlank()) {
                        Text(current.translation, style = MaterialTheme.typography.headlineSmall, color = SoftSlate, textAlign = TextAlign.Center)
                    }
                    if (current.alternativeTranslation.isNotBlank()) {
                        Text(current.alternativeTranslation, color = SoftSlate, textAlign = TextAlign.Center)
                    }
                    if (current.exampleSentence.isNotBlank()) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Mist)
                        ) {
                            Text(
                                current.exampleSentence,
                                modifier = Modifier.padding(16.dp),
                                color = Slate
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = {
                            tts.speak(current.term, TextToSpeech.QUEUE_FLUSH, null, current.id.toString())
                        }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("朗读")
                        }
                        OutlinedButton(onClick = { navController.navigate("word/${current.id}") }) {
                            Text("看详情")
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val next = favorites.filter { it.id != current.id }.randomOrNull() ?: current
                    currentId = next.id
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(Icons.Default.Shuffle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("换一个收藏词")
            }
        }
    }
}

@Composable
private fun VocabularyRow(item: VocabItemEntity) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(item.term, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Slate)
            if (item.translation.isNotBlank()) {
                Text(item.translation, color = SoftSlate)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (item.partOfSpeech.isNotBlank()) {
                    MetricChip(item.partOfSpeech)
                }
                MetricChip(learningStateLabel(item))
            }
        }
    }
}

@Composable
private fun WordOverviewCard(
    word: WordOverview,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(word.term, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Slate, modifier = Modifier.weight(1f))
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (word.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = if (word.isFavorite) "取消收藏" else "收藏",
                        tint = if (word.isFavorite) HeroOrange else SoftSlate
                    )
                }
                MetricChip(learningStateLabel(word))
            }
            if (word.translation.isNotBlank()) {
                Text(word.translation, color = SoftSlate)
            }
            if (word.alternativeTranslation.isNotBlank()) {
                Text(word.alternativeTranslation, color = SoftSlate.copy(alpha = 0.8f))
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (word.partOfSpeech.isNotBlank()) {
                    MetricChip(word.partOfSpeech)
                }
                if (word.ipa.isNotBlank()) {
                    MetricChip(word.ipa)
                }
                MetricChip(word.courseTitle, accent = Color(0xFF3D7AF7).copy(alpha = 0.12f))
            }
        }
    }
}

@Composable
private fun ImportedCompactRow(item: VocabItemEntity) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = item.translation.ifBlank { item.alternativeTranslation.ifBlank { "未给出释义" } },
            color = Slate,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = item.term,
            color = SoftSlate,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun QuickEntryCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    value: String,
    tint: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint)
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Slate)
            Text(title, fontWeight = FontWeight.Bold, color = Slate)
            Text(subtitle, color = SoftSlate)
        }
    }
}

@Composable
private fun InfoBlockCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = HeroIndigo)
                    Spacer(Modifier.width(8.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                content()
            }
        )
    }
}

@Composable
private fun DetailLine(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = SoftSlate)
        Text(value, color = Slate)
    }
}

@Composable
private fun PronunciationCard(
    pronunciation: PronunciationVariant,
    fallbackPhonetic: String,
    onPlay: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Mist)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(pronunciation.label, fontWeight = FontWeight.Bold, color = Slate)
                Text(pronunciation.phonetic.ifBlank { fallbackPhonetic.ifBlank { "暂无音标" } }, color = SoftSlate)
            }
            if (pronunciation.audioUrl.isNotBlank()) {
                Button(onClick = onPlay, shape = RoundedCornerShape(16.dp)) {
                    Text("播放")
                }
            } else {
                Text("无音频", color = SoftSlate)
            }
        }
    }
}

@Composable
private fun MeaningCard(
    meaning: com.weicijia.studyenglish.dictionary.DictionaryMeaning
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Mist)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (meaning.partOfSpeech.isNotBlank()) {
                MetricChip(meaning.partOfSpeech)
            }
            meaning.definitions.take(3).forEachIndexed { index, definition ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${index + 1}. ${definition.definition}", color = Slate)
                    if (definition.example.isNotBlank()) {
                        Text("例句：${definition.example}", color = SoftSlate)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    value: Int,
    label: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            icon()
            Text(value.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            Text(label, color = SoftSlate)
        }
    }
}

@Composable
private fun ActionCard(
    title: String,
    subtitle: String,
    count: Int,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = tint.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (tint == HeroOrange) Icons.Default.Schedule else Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = tint
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, fontWeight = FontWeight.Bold, color = Slate)
                Text(subtitle, color = SoftSlate)
            }
            Text(count.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = tint)
        }
    }
}

@Composable
private fun RoundActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(2.dp, tint.copy(alpha = 0.16f), CircleShape)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(30.dp))
    }
}

@Composable
private fun MetricChip(
    label: String,
    accent: Color = HeroIndigo.copy(alpha = 0.1f),
    onColor: Color = Slate
) {
    AssistChip(
        onClick = {},
        enabled = false,
        colors = AssistChipDefaults.assistChipColors(
            disabledContainerColor = accent,
            disabledLabelColor = onColor
        ),
        label = { Text(label, color = onColor) }
    )
}

@Composable
private fun EmptyStateCard(title: String, description: String) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.AutoStories, contentDescription = null, tint = SoftSlate, modifier = Modifier.size(42.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(description, color = SoftSlate, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun EmptyStateScaffold(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
    textColor: Color = Slate,
    containerColor: Color = Mist
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(modifier)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = textColor, modifier = Modifier.size(48.dp))
            Text(title, color = textColor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Text(description, color = textColor.copy(alpha = 0.72f), textAlign = TextAlign.Center)
            Button(onClick = onAction, shape = RoundedCornerShape(20.dp)) {
                Text(actionLabel)
            }
        }
    }
}

private fun sourceTypeLabel(sourceName: String): String {
    val suffix = sourceName.substringAfterLast('.', "").lowercase(Locale.ROOT)
    return when (suffix) {
        "pdf" -> "PDF"
        "doc" -> "DOC"
        "docx" -> "DOCX"
        else -> "文档"
    }
}

private fun learningStateLabel(item: VocabItemEntity): String {
    return learningStateLabel(item.toOverview())
}

private fun learningStateLabel(item: WordOverview): String {
    val now = System.currentTimeMillis()
    return when {
        item.learningState == LearningState.New -> "新词"
        item.learningState == LearningState.Mastered -> "已掌握"
        item.dueAt <= now -> "待复习"
        else -> "记忆中"
    }
}

private fun VocabItemEntity.toOverview(courseTitle: String = ""): WordOverview {
    return WordOverview(
        id = id,
        courseId = courseId,
        courseTitle = courseTitle,
        term = term,
        translation = translation,
        alternativeTranslation = alternativeTranslation,
        ipa = ipa,
        partOfSpeech = partOfSpeech,
        isFavorite = isFavorite,
        learningState = learningState,
        dueAt = dueAt
    )
}

private class RemoteAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null

    fun play(url: String) {
        stop()
        if (url.isBlank()) return

        runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { it.start() }
                setOnCompletionListener {
                    it.release()
                    if (mediaPlayer === it) {
                        mediaPlayer = null
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    mp.release()
                    if (mediaPlayer === mp) {
                        mediaPlayer = null
                    }
                    true
                }
                prepareAsync()
            }
        }.onSuccess {
            mediaPlayer = it
        }.onFailure {
            stop()
        }
    }

    fun stop() {
        mediaPlayer?.runCatching {
            stop()
        }
        mediaPlayer?.release()
        mediaPlayer = null
    }
}

@Composable
private fun rememberAudioPlayer(): RemoteAudioPlayer {
    val player = remember { RemoteAudioPlayer() }
    DisposableEffect(Unit) {
        onDispose {
            player.stop()
        }
    }
    return player
}

@Composable
private fun rememberTts(): TextToSpeech {
    val context = LocalContext.current
    val tts = remember {
        var speaker: TextToSpeech? = null
        speaker = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                speaker?.language = Locale.US
            }
        }
        requireNotNull(speaker)
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }
    return tts
}
