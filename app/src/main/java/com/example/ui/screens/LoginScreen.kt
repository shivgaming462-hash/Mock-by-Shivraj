package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.TealGlow
import com.example.ui.viewmodels.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    userViewModel: UserViewModel,
    onLoginSuccess: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("12") }
    var selectedBoard by remember { mutableStateOf("CBSE") }
    var selectedLanguage by remember { mutableStateOf("en") }

    var errorMessage by remember { mutableStateOf("") }

    val classes = listOf("10", "11", "12")
    val boards = listOf("CBSE", "BSEB")

    // Update default language based on board selection
    fun onBoardSelected(board: String) {
        selectedBoard = board
        if (board == "CBSE") {
            selectedLanguage = "en"
        } else if (board == "BSEB") {
            selectedLanguage = "hi"
        }
    }

    GlassBackground(
        modifier = Modifier.testTag("login_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Mock by Shivraj",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp
                ),
                color = Color.White
            )

            Text(
                text = "Welcome Student! Set up your profile to start AI practice",
                style = MaterialTheme.typography.bodyMedium,
                color = TealGlow,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderGlow = true,
                glowColor = TealGlow
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Student Details",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    // Name Input
                    Column {
                        Text(
                            text = "Full Name",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                errorMessage = ""
                            },
                            placeholder = { Text("e.g. Shivraj Kumar", color = Color.Gray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TealGlow,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("username_input")
                        )
                    }

                    // Class Selector
                    Column {
                        Text(
                            text = "Select Class",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            classes.forEach { c ->
                                val isSelected = selectedClass == c
                                GlassCard(
                                    modifier = Modifier.weight(1f),
                                    borderGlow = isSelected,
                                    glowColor = TealGlow,
                                    onClick = { selectedClass = c }
                                ) {
                                    Text(
                                        text = "Class $c",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = if (isSelected) TealGlow else Color.White,
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    // Board Selector
                    Column {
                        Text(
                            text = "Select Education Board",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            boards.forEach { b ->
                                val isSelected = selectedBoard == b
                                GlassCard(
                                    modifier = Modifier.weight(1f),
                                    borderGlow = isSelected,
                                    glowColor = TealGlow,
                                    onClick = { onBoardSelected(b) }
                                ) {
                                    Text(
                                        text = if (b == "CBSE") "CBSE (NCERT)" else "BSEB (Bihar Board)",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = if (isSelected) TealGlow else Color.White,
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Language Selector
                    Column {
                        Text(
                            text = "Default Test Language",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val langOptions = listOf("en" to "English", "hi" to "Hindi (हिंदी)")
                            langOptions.forEach { (code, label) ->
                                val isSelected = selectedLanguage == code
                                GlassCard(
                                    modifier = Modifier.weight(1f),
                                    borderGlow = isSelected,
                                    glowColor = TealGlow,
                                    onClick = { selectedLanguage = code }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = if (isSelected) TealGlow else Color.White,
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    GlassButton(
                        text = "Start Practice",
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_button"),
                        onClick = {
                            if (name.isBlank()) {
                                errorMessage = "Please enter your name to proceed."
                            } else {
                                userViewModel.saveUser(
                                    name = name,
                                    studentClass = selectedClass,
                                    board = selectedBoard,
                                    language = selectedLanguage
                                )
                                onLoginSuccess()
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
