package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.engine.AssetPipelineState
import com.example.engine.DynamicQualityState
import com.example.engine.LiveTelemetryState
import com.example.ui.ActiveGameUiState
import com.example.ui.components.TelemetryHudStrip
import com.example.ui.components.ZekiRobot3DCanvas
import com.example.ui.components.tvFocusRing
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldOk

@Composable
fun GamePlayerScreen(
    game: ActiveGameUiState,
    quality: DynamicQualityState,
    telemetry: LiveTelemetryState,
    assetState: AssetPipelineState,
    onAnswer: (Int) -> Unit,
    onRetry: () -> Unit,
    onReadAloud: () -> Unit,
    onToggleHint: () -> Unit,
    onNext: () -> Unit,
    onNextGame: (Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onExit() }

    val world = GameCatalog.worldById(game.packet.descriptor.worldId)
    val moodColor = when (game.isCorrect) {
        true -> EmeraldOk
        false -> AmberSecondary // Encouraging warm amber, never harsh red shame
        null -> MaterialTheme.colorScheme.primary
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onExit,
                modifier = Modifier.tvFocusRing().testTag("game_exit_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(game.packet.descriptor.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${world.title} • ${game.packet.descriptor.ageGroup.label} • Oyun #${game.packet.descriptor.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(
                onClick = onReadAloud,
                modifier = Modifier.tvFocusRing().testTag("game_read_aloud_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Soruyu sesli oku", tint = MaterialTheme.colorScheme.primary)
            }
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Text(
                    text = "${game.score} P",
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        TelemetryHudStrip(
            telemetry = telemetry,
            targetFps = quality.effectiveTargetFps,
            profileLabel = "${assetState.activeEntries.size} varlık",
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(10.dp))

        if (game.isLoadingAssets) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
                        Text("Oyun Modülü Yükleniyor", style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(
                            progress = { assetState.streamProgress.coerceIn(0.05f, 1f) },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                        Text("${(assetState.streamProgress * 100).toInt()}% • ${assetState.residentKb} KB", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Zeki 3D Animated Robot Companion
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, moodColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        ZekiRobot3DCanvas(
                            quality = quality,
                            isSpeaking = game.isZekiSpeaking,
                            moodColor = moodColor,
                            showHudBadge = false,
                            modifier = Modifier
                                .size(width = 104.dp, height = 86.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    game.isCorrect == true -> "Zeki çok mutlu!"
                                    game.isCorrect == false -> "Zeki seni destekliyor"
                                    game.isZekiSpeaking -> "Zeki konuşuyor…"
                                    else -> "Zeki yanında"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = moodColor,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(game.zekiMessage, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (game.isCompleted) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, EmeraldOk.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldOk, modifier = Modifier.size(54.dp))
                            Text("Harika Tamamladın!", style = MaterialTheme.typography.headlineSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                repeat(3) { idx ->
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (idx < game.earnedStars) AmberSecondary else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                            }
                            Text("Skor: ${game.score} Puan • Gelişim raporuna kaydedildi", style = MaterialTheme.typography.bodyMedium)
                            Button(
                                onClick = { onNextGame((game.packet.descriptor.id % GameCatalog.TOTAL_GAMES) + 1) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .tvFocusRing(RoundedCornerShape(14.dp))
                                    .testTag("game_next_module_button"),
                            ) {
                                Text("Sonraki Oyuna Geç (#${(game.packet.descriptor.id % 1000) + 1})")
                            }
                            OutlinedButton(
                                onClick = onExit,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .tvFocusRing(RoundedCornerShape(14.dp))
                                    .testTag("game_exit_purge_button"),
                            ) {
                                Text("Çık ve Belleği Boşalt")
                            }
                        }
                    }
                }
            } else {
                val question = game.packet.questions[game.currentIndex]
                val progress = (game.currentIndex + 1).toFloat() / game.packet.questions.size.toFloat()

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Soru ${game.currentIndex + 1}/${game.packet.questions.size} • ${question.mechanicTag}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text("Seri: ${game.streak}x", style = MaterialTheme.typography.labelMedium, color = AmberSecondary)
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                        )
                    }
                }

                // Memory Card Preview Phase!
                if (question.memoryPreviewSequence != null) {
                    item {
                        AnimatedVisibility(visible = game.showMemoryPreview) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Dikkatle Aklında Tut!", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text(
                                        text = question.memoryPreviewSequence,
                                        style = MaterialTheme.typography.displaySmall,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(question.prompt, style = MaterialTheme.typography.titleLarge)
                            if (game.showHint) {
                                Spacer(Modifier.height(10.dp))
                                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(10.dp)) {
                                    Text("İpucu: ${question.hint}", style = MaterialTheme.typography.bodySmall, color = AmberSecondary, modifier = Modifier.padding(10.dp))
                                }
                            }
                        }
                    }
                }

                items(question.options.size) { idx ->
                    val opt = question.options[idx]
                    val selected = game.selectedOptionIndex
                    val isRight = idx == question.correctIndex
                    val bgColor = when {
                        selected == null -> MaterialTheme.colorScheme.surfaceContainer
                        isRight -> EmeraldOk.copy(alpha = 0.22f)
                        selected == idx -> CrimsonAlert.copy(alpha = 0.18f)
                        else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
                    }
                    val borderColor = when {
                        selected == null -> MaterialTheme.colorScheme.outline
                        isRight -> EmeraldOk
                        selected == idx -> CrimsonAlert
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }
                    Surface(
                        onClick = { onAnswer(idx) },
                        enabled = selected == null,
                        color = bgColor,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .tvFocusRing(RoundedCornerShape(16.dp))
                            .testTag("game_option_$idx"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(color = borderColor.copy(alpha = 0.22f), shape = RoundedCornerShape(8.dp), modifier = Modifier.size(28.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" }, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(opt, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (game.selectedOptionIndex == null) {
                            OutlinedButton(
                                onClick = onToggleHint,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .tvFocusRing(RoundedCornerShape(14.dp))
                                    .testTag("game_hint_button"),
                            ) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (game.showHint) "İpucunu Gizle" else "Zeki'den İpucu Al")
                            }
                        } else {
                            if (game.isCorrect == false) {
                                OutlinedButton(
                                    onClick = onRetry,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .tvFocusRing(RoundedCornerShape(14.dp))
                                        .testTag("game_retry_button"),
                                ) {
                                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Tekrar Dene")
                                }
                            }
                            Button(
                                onClick = onNext,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .tvFocusRing(RoundedCornerShape(14.dp))
                                    .testTag("game_next_question_button"),
                            ) {
                                Text(if (game.currentIndex >= game.packet.questions.lastIndex) "Sonucu Gör" else "Sıradaki Soru")
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}
