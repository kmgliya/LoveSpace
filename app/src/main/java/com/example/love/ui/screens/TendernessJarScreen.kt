package com.example.love.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Модель записки
data class JarNote(val id: Int, val text: String, val date: String)

@Composable
fun TendernessJarScreen(onBack: () -> Unit) {
    var notes by remember { mutableStateOf(listOf<JarNote>()) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color(0xFFF7F2FA),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF9D65FF),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить записку")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ШАПКА
            Box(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.background(Color.White, CircleShape).align(Alignment.CenterStart)
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = null)
                }
                Text(
                    text = "Записки нежности",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D1F2D)
                )
            }

            if (notes.isEmpty()) {
                // Заглушка
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 100.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Favorite, null, modifier = Modifier.size(64.dp), tint = Color(0xFFE8DDFF))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Банка пока пуста", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Напишите что-то тёплое для партнёра", fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center)
                }
            } else {
                // Список записок
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(notes.reversed()) { note ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(note.text, fontSize = 16.sp, color = Color(0xFF2D1F2D), lineHeight = 22.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(note.date, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    // Диалог добавления записки
    if (showAddDialog) {
        var newNoteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Color.White,
            title = { Text("Новая записка", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newNoteText,
                    onValueChange = { newNoteText = it },
                    placeholder = { Text("Я люблю тебя за то, что...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newNoteText.isNotBlank()) {
                            notes = notes + JarNote(notes.size, newNoteText, "Только что")
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9D65FF))
                ) { Text("Бросить в банку") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Отмена", color = Color.Gray) }
            }
        )
    }
}