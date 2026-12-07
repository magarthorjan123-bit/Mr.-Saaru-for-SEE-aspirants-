package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionProgressEntity
import com.example.model.AppLanguage
import com.example.model.BloomLevel
import com.example.model.CurriculumCatalog
import com.example.ui.components.BloomBadge
import com.example.ui.theme.AmberWarning
import com.example.util.Strings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionScreen(
    language: AppLanguage,
    allQuestions: List<QuestionEntity>,
    allProgress: List<QuestionProgressEntity>,
    onToggleBookmark: (QuestionEntity) -> Unit,
    onPracticeBookmarked: () -> Unit,
    onPracticeIncorrect: () -> Unit,
    onPreviewQuestion: (QuestionEntity) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var chapterFilter by remember { mutableStateOf<Int?>(null) }
    var bloomFilter by remember { mutableStateOf<BloomLevel?>(null) }
    var difficultyFilter by remember { mutableStateOf<String?>(null) }
    var chapterDropdownOpen by remember { mutableStateOf(false) }

    val progressMap = remember(allProgress) { allProgress.associateBy { it.questionId } }
    val bookmarkedQuestions = remember(allQuestions, progressMap) {
        allQuestions.filter { progressMap[it.questionId]?.isBookmarked == true }
    }
    val incorrectQuestions = remember(allQuestions, progressMap) {
        allQuestions.filter { progressMap[it.questionId]?.lastAttemptCorrect == false }
    }

    val filteredSearch = remember(
        allQuestions,
        searchQuery,
        chapterFilter,
        bloomFilter,
        difficultyFilter
    ) {
        val q = searchQuery.trim().lowercase()
        allQuestions.filter { item ->
            (chapterFilter == null || item.chapterId == chapterFilter) &&
                (bloomFilter == null || item.bloom() == bloomFilter) &&
                (difficultyFilter == null || item.difficultyLevel.equals(difficultyFilter, ignoreCase = true)) &&
                (q.isEmpty() ||
                    item.questionEn.lowercase().contains(q) ||
                    item.questionNe.lowercase().contains(q) ||
                    item.explanationEn.lowercase().contains(q) ||
                    item.explanationNe.lowercase().contains(q) ||
                    item.realLifeContext.lowercase().contains(q))
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            if (language == AppLanguage.NE) "बुकमार्क (${bookmarkedQuestions.size})"
                            else "Bookmarked (${bookmarkedQuestions.size})"
                        )
                    },
                    modifier = Modifier.testTag("tab_bookmarked"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            if (language == AppLanguage.NE) "गलत (${incorrectQuestions.size})"
                            else "Incorrect (${incorrectQuestions.size})"
                        )
                    },
                    modifier = Modifier.testTag("tab_incorrect"),
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(if (language == AppLanguage.NE) "खोज र फिल्टर" else "Search & Filter")
                    },
                    modifier = Modifier.testTag("tab_search"),
                )
            }

            when (selectedTab) {
                0 -> {
                    if (bookmarkedQuestions.isEmpty()) {
                        EmptyRevisionState(
                            title = if (language == AppLanguage.NE) "कुनै बुकमार्क गरिएका प्रश्न छैनन्" else "No Bookmarked Questions Yet",
                            subtitle = if (language == AppLanguage.NE) {
                                "महत्त्वपूर्ण वा कठिन प्रश्नहरू पछि दोहोर्याउन बुकमार्क आइकन थिच्नुहोस्।"
                            } else {
                                "Tap the bookmark icon during any quiz to save tricky or important MCQs for quick revision."
                            },
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item {
                                Button(
                                    onClick = onPracticeBookmarked,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("practice_bookmarked_button"),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (language == AppLanguage.NE) {
                                            "बुकमार्क गरिएका ${bookmarkedQuestions.size} प्रश्न अभ्यास गर्नुहोस्"
                                        } else {
                                            "Practice ${bookmarkedQuestions.size} Bookmarked MCQs"
                                        }
                                    )
                                }
                            }
                            items(bookmarkedQuestions, key = { it.questionId }) { q ->
                                QuestionPreviewCard(
                                    question = q,
                                    language = language,
                                    isBookmarked = true,
                                    onToggleBookmark = { onToggleBookmark(q) },
                                    onClick = { onPreviewQuestion(q) },
                                )
                            }
                        }
                    }
                }

                1 -> {
                    if (incorrectQuestions.isEmpty()) {
                        EmptyRevisionState(
                            title = if (language == AppLanguage.NE) "कुनै गलत प्रश्न बाँकी छैनन्!" else "No Incorrect Questions!",
                            subtitle = if (language == AppLanguage.NE) {
                                "तपाईंले गलत उत्तर दिएका प्रश्नहरू यहाँ स्वतः जम्मा हुनेछन् ताकि पुनः अभ्यास गर्न सकियोस्।"
                            } else {
                                "Questions you answer incorrectly will appear here automatically for targeted revision."
                            },
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item {
                                Button(
                                    onClick = onPracticeIncorrect,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("practice_incorrect_button"),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (language == AppLanguage.NE) {
                                            "गलत भएका ${incorrectQuestions.size} प्रश्न पुनः अभ्यास गर्नुहोस्"
                                        } else {
                                            "Retry ${incorrectQuestions.size} Incorrect MCQs"
                                        }
                                    )
                                }
                            }
                            items(incorrectQuestions, key = { it.questionId }) { q ->
                                val isBm = progressMap[q.questionId]?.isBookmarked == true
                                QuestionPreviewCard(
                                    question = q,
                                    language = language,
                                    isBookmarked = isBm,
                                    onToggleBookmark = { onToggleBookmark(q) },
                                    onClick = { onPreviewQuestion(q) },
                                )
                            }
                        }
                    }
                }

                2 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            placeholder = { Text(Strings.searchPlaceholder(language)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_questions_input"),
                        )

                        ExposedDropdownMenuBox(
                            expanded = chapterDropdownOpen,
                            onExpandedChange = { chapterDropdownOpen = !chapterDropdownOpen },
                        ) {
                            val chLabel = chapterFilter?.let { id ->
                                val ch = CurriculumCatalog.getChapter(id)
                                if (language == AppLanguage.NE) "अध्याय $id: ${ch?.titleNe}" else "Ch $id: ${ch?.titleEn}"
                            } ?: if (language == AppLanguage.NE) "सबै १९ अध्याय" else "All 19 Chapters"

                            OutlinedTextField(
                                value = chLabel,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = chapterDropdownOpen) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                            )
                            ExposedDropdownMenu(
                                expanded = chapterDropdownOpen,
                                onDismissRequest = { chapterDropdownOpen = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (language == AppLanguage.NE) "सबै १९ अध्याय" else "All 19 Chapters") },
                                    onClick = {
                                        chapterFilter = null
                                        chapterDropdownOpen = false
                                    }
                                )
                                CurriculumCatalog.chapters.forEach { ch ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(if (language == AppLanguage.NE) "अध्याय ${ch.id}: ${ch.titleNe}" else "Ch ${ch.id}: ${ch.titleEn}")
                                        },
                                        onClick = {
                                            chapterFilter = ch.id
                                            chapterDropdownOpen = false
                                        }
                                    )
                                }
                            }
                        }

                        // Bloom & Difficulty chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            BloomLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = bloomFilter == level,
                                    onClick = { bloomFilter = if (bloomFilter == level) null else level },
                                    label = { Text(level.shortLabel(language)) },
                                )
                            }
                            listOf("easy", "medium", "hard").forEach { diff ->
                                FilterChip(
                                    selected = difficultyFilter == diff,
                                    onClick = { difficultyFilter = if (difficultyFilter == diff) null else diff },
                                    label = { Text(diff.replaceFirstChar { it.uppercase() }) },
                                )
                            }
                        }

                        Text(
                            text = if (language == AppLanguage.NE) {
                                "${filteredSearch.size} प्रश्न फेला पर्यो"
                            } else {
                                "${filteredSearch.size} matching questions"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(filteredSearch.take(120), key = { it.questionId }) { q ->
                                val isBm = progressMap[q.questionId]?.isBookmarked == true
                                QuestionPreviewCard(
                                    question = q,
                                    language = language,
                                    isBookmarked = isBm,
                                    onToggleBookmark = { onToggleBookmark(q) },
                                    onClick = { onPreviewQuestion(q) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyRevisionState(
    title: String,
    subtitle: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_bookmarks),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 220.dp, height = 165.dp)
                .clip(RoundedCornerShape(20.dp)),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun QuestionPreviewCard(
    question: QuestionEntity,
    language: AppLanguage,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "Ch ${question.chapterId}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                BloomBadge(level = question.bloom(), language = language)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Toggle bookmark",
                        tint = if (isBookmarked) AmberWarning else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = question.questionText(language),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (language == AppLanguage.NE) "अभ्यास गर्न ट्याप गर्नुहोस् →" else "Tap to practice →",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
