package com.example.love.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.example.love.R

/**
 * Модель данных для фоновой темы чата.
 */
data class ChatBackground(
    val id: String,
    val name: String,
    val previewRes: Int
)

@Composable
fun BackgroundSelectionScreen(
    onBack: () -> Unit,
    onApply: (String) -> Unit
) {
    val backgrounds = listOf(
        ChatBackground("default", "По умолчанию", R.drawable.bg_chat_default),
        ChatBackground("constellations", "Созвездия", R.drawable.bg_chat_constellations),
        ChatBackground("milky_way", "Млечный путь", R.drawable.bg_chat_milky_way),
        ChatBackground("glow", "Нежное сияние", R.drawable.bg_chat_glow)
    )

    var selectedId by remember { mutableStateOf("default") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1D141F))
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Шапка
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Оформление",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Выберите атмосферу для вашего общего чата. Фон изменится у обоих партнёров.",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 15.sp,
            lineHeight = 22.sp
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(backgrounds) { bg ->
                BackgroundOptionItem(
                    background = bg,
                    isSelected = bg.id == selectedId,
                    onSelect = { selectedId = bg.id }
                )
            }
        }

        Button(
            onClick = { onApply(selectedId) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(bottom = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7597)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Применить фон",
                color = Color(0xFF1D141F),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun BackgroundOptionItem(
    background: ChatBackground,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onSelect() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(0.6f)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 2.dp,
                    color = if (isSelected) Color(0xFFFF7597) else Color.Transparent,
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Image(
                painter = painterResource(id = background.previewRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            ChatBubblesOverlay()

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .size(28.dp)
                        .background(Color(0xFFFF7597), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color(0xFF1D141F),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = background.name,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
            fontSize = 15.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun ChatBubblesOverlay() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 60.dp, height = 18.dp)
                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.End)
                .size(width = 50.dp, height = 18.dp)
                .background(Color(0xFFFF7597).copy(alpha = 0.6f), RoundedCornerShape(8.dp))
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
        )
    }
}

