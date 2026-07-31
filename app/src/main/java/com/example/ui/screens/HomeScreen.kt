package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Chapter
import com.example.data.Subject
import com.example.data.SyllabusData
import com.example.data.local.UserEntity
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.TealGlow
import com.example.ui.viewmodels.TestGenerationState
import com.example.ui.viewmodels.TestViewModel

@Composable
fun HomeScreen(
    user: UserEntity,
    testViewModel: TestViewModel,
    onStartTest: () -> Unit
) {
    val selectedSubject by testViewModel.selectedSubject.collectAsState()
    val selectedChapter by testViewModel.selectedChapter.collectAsState()
    val questionCount by testViewModel.selectedQuestionCount.collectAsState()
    val isTimerEnabled by testViewModel.isTimerEnabled.collectAsState()
    val generationState by testViewModel.generationState.collectAsState()

    val subjects = remember(user.studentClass, user.board) {
        SyllabusData.getSubjectsFor(user.studentClass, user.board)
    }

    // Auto-select first subject & chapter on initial view if empty
    LaunchedEffect(subjects) {
        if (selectedSubject == null && subjects.isNotEmpty()) {
            val firstSub = subjects.first()
            testViewModel.selectedSubject.value = firstSub
            val chapters = SyllabusData.getChaptersFor(firstSub.id, user.studentClass)
            if (chapters.isNotEmpty()) {
                testViewModel.selectedChapter.value = chapters.first()
            }
        }
    }

    val chapters = remember(selectedSubject, user.studentClass) {
        if (selectedSubject != null) {
            SyllabusData.getChaptersFor(selectedSubject!!.id, user.studentClass)
        } else emptyList()
    }

    var isChapterMenuExpanded by remember { mutableStateOf(false) }

    val greetingText = if (user.board == "BSEB" || user.language == "hi") {
        "नमस्ते, ${user.name}!"
    } else {
        "Hello, ${user.name}!"
    }

    // Handle Generation State transition
    LaunchedEffect(generationState) {
        if (generationState is TestGenerationState.Success) {
            onStartTest()
        }
    }

    GlassBackground(
        modifier = Modifier.testTag("home_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // User Greeting & Streak Header
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderGlow = true,
                glowColor = TealGlow
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = greetingText,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${user.board} • Class ${user.studentClass} • ${if (user.language == "hi") "हिंदी" else "English"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TealGlow
                        )
                    }

                    GlassCard(
                        borderGlow = true,
                        glowColor = AmberGold
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = AmberGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "AI Practice",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = AmberGold
                            )
                        }
                    }
                }
            }

            // Step 1: Select Subject
            Text(
                text = "1. Select Subject",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(subjects) { subject ->
                    val isSelected = selectedSubject?.id == subject.id
                    val displayName = if (user.language == "hi" || user.board == "BSEB") subject.nameHi else subject.nameEn

                    GlassCard(
                        modifier = Modifier.width(160.dp),
                        borderGlow = isSelected,
                        glowColor = TealGlow,
                        onClick = {
                            testViewModel.selectedSubject.value = subject
                            val newChapters = SyllabusData.getChaptersFor(subject.id, user.studentClass)
                            if (newChapters.isNotEmpty()) {
                                testViewModel.selectedChapter.value = newChapters.first()
                            }
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = subject.nameEn,
                                    tint = if (isSelected) TealGlow else Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(24.dp)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = TealGlow,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) TealGlow else Color.White,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // Step 2: Select Chapter
            Text(
                text = "2. Select Chapter",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                val currentChapterName = selectedChapter?.let { ch ->
                    if (user.language == "hi" || user.board == "BSEB") ch.titleHi else ch.titleEn
                } ?: "Choose a chapter..."

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { isChapterMenuExpanded = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentChapterName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Select chapter",
                            tint = TealGlow
                        )
                    }
                }

                DropdownMenu(
                    expanded = isChapterMenuExpanded,
                    onDismissRequest = { isChapterMenuExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    chapters.forEach { ch ->
                        val title = if (user.language == "hi" || user.board == "BSEB") ch.titleHi else ch.titleEn
                        DropdownMenuItem(
                            text = { Text(title) },
                            onClick = {
                                testViewModel.selectedChapter.value = ch
                                isChapterMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // Step 3: Question Count & Timer Configuration
            Text(
                text = "3. Test Settings",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Number of MCQs",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    val counts = listOf(10, 20, 30, 40, 50)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        counts.forEach { count ->
                            val isSelected = questionCount == count
                            GlassCard(
                                modifier = Modifier.weight(1f),
                                borderGlow = isSelected,
                                glowColor = TealGlow,
                                onClick = { testViewModel.selectedQuestionCount.value = count }
                            ) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (isSelected) TealGlow else Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Timer",
                                tint = TealGlow,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Enable Optional Timer",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }

                        Switch(
                            checked = isTimerEnabled,
                            onCheckedChange = { testViewModel.toggleTimer(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = TealGlow,
                                checkedTrackColor = TealGlow.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Button
            GlassButton(
                text = "Generate AI Test",
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_test_button"),
                onClick = {
                    testViewModel.startGeneratingTest(
                        studentClass = user.studentClass,
                        board = user.board,
                        language = user.language
                    )
                }
            )

            // Loading Overlay State
            if (generationState is TestGenerationState.Loading) {
                val msg = (generationState as TestGenerationState.Loading).message
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderGlow = true,
                    glowColor = TealGlow
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = TealGlow,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (generationState is TestGenerationState.Error) {
                val err = (generationState as TestGenerationState.Error).message
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
