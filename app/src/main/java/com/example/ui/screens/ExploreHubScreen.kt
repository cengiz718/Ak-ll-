package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.InteractiveStory
import com.example.data.PlatformContent
import com.example.data.local.ScreenFreeLogEntity
import com.example.data.local.StoryProgressEntity
import com.example.ui.components.tvFocusRing
import com.example.ui.components.tvFocusableAction
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarn
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.VioletAccent
import kotlin.math.roundToInt

enum class ExploreSection(val label: String) {
    CITY("3D Şehir"),
    ACADEMIES("20 Akademi"),
    WORLDS("8 Dünya"),
    ASSESSMENT("Değerlendirme"),
    STORIES("Hikâyeler"),
    SCREEN_FREE("Ekransız"),
}

private fun accentColor(key: String): Color = when (key) {
    "amber" -> AmberSecondary
    "cyan" -> CyanPrimary
    "violet" -> VioletAccent
    "emerald" -> EmeraldOk
    else -> CoralWarn
}

@Composable
fun ExploreHubScreen(
    totalStars: Int,
    initialSection: ExploreSection = ExploreSection.CITY,
    screenFreeLogs: List<ScreenFreeLogEntity>,
    storyProgress: List<StoryProgressEntity>,
    onOpenWorld: (String) -> Unit,
    onStartAssessment: (String, Int) -> Unit,
    onOpenAiTeacher: () -> Unit,
    onOpenWorkshop: () -> Unit,
    onReadStoryAloud: (String) -> Unit,
    onCompleteStory: (String, Int) -> Unit,
    onToggleScreenFree: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSection by remember(initialSection) { mutableStateOf(initialSection) }
    var activeStory by remember { mutableStateOf<InteractiveStory?>(null) }
    var storyPageIdx by remember { mutableIntStateOf(0) }

    val screenFreeMap = remember(screenFreeLogs) { screenFreeLogs.associate { it.activityId to it.completed } }
    val completedStoryIds = remember(storyProgress) { storyProgress.filter { it.completed }.map { it.storyId }.toSet() }

    if (activeStory != null) {
        val story = activeStory!!
        val safePage = storyPageIdx.coerceIn(0, story.pages.lastIndex)
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { activeStory = null; storyPageIdx = 0 }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(story.title, style = MaterialTheme.typography.titleLarge)
                    Text("${story.ageLabel} • ${story.theme}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { onReadStoryAloud(story.pages[safePage]) }) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Sayfayı sesli oku", tint = MaterialTheme.colorScheme.primary)
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, accentColor(story.colorKey).copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Sayfa ${safePage + 1} / ${story.pages.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor(story.colorKey),
                    )
                    Text(
                        text = story.pages[safePage],
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (safePage == story.pages.lastIndex) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text(
                                text = "Birlikte Düşünelim: ${story.reflectionQuestion}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    } else {
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { if (safePage > 0) storyPageIdx = safePage - 1 },
                    enabled = safePage > 0,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Önceki")
                }
                Button(
                    onClick = {
                        if (safePage < story.pages.lastIndex) {
                            storyPageIdx = safePage + 1
                        } else {
                            onCompleteStory(story.id, safePage)
                            activeStory = null
                            storyPageIdx = 0
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (safePage < story.pages.lastIndex) "Sonraki" else "Hikâyeyi Bitir")
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Keşfet ve Akademiler", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "3D Şehir • 20 Akademi • 8 Dünya • Hikâyeler",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Surface(
                    color = AmberSecondary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(16.dp))
                        Text("$totalStars", style = MaterialTheme.typography.labelLarge, color = AmberSecondary)
                    }
                }
            }
        }

        // Quick jump buttons to AI Teacher & Creative Workshop
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .tvFocusableAction(shape = RoundedCornerShape(16.dp)) { onOpenAiTeacher() }
                        .testTag("explore_open_ai_teacher"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.SmartToy, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Column {
                            Text("Zeki AI", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Soru sor & öğren", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                        }
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .tvFocusableAction(shape = RoundedCornerShape(16.dp)) { onOpenWorkshop() }
                        .testTag("explore_open_workshop"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        Column {
                            Text("Atölye", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text("Çiz, yaz, üret", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }

        // Section Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExploreSection.entries, key = { it.name }) { sec ->
                    val selected = sec == selectedSection
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSection = sec },
                        label = { Text(sec.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier
                            .tvFocusRing(RoundedCornerShape(10.dp))
                            .testTag("explore_tab_${sec.name}"),
                    )
                }
            }
        }

        when (selectedSection) {
            ExploreSection.CITY -> {
                item {
                    SmartCityInteractiveMap(
                        totalStars = totalStars,
                        onOpenBuilding = { b -> onOpenWorld(b.targetWorldId) },
                    )
                }
                items(PlatformContent.cityBuildings, key = { it.id }) { b ->
                    val unlocked = totalStars >= b.requiredStars
                    val accent = accentColor(b.colorKey)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (unlocked) accent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .tvFocusableAction(shape = RoundedCornerShape(16.dp)) {
                                if (unlocked) onOpenWorld(b.targetWorldId)
                            }
                            .testTag("city_building_${b.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = accent.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (unlocked) Icons.Rounded.LocationCity else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (unlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(b.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (unlocked) "${b.district} • Açık" else "${b.requiredStars} yıldız ile açılır",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (unlocked) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = accent)
                            }
                        }
                    }
                }
            }

            ExploreSection.ACADEMIES -> {
                items(PlatformContent.academies, key = { it.id }) { ac ->
                    val unlocked = totalStars >= ac.requiredStars
                    val accent = accentColor(ac.colorKey)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (unlocked) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .tvFocusableAction(shape = RoundedCornerShape(16.dp)) {
                                if (unlocked) onOpenWorld(ac.targetWorldId)
                            }
                            .testTag("academy_${ac.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = accent.copy(alpha = 0.16f),
                                shape = CircleShape,
                                modifier = Modifier.size(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${ac.number}", style = MaterialTheme.typography.titleSmall, color = accent)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ac.title, style = MaterialTheme.typography.titleSmall)
                                Text(ac.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (unlocked) "Beceri: ${ac.extraFocus}" else "${ac.requiredStars} yıldız gerekiyor",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) accent else CoralWarn,
                                )
                            }
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.School else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (unlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            ExploreSection.WORLDS -> {
                items(PlatformContent.discoveryWorlds, key = { it.id }) { w ->
                    val unlocked = totalStars >= w.requiredStars
                    val accent = accentColor(w.colorKey)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = if (unlocked) 0.5f else 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .tvFocusableAction(shape = RoundedCornerShape(18.dp)) {
                                if (unlocked) onOpenWorld(w.targetWorldId)
                            }
                            .testTag("discovery_world_${w.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = accent.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(46.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (unlocked) Icons.Rounded.Public else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = accent,
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(w.title, style = MaterialTheme.typography.titleMedium)
                                Text(w.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = if (unlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            ExploreSection.ASSESSMENT -> {
                item {
                    Text(
                        text = "Bu değerlendirmeler zekâ testi veya tanı değildir; geçmiş performansla karşılaştırmalı öğrenme desteği sağlar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(PlatformContent.assessmentModes, key = { it.id }) { m ->
                    val accent = accentColor(m.badgeColorKey)
                    val w = GameCatalog.worldById(m.targetWorldId)
                    val gameId = (w.rangeStart + m.sampleGameOffset).coerceIn(w.rangeStart, w.rangeEnd)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .tvFocusableAction(shape = RoundedCornerShape(16.dp)) {
                                onStartAssessment(m.targetWorldId, gameId)
                            }
                            .testTag("assessment_${m.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Assignment, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.title, style = MaterialTheme.typography.titleSmall)
                                Text(m.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = accent)
                        }
                    }
                }
            }

            ExploreSection.STORIES -> {
                items(PlatformContent.stories, key = { it.id }) { st ->
                    val done = st.id in completedStoryIds
                    val accent = accentColor(st.colorKey)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .tvFocusableAction(shape = RoundedCornerShape(16.dp)) {
                                activeStory = st
                                storyPageIdx = 0
                            }
                            .testTag("story_${st.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = if (done) EmeraldOk else accent,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.title, style = MaterialTheme.typography.titleSmall)
                                Text("${st.ageLabel} • ${st.theme}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(if (done) "Okundu" else "Oku", style = MaterialTheme.typography.labelMedium, color = if (done) EmeraldOk else accent)
                        }
                    }
                }
            }

            ExploreSection.SCREEN_FREE -> {
                items(PlatformContent.screenFreeActivities, key = { it.id }) { act ->
                    val checked = screenFreeMap[act.id] == true
                    val accent = accentColor(act.colorKey)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (checked) EmeraldOk.copy(alpha = 0.6f) else accent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleScreenFree(act.id, it) },
                                modifier = Modifier.testTag("screen_free_cb_${act.id}"),
                            )
                            Spacer(Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                    Text(act.title, style = MaterialTheme.typography.titleSmall)
                                }
                                Text("${act.category} • ${act.durationMinutes} dk • Malzeme: ${act.materials}", style = MaterialTheme.typography.labelSmall, color = accent)
                                Text(act.instructions, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun SmartCityInteractiveMap(
    totalStars: Int,
    onOpenBuilding: (com.example.data.SmartCityBuilding) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.45f),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0E2942), Color(0xFF12363A), Color(0xFF0E2438))
                    )
                )
        ) {
            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Stylized 3D-feel roads & park plazas
                drawRoundRect(
                    color = Color(0xFF1E3A5F).copy(alpha = 0.7f),
                    topLeft = Offset(0f, size.height * 0.34f),
                    size = Size(size.width, size.height * 0.08f),
                )
                drawRoundRect(
                    color = Color(0xFF1E3A5F).copy(alpha = 0.7f),
                    topLeft = Offset(0f, size.height * 0.62f),
                    size = Size(size.width, size.height * 0.07f),
                )
                drawRoundRect(
                    color = Color(0xFF1E3A5F).copy(alpha = 0.7f),
                    topLeft = Offset(size.width * 0.30f, 0f),
                    size = Size(size.width * 0.06f, size.height),
                )
                drawRoundRect(
                    color = Color(0xFF1E3A5F).copy(alpha = 0.7f),
                    topLeft = Offset(size.width * 0.62f, 0f),
                    size = Size(size.width * 0.06f, size.height),
                )
                // Green parks
                drawRoundRect(
                    color = EmeraldOk.copy(alpha = 0.22f),
                    topLeft = Offset(size.width * 0.06f, size.height * 0.44f),
                    size = Size(size.width * 0.22f, size.height * 0.16f),
                    cornerRadius = CornerRadius(18f, 18f),
                )
            }

            PlatformContent.cityBuildings.forEach { b ->
                val unlocked = totalStars >= b.requiredStars
                val accent = accentColor(b.colorKey)
                val x = (b.xFraction * wPx).roundToInt() - 42
                val y = (b.yFraction * hPx).roundToInt() - 28
                Surface(
                    color = if (unlocked) accent.copy(alpha = 0.90f) else Color(0xFF334155).copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .offset { IntOffset(x.coerceAtLeast(4), y.coerceAtLeast(4)) }
                        .clip(RoundedCornerShape(10.dp))
                        .tvFocusableAction(shape = RoundedCornerShape(10.dp)) {
                            if (unlocked) onOpenBuilding(b)
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.Explore else Icons.Rounded.Lock,
                            contentDescription = b.title,
                            tint = Color(0xFF0B1020),
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = b.title.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF0B1020),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
