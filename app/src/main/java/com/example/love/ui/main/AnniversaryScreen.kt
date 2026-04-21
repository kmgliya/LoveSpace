package com.example.love.ui.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.ui.theme.AccentPink
import com.example.love.ui.theme.LocalAppTheme

@Composable
fun AnniversaryScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val theme = LocalAppTheme.current
    val animBg by animateColorAsState(theme.screenBg, tween(600), label = "annivBg")
    Box(modifier = modifier.fillMaxSize().background(animBg)) {
        ThemedStarfield()
        NebulaGlow(theme.nebula2Color, Offset(0.5f, 0.2f), 0.5f)
        Column(modifier = Modifier.padding(20.dp)) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(theme.cardGradient, CircleShape)
                        .border(BorderStroke(1.dp, theme.cardBorder), CircleShape)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = theme.textPrimary, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(14.dp))
                Text("Годовщина", color = theme.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(32.dp))
            GlowCard(title = "ДАТА НАЧАЛА", accentColor = AccentPink) {
                Text("—", color = theme.textSecondary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

