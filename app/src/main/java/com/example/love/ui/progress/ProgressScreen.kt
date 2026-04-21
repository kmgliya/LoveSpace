package com.example.love.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.data.model.RelationshipStage
import com.example.love.data.repository.ProgressRepository
import com.example.love.data.repository.constellationColor
import com.example.love.data.repository.constellationName
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import com.example.love.ui.program.StarfieldBackground

@Composable
fun ProgressScreen(
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    onOpenProgram: (RelationshipStage) -> Unit = {},
    currentStageFromApp: RelationshipStage? = null,
) {
    val context = LocalContext.current
    val viewModel: ProgressViewModel = remember(currentStageFromApp) {
        ProgressViewModel(
            progressRepository = ProgressRepository(context),
            initialStage = currentStageFromApp ?: RelationshipStage.SPARK
        )
    }

    val stages by viewModel.allStagesProgress.collectAsState()
    val currentStage by viewModel.currentStage.collectAsState()
    val stageColor = Color(currentStage.constellationColor())
    val constellationTitle = currentStage.constellationName()

    var selectedTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
    ) {
        StarfieldBackground()

        Column(modifier = Modifier.fillMaxSize()) {

            // --- ШАПКА ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 16.dp, bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Назад",
                                tint = Color.White
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "✦ $constellationTitle",
                            style = MaterialTheme.typography.labelMedium,
                            color = stageColor,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${currentStage.emoji} ${currentStage.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(Modifier.weight(1f).height(1.dp).background(stageColor.copy(alpha = 0.3f)))
                    Text("  ✦  ", color = stageColor, fontSize = 12.sp)
                    Box(Modifier.weight(1f).height(1.dp).background(stageColor.copy(alpha = 0.3f)))
                }

                Spacer(modifier = Modifier.height(12.dp))

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White.copy(alpha = 0.04f),
                    contentColor = stageColor,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = stageColor
                        )
                    },
                    divider = {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "✦ Созвездие",
                                color = if (selectedTab == 0) stageColor else Color.White.copy(alpha = 0.4f),
                                fontSize = 13.sp,
                                fontWeight = if (selectedTab == 0) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                "✦ Путь пары",
                                color = if (selectedTab == 1) stageColor else Color.White.copy(alpha = 0.4f),
                                fontSize = 13.sp,
                                fontWeight = if (selectedTab == 1) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // --- КОНТЕНТ ---
            when (selectedTab) {
                0 -> {
                    val tasks = viewModel.tasksForCurrentStage()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                            .padding(top = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Выполняйте практики вместе.\nЗажигайте звёзды вашего пути.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        ConstellationCanvas(
                            tasks = tasks,
                            stage = currentStage,
                            stageColor = stageColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        items(stages) { sp ->
                            val index = RelationshipStage.values().indexOf(sp.stage)
                            val currentIndex = RelationshipStage.values().indexOf(currentStage)
                            val isCompleted = index < currentIndex || sp.isCompleted
                            val isCurrent = sp.stage == currentStage
                            val isFuture = index > currentIndex && !isCompleted

                            StageJourneyItem(
                                stageProgress = sp,
                                isCurrent = isCurrent,
                                isCompleted = isCompleted,
                                isFuture = isFuture,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { stageClicked -> onOpenProgram(stageClicked) }
                            )

                            if (sp.stage != stages.lastOrNull()?.stage) {
                                Box(
                                    modifier = Modifier
                                        .padding(start = 28.dp)
                                        .width(1.dp)
                                        .height(24.dp)
                                        .background(
                                            if (isCompleted) Color(sp.stage.constellationColor()).copy(alpha = 0.5f)
                                            else Color.White.copy(alpha = 0.1f)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}