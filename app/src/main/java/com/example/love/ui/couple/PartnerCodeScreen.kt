package com.example.love.ui.couple

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.ui.common.ErrorWithRetry
import com.example.love.ui.main.NebulaGlow
import com.example.love.ui.main.ThemedStarfield
import com.example.love.ui.theme.AccentPink
import com.example.love.ui.theme.AccentPurple
import com.example.love.ui.theme.AccentTeal
import com.example.love.ui.theme.LocalAppTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun PartnerCodeScreen(
    myCode: String,
    onBack: () -> Unit,
    onSendCode: () -> Unit,
    onConnect: (code: String) -> Unit,
    errorMessage: String? = null,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var partnerCode by rememberSaveable { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(theme.screenBg)
    )  {
        ThemedStarfield()
        NebulaGlow(theme.nebula1Color, Offset(0.2f, 0.1f), 0.35f)
        NebulaGlow(theme.nebula2Color, Offset(0.85f, 0.7f), 0.28f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // ── Назад ──────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(theme.cardGradient, CircleShape)
                        .border(BorderStroke(1.dp, theme.cardBorder), CircleShape)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = theme.textPrimary, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Подключение", color = theme.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Найдите вашу звезду", color = theme.textSecondary, fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(32.dp))

            // ── Иконка созвездия ────────────────────────────────
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            Brush.linearGradient(listOf(AccentPink.copy(0.15f), AccentPurple.copy(0.1f))),
                            CircleShape
                        )
                        .border(BorderStroke(1.dp, AccentPink.copy(0.3f)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✦", fontSize = 28.sp, color = AccentPink)
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Два созвездия — одна орбита",
                color = theme.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Поделитесь кодом или введите код партнёра,\nчтобы начать совместный путь",
                color = theme.textSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(32.dp))

            // ── Блок: МОЙ КОД ──────────────────────────────────
            SectionLabel("ВАШ КОД")
            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.cardGradient, RoundedCornerShape(20.dp))
                    .border(
                        BorderStroke(1.dp, Brush.horizontalGradient(listOf(AccentPink.copy(0.3f), AccentPurple.copy(0.2f)))),
                        RoundedCornerShape(20.dp)
                    )
            ) {
                // Цветная черта
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(listOf(AccentPink.copy(0.7f), Color.Transparent)),
                            RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        )
                )
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Отправьте партнёру", color = theme.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))

                    // Сам код — крупно
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (theme.isDark) Color.White.copy(0.04f) else AccentPurple.copy(0.06f),
                                RoundedCornerShape(12.dp)
                            )
                            .border(BorderStroke(1.dp, AccentPurple.copy(0.15f)), RoundedCornerShape(12.dp))
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = myCode.chunked(3).joinToString(" "), // "ABC DEF" — читаемость
                            color = AccentPink,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Две кнопки рядом
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Копировать
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    brush = if (copied) SolidColor(AccentTeal.copy(0.15f)) else theme.cardGradient,
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    BorderStroke(1.dp, if (copied) AccentTeal.copy(0.4f) else theme.cardBorder),
                                    RoundedCornerShape(12.dp)
                                )
                                .clip(RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            TextButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(myCode))
                                    copied = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    Icons.Outlined.ContentCopy,
                                    null,
                                    tint = if (copied) AccentTeal else theme.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (copied) "Скопировано" else "Копировать",
                                    color = if (copied) AccentTeal else theme.textSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        // Поделиться
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    Brush.linearGradient(listOf(AccentPink, Color(0xFFFF9A6C))),
                                    RoundedCornerShape(12.dp)
                                )
                                .clip(RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            TextButton(
                                onClick = {
                                    val text = "Присоединяйся! Код: $myCode\nlove://invite/$myCode"
                                    context.startActivity(
                                        Intent.createChooser(
                                            Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) },
                                            "Поделиться кодом"
                                        )
                                    )
                                    onSendCode()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Outlined.Share, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Поделиться", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Разделитель ─────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = theme.cardBorder)
                Text("  или  ", color = theme.textSecondary, fontSize = 12.sp)
                HorizontalDivider(modifier = Modifier.weight(1f), color = theme.cardBorder)
            }

            Spacer(Modifier.height(20.dp))

            // ── Блок: КОД ПАРТНЁРА ─────────────────────────────
            SectionLabel("КОД ПАРТНЁРА")
            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.cardGradient, RoundedCornerShape(20.dp))
                    .border(
                        BorderStroke(1.dp, Brush.horizontalGradient(listOf(AccentTeal.copy(0.3f), AccentPurple.copy(0.2f)))),
                        RoundedCornerShape(20.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(listOf(AccentTeal.copy(0.7f), Color.Transparent)),
                            RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        )
                )
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Введите код вашего партнёра", color = theme.textSecondary, fontSize = 12.sp)

                    if (errorMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        ErrorWithRetry(message = errorMessage, onRetry = { onRetry?.invoke() ?: Unit })
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = partnerCode,
                        onValueChange = { partnerCode = it.uppercase().take(8) },
                        placeholder = { Text("Введите код", color = theme.textSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(
                            color = theme.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp,
                            textAlign = TextAlign.Center
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,
                            unfocusedBorderColor = theme.cardBorder,
                            focusedTextColor = theme.textPrimary,
                            unfocusedTextColor = theme.textPrimary,
                            cursorColor = AccentTeal,
                            focusedContainerColor = AccentTeal.copy(0.05f),
                            unfocusedContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    // Кнопка подключить
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(
                                if (partnerCode.isNotBlank())
                                    Brush.linearGradient(listOf(AccentTeal, AccentPurple))
                                else
                                    Brush.linearGradient(listOf(theme.cardBorder, theme.cardBorder)),
                                RoundedCornerShape(12.dp)
                            )
                            .clip(RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(
                            onClick = { if (partnerCode.isNotBlank()) onConnect(partnerCode.trim()) },
                            enabled = partnerCode.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().fillMaxHeight()
                        ) {
                            Text(
                                "Подключиться ✦",
                                color = if (partnerCode.isNotBlank()) Color.White else theme.textSecondary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val theme = LocalAppTheme.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(3.dp).background(AccentPurple.copy(0.6f), CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(text, color = theme.textSecondary.copy(0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
    }
}