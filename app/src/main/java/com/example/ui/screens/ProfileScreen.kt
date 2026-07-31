package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserEntity
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.CoralRed
import com.example.ui.theme.TealGlow
import com.example.ui.viewmodels.UserViewModel

@Composable
fun ProfileScreen(
    user: UserEntity,
    userViewModel: UserViewModel,
    onLogout: () -> Unit
) {
    var editClass by remember { mutableStateOf(user.studentClass) }
    var editBoard by remember { mutableStateOf(user.board) }
    var editLanguage by remember { mutableStateOf(user.language) }

    val classes = listOf("10", "11", "12")
    val boards = listOf("CBSE", "BSEB")
    val isHindi = editLanguage == "hi" || editBoard == "BSEB"

    GlassBackground(
        modifier = Modifier.testTag("profile_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isHindi) "छात्र प्रोफ़ाइल (Student Profile)" else "Student Profile",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            // Profile Header Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderGlow = true,
                glowColor = TealGlow
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(TealGlow.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User Avatar",
                            tint = TealGlow,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Class ${user.studentClass} • ${user.board} Board",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TealGlow
                        )
                    }
                }
            }

            // Academic Settings Card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (isHindi) "शैक्षणिक विवरण बदलें" else "Academic Preferences",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    // Class selector
                    Column {
                        Text(
                            text = if (isHindi) "कक्षा (Class)" else "Class",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            classes.forEach { c ->
                                val isSelected = editClass == c
                                GlassCard(
                                    modifier = Modifier.weight(1f),
                                    borderGlow = isSelected,
                                    glowColor = TealGlow,
                                    onClick = { editClass = c }
                                ) {
                                    Text(
                                        text = "Class $c",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSelected) TealGlow else Color.White,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Board selector
                    Column {
                        Text(
                            text = if (isHindi) "बोर्ड (Board)" else "Board",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            boards.forEach { b ->
                                val isSelected = editBoard == b
                                GlassCard(
                                    modifier = Modifier.weight(1f),
                                    borderGlow = isSelected,
                                    glowColor = TealGlow,
                                    onClick = {
                                        editBoard = b
                                        if (b == "CBSE") editLanguage = "en" else if (b == "BSEB") editLanguage = "hi"
                                    }
                                ) {
                                    Text(
                                        text = if (b == "CBSE") "CBSE" else "BSEB (Bihar)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSelected) TealGlow else Color.White,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Language selector
                    Column {
                        Text(
                            text = if (isHindi) "भाषा (Language)" else "Language",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("en" to "English", "hi" to "Hindi (हिंदी)").forEach { (code, name) ->
                                val isSelected = editLanguage == code
                                GlassCard(
                                    modifier = Modifier.weight(1f),
                                    borderGlow = isSelected,
                                    glowColor = TealGlow,
                                    onClick = { editLanguage = code }
                                ) {
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSelected) TealGlow else Color.White,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    GlassButton(
                        text = if (isHindi) "प्रोफ़ाइल सहेजें" else "Save Changes",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            userViewModel.updateUserProfile(
                                studentClass = editClass,
                                board = editBoard,
                                language = editLanguage
                            )
                        }
                    )
                }
            }

            // About App Card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "About App",
                        tint = TealGlow,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Mock by Shivraj",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "AI-Powered MCQ test practice application tailored for CBSE and BSEB Bihar Board students of classes 10, 11, and 12.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Logout Action
            GlassButton(
                text = if (isHindi) "लॉग आउट करें (Logout)" else "Logout",
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("logout_button"),
                isSecondary = true,
                onClick = {
                    userViewModel.logout()
                    onLogout()
                }
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
