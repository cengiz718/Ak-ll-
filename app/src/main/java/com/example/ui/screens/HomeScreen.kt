package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.ViewInAr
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AchievementBadge
import com.example.data.ContentHub
import com.example.data.EduWorld
import com.example.data.GameCatalog
import com.example.data.local.ChildProfileEntity
import com.example.data.local.GameProgressEntity
import com.example.data.local.SessionCheckpointEntity
import com.example.engine.AssetPipelineState
import com.example.engine.ChildDevelopmentReport
import com.example.engine.DynamicQualityState
import com.example.engine.LiveTelemetryState
import com.example.ui.components.MetricCardTile
import com.example.ui.components.TelemetryHudStrip
import com.example.ui.components.ZekiRobot3DCanvas
import com.example.ui.components.tvFocusRing
import com.example.ui.components.tvFocusableAction
import com.example.ui.screens.ExploreSection
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.AppThemeOption
import com.example.ui.theme.CoralWarn
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.VioletAccent

@Composable
fun HomeScreen(
    activeChild: ChildProfileEntity,
    developmentReport: ChildDevelopmentReport,
    simpleModeEnabled: Boolean,
    quality: DynamicQualityState,
    telemetry: LiveTelemetryState,
    assetState: AssetPipelineState,
    checkpoint: SessionCheckpointEntity?,
    allProgress: List<GameProgressEntity>,
    completedCount: Int,
    totalStars: Int,
    totalScore: Int,
    bestStreak: Int,
    hasRunBenchmark: Boolean,
    soundEnabled: Boolean,
    activeTheme: AppThemeOption,
    factIndex: Int,
    homeZekiSpeaking: Boolean,
    homeZekiMood: String,
    onQuickPlay: () -> Unit,
    onRandomChallenge: () -> Unit,
    onResumeCheckpoint: () -> Unit,
    onOpenWorld: (String) -> Unit,
    onOpenParent: () -> Unit,
    onOpenPerf: () -> Unit,
    onOpenAiTeacher: () -> Unit,
    onOpenWorkshop: () -> Unit,
    onOpenTeacherPanel: () -> Unit,
    onOpenExplore: (ExploreSection) -> Unit,
    onOpenCatalog: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectTheme: (AppThemeOption) -> Unit,
    onPokeZeki: () -> Unit,
    onPrevFact: () -> Unit,
    onNextFact: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val badges = ContentHub.computeBadges(
        progress = allProgress,
        totalStars = totalStars,
        totalScore = totalScore,
        hasRunBenchmark = hasRunBenchmark,
        totalPurgedAssets = assetState.totalPurgedSinceStart,
        bestStreak = bestStreak,
    )
    val unlockedBadgesCount = badges.count { it.unlocked }
    val missions = ContentHub.computeDailyMissions(
        completedCount = completedCount,
        bestStreak = bestStreak,
        hasRunBenchmark = hasRunBenchmark,
    )
    val fact = ContentHub.factCards[factIndex % ContentHub.factCards.size]

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Brand Logo Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val logoPreview = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.ic_robot_fg_asset)
                    } else {
                        null
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                        color = Color(0xFF0D1424),
                        modifier = Modifier.size(44.dp),
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_robot_fg_asset,
                            contentDescription = stringResource(R.string.app_name),
                            placeholder = logoPreview,
                            error = logoPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "3D Çocuk Gelişim Platformu",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .tvFocusableAction(shape = RoundedCornerShape(12.dp)) { onOpenParent() }
                        .testTag("home_active_child_chip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChildCare,
                            contentDescription = "Aktif çocuk profili",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${activeChild.name} • ${activeChild.age}y",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Gentle Break Reminder when nearing daily screen-time limit
        if (developmentReport.shouldRecommendBreak) {
            item {
                Surface(
                    color = AmberSecondary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AmberSecondary.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PauseCircle,
                            contentDescription = "Mola önerisi",
                            tint = AmberSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "${activeChild.name} için kısa bir mola zamanı! Günlük hedef süreye yaklaşıldı.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Telemetry strip (hidden in simple mode for younger kids) + quick Sound FX toggle
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (!simpleModeEnabled) {
                    TelemetryHudStrip(
                        telemetry = telemetry,
                        targetFps = quality.effectiveTargetFps,
                        profileLabel = quality.baseProfile.shortName,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .tvFocusableAction(shape = RoundedCornerShape(14.dp)) { onOpenPerf() }
                            .testTag("home_telemetry_strip"),
                    )
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Basit Mod • ${activeChild.name} için sade ekran",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .size(48.dp)
                        .tvFocusableAction(shape = RoundedCornerShape(14.dp)) { onToggleSound() }
                        .testTag("home_sound_toggle"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = "Ses efektleri",
                            tint = if (soundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // Hero Banner (strict 16:9 aspect ratio on phone, comfortable max height on tablet/TV)
        item {
            HeroBannerCard(
                profileName = quality.baseProfile.displayName,
                ramLabel = telemetry.memorySnapshot?.let { "${it.deviceTotalMb} MB" } ?: "RAM",
                onQuickPlay = onQuickPlay,
                onRandomChallenge = onRandomChallenge,
            )
        }

        // Crash / Session Recovery Banner
        if (checkpoint != null) {
            item {
                val world = GameCatalog.worldById(checkpoint.worldId)
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .tvFocusableAction(shape = RoundedCornerShape(18.dp)) { onResumeCheckpoint() }
                        .testTag("resume_checkpoint_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Restore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.hero_resume),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                text = "Oyun #${checkpoint.gameId} • ${world.title} (${checkpoint.questionIndex + 1}/${checkpoint.totalQuestions})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }

        // 10-Module Platform Shortcuts (Robot Öğretmen, Oyunlar, 20 Akademi, 3D Şehir, Hikâyeler, Ekransız, Değerlendirme, Atölye, Öğretmen, Veli)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Eğitim Dünyaları ve Modüller",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                val shortcuts = listOf(
                    Triple("Zeki AI", CyanPrimary) { onOpenAiTeacher() },
                    Triple("1000 Oyun", AmberSecondary) { onOpenCatalog() },
                    Triple("20 Akademi", VioletAccent) { onOpenExplore(ExploreSection.ACADEMIES) },
                    Triple("3D Şehir", EmeraldOk) { onOpenExplore(ExploreSection.CITY) },
                    Triple("8 Dünya", CyanPrimary) { onOpenExplore(ExploreSection.WORLDS) },
                    Triple("Hikâyeler", CoralWarn) { onOpenExplore(ExploreSection.STORIES) },
                    Triple("Atölye", AmberSecondary) { onOpenWorkshop() },
                    Triple("Değerlendirme", VioletAccent) { onOpenExplore(ExploreSection.ASSESSMENT) },
                    Triple("Ekransız", EmeraldOk) { onOpenExplore(ExploreSection.SCREEN_FREE) },
                    Triple("Öğretmen", CyanPrimary) { onOpenTeacherPanel() },
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(shortcuts) { (label, accent, action) ->
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .tvFocusableAction(shape = RoundedCornerShape(14.dp)) { action() }
                                .testTag("home_shortcut_$label"),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }
        }

        // Personalized Daily Study Plan Preview ("Bugünün Programı")
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Bugünün Programı (${activeChild.name})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .tvFocusableAction(shape = RoundedCornerShape(8.dp)) { onOpenParent() }
                                .testTag("home_open_parent_plan"),
                        ) {
                            Text(
                                text = "Tümü",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        developmentReport.dailyPlan.take(3).forEach { block ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .tvFocusableAction(shape = RoundedCornerShape(14.dp)) { onOpenWorld(block.targetWorldId) }
                                    .testTag("plan_block_${block.domainId}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = block.domainTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${block.suggestedMinutes} dk",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = block.suggestedDifficultyLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Theme Picker (6 rich palettes!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Tema Koleksiyonu (${AppThemeOption.entries.size} Tema)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AppThemeOption.entries, key = { it.key }) { theme ->
                        val isSelected = theme == activeTheme
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .tvFocusableAction(shape = RoundedCornerShape(14.dp)) { onSelectTheme(theme) }
                                .testTag("theme_chip_${theme.key}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(theme.swatchPrimary, theme.swatchSecondary)
                                            )
                                        )
                                        .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                                )
                                Text(
                                    text = theme.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive Zeki 3D Robot Viewport (tap/OK button to poke + burst FX + sound!)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .tvFocusableAction(shape = RoundedCornerShape(22.dp)) { onPokeZeki() }
                    .testTag("home_zeki_interactive_card"),
            ) {
                Column {
                    ZekiRobot3DCanvas(
                        quality = quality,
                        isSpeaking = homeZekiSpeaking,
                        moodColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2.1f)
                            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Zeki 3D Canlı Motor",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = homeZekiMood,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            color = if (quality.degradationStep == 0) EmeraldOk.copy(alpha = 0.18f) else AmberSecondary.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = if (quality.degradationStep == 0) "Nominal" else "DQS-${quality.degradationStep}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (quality.degradationStep == 0) EmeraldOk else AmberSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }

        // Compact Progress Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricCardTile(
                    label = "Modüller",
                    value = "$completedCount",
                    sublabel = "/ 1000 oyun",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricCardTile(
                    label = "Yıldız",
                    value = "$totalStars",
                    sublabel = "Rozet: $unlockedBadgesCount/${badges.size}",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                MetricCardTile(
                    label = "En İyi Seri",
                    value = "${bestStreak}x",
                    sublabel = "$totalScore puan",
                    accent = EmeraldOk,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Interactive Trivia Fact Card ("Biliyor muydun? — 24 Zengin Kart")
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Biliyor muydun? (${fact.category})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Text(
                            text = "${factIndex + 1} / ${ContentHub.factCards.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AnimatedContent(
                        targetState = fact,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInHorizontally { it / 6 }) togetherWith
                                (fadeOut(tween(180)) + slideOutHorizontally { -it / 6 })
                        },
                        label = "fact_card_anim",
                    ) { item ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = item.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        IconButton(
                            onClick = onPrevFact,
                            modifier = Modifier.tvFocusRing(CircleShape).testTag("fact_prev_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Önceki bilgi")
                        }
                        IconButton(
                            onClick = onNextFact,
                            modifier = Modifier.tvFocusRing(CircleShape).testTag("fact_next_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Sonraki bilgi")
                        }
                    }
                }
            }
        }

        // Daily Missions Panel
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Günlük Görevler", style = MaterialTheme.typography.titleSmall)
                    }
                    missions.forEach { m ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = if (m.done) Icons.Rounded.CheckCircle else Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (m.done) EmeraldOk else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(m.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Text(
                                    text = "${m.current}/${m.target}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (m.done) EmeraldOk else MaterialTheme.colorScheme.primary,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (m.current.toFloat() / m.target.toFloat()).coerceIn(0f, 1f) },
                                color = if (m.done) EmeraldOk else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                        }
                    }
                }
            }
        }

        // Achievement Badges Horizontal Carousel (14 Badges!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Başarım Rozetleri ($unlockedBadgesCount/${badges.size})",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(badges, key = { it.id }) { badge ->
                        AchievementBadgeCard(badge = badge)
                    }
                }
            }
        }

        // Worlds Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.worlds_section_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "İsteğe bağlı yüklenir",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // Adaptive Worlds Grid (1 column on phone, 2 columns on tablet/Android TV!)
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val twoColumns = maxWidth >= 560.dp
                if (twoColumns) {
                    val rows = GameCatalog.worlds.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowWorlds ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowWorlds.forEach { world ->
                                    WorldShowcaseCard(
                                        world = world,
                                        onClick = { onOpenWorld(world.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (rowWorlds.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GameCatalog.worlds.forEach { world ->
                            WorldShowcaseCard(
                                world = world,
                                onClick = { onOpenWorld(world.id) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun HeroBannerCard(
    profileName: String,
    ramLabel: String,
    onQuickPlay: () -> Unit,
    onRandomChallenge: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_robot_hero)
    } else {
        null
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        color = MidnightBg,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_robot_hero,
                contentDescription = stringResource(R.string.cd_zeki_robot),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MidnightBg.copy(alpha = 0.94f),
                                MidnightBg.copy(alpha = 0.62f),
                                Color.Transparent,
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.76f)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "$profileName • $ramLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Text(
                    text = stringResource(R.string.hero_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onQuickPlay,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .tvFocusRing(RoundedCornerShape(12.dp))
                            .testTag("hero_quick_play_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.hero_quick_play), style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onRandomChallenge,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .tvFocusRing(RoundedCornerShape(12.dp))
                            .testTag("hero_random_play_button"),
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sürpriz", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementBadgeCard(badge: AchievementBadge) {
    val accent = when (badge.colorKey) {
        "amber" -> AmberSecondary
        "cyan" -> CyanPrimary
        "violet" -> VioletAccent
        "emerald" -> EmeraldOk
        else -> CoralWarn
    }
    Surface(
        color = if (badge.unlocked) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (badge.unlocked) 1.5.dp else 1.dp,
            color = if (badge.unlocked) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        ),
        modifier = Modifier.width(142.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (badge.unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Star,
                    contentDescription = null,
                    tint = if (badge.unlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "${badge.progressCurrent}/${badge.progressTarget}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (badge.unlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WorldShowcaseCard(
    world: EduWorld,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = when (world.badgeColorKey) {
        "amber" -> AmberSecondary
        "cyan" -> CyanPrimary
        "violet" -> VioletAccent
        "emerald" -> EmeraldOk
        else -> CoralWarn
    }
    val previewPainter = if (LocalInspectionMode.current && world.drawableRes != null) {
        painterResource(world.drawableRes)
    } else {
        null
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .tvFocusableAction(shape = RoundedCornerShape(20.dp)) { onClick() }
            .testTag("world_card_${world.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accent.copy(alpha = 0.30f), MidnightBg)
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (world.drawableRes != null) {
                    AsyncImage(
                        model = world.drawableRes,
                        contentDescription = world.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    val icon = when (world.id) {
                        "memory" -> Icons.Rounded.Psychology
                        "attention" -> Icons.Rounded.Visibility
                        "word" -> Icons.Rounded.Translate
                        "visual" -> Icons.Rounded.GridView
                        "creativity" -> Icons.Rounded.Brush
                        "problem" -> Icons.Rounded.Extension
                        "sel" -> Icons.Rounded.Favorite
                        "spatial" -> Icons.Rounded.ViewInAr
                        "coding" -> Icons.Rounded.Code
                        "life" -> Icons.Rounded.SelfImprovement
                        "finance" -> Icons.Rounded.Savings
                        else -> Icons.Rounded.AutoAwesome
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = world.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = world.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "${world.count} oyun • #${world.rangeStart}–${world.rangeEnd}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = "~${world.estimatedPacketKb} KB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}
