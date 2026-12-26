package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkshopCreationEntity
import com.example.ui.components.tvFocusRing
import com.example.ui.components.tvFocusableAction
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarn
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.VioletAccent

private enum class WorkshopMode(val label: String, val typeKey: String) {
    DRAW("Çizim", "DRAWING"),
    STORY("Hikâye", "STORY"),
    ROBOT("Robot Tasarla", "ROBOT"),
    RHYTHM("Müzik Ritmi", "RHYTHM"),
    MATH("Soru Yaz", "MATH_PROBLEM"),
}

private data class DrawStroke(val color: Color, val points: List<Offset>)

@Composable
fun WorkshopScreen(
    creations: List<WorkshopCreationEntity>,
    onSaveCreation: (type: String, title: String, content: String) -> Unit,
    onDeleteCreation: (Long) -> Unit,
    onPlayBeatTone: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }
    var mode by remember { mutableStateOf(WorkshopMode.DRAW) }

    // Drawing state
    val palette = listOf(CyanPrimary, AmberSecondary, EmeraldOk, CoralWarn, VioletAccent, Color.White)
    var activeColorIdx by remember { mutableIntStateOf(0) }
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var drawingTitle by remember { mutableStateOf("Renkli Çizimim") }

    // Story & Math state
    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }

    // Robot designer state
    var robotName by remember { mutableStateOf("Mini Zeki") }
    var headColorIdx by remember { mutableIntStateOf(0) }
    var eyeColorIdx by remember { mutableIntStateOf(1) }

    // Music rhythm beat pad state (8 steps)
    val beats = remember { mutableStateListOf(true, false, true, false, true, true, false, true) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack, modifier = Modifier.tvFocusRing()) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Üretim Atölyesi", style = MaterialTheme.typography.headlineSmall)
                    Text("Çiz, hikâye yaz, robot ve ritim tasarla", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WorkshopMode.entries, key = { it.name }) { m ->
                    FilterChip(
                        selected = m == mode,
                        onClick = { mode = m },
                        label = { Text(m.label) },
                        modifier = Modifier.tvFocusRing(RoundedCornerShape(10.dp)).testTag("workshop_tab_${m.name}"),
                    )
                }
            }
        }

        item {
            when (mode) {
                WorkshopMode.DRAW -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                palette.forEachIndexed { idx, col ->
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(col)
                                            .border(
                                                width = if (idx == activeColorIdx) 3.dp else 1.dp,
                                                color = if (idx == activeColorIdx) MaterialTheme.colorScheme.onSurface else Color.Gray,
                                                shape = CircleShape,
                                            )
                                            .tvFocusableAction(shape = CircleShape) { activeColorIdx = idx }
                                    )
                                }
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.25f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF0F172A))
                                    .pointerInput(activeColorIdx) {
                                        detectDragGestures(
                                            onDragStart = { offset ->
                                                currentPoints = listOf(offset)
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                currentPoints = currentPoints + change.position
                                            },
                                            onDragEnd = {
                                                if (currentPoints.size > 1) {
                                                    strokes.add(DrawStroke(palette[activeColorIdx], currentPoints))
                                                }
                                                currentPoints = emptyList()
                                            },
                                        )
                                    },
                            ) {
                                strokes.forEach { st ->
                                    if (st.points.size > 1) {
                                        val path = Path().apply {
                                            moveTo(st.points.first().x, st.points.first().y)
                                            st.points.drop(1).forEach { lineTo(it.x, it.y) }
                                        }
                                        drawPath(path, color = st.color, style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                    }
                                }
                                if (currentPoints.size > 1) {
                                    val path = Path().apply {
                                        moveTo(currentPoints.first().x, currentPoints.first().y)
                                        currentPoints.drop(1).forEach { lineTo(it.x, it.y) }
                                    }
                                    drawPath(path, color = palette[activeColorIdx], style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                }
                            }
                            OutlinedTextField(
                                value = drawingTitle,
                                onValueChange = { drawingTitle = it },
                                label = { Text("Çizim Adı") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { strokes.clear() }, modifier = Modifier.weight(1f)) {
                                    Text("Temizle")
                                }
                                Button(
                                    onClick = {
                                        onSaveCreation("DRAWING", drawingTitle, "${strokes.size} fırça darbesiyle özgün çizim kaydedildi.")
                                    },
                                    enabled = strokes.isNotEmpty(),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Kaydet")
                                }
                            }
                        }
                    }
                }

                WorkshopMode.STORY, WorkshopMode.MATH -> {
                    val isStory = mode == WorkshopMode.STORY
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isStory) "Kendi Hikâyeni Yaz" else "Matematik Problemi Oluştur",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            OutlinedTextField(
                                value = titleInput,
                                onValueChange = { titleInput = it },
                                label = { Text(if (isStory) "Hikâye Başlığı" else "Problem Başlığı") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = bodyInput,
                                onValueChange = { bodyInput = it },
                                label = { Text(if (isStory) "Bir varmış bir yokmuş..." else "Örn: 6 elma + 4 armut kaç meyve eder?") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = {
                                    onSaveCreation(mode.typeKey, titleInput, bodyInput)
                                    titleInput = ""
                                    bodyInput = ""
                                },
                                enabled = bodyInput.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Atölyeme Kaydet")
                            }
                        }
                    }
                }

                WorkshopMode.ROBOT -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Canvas(
                                modifier = Modifier
                                    .size(150.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color(0xFF0F172A)),
                            ) {
                                val headCol = palette[headColorIdx]
                                val eyeCol = palette[eyeColorIdx]
                                // Antenna
                                drawLine(headCol, Offset(size.width / 2, size.height * 0.14f), Offset(size.width / 2, size.height * 0.28f), strokeWidth = 8f)
                                drawCircle(eyeCol, radius = 10f, center = Offset(size.width / 2, size.height * 0.12f))
                                // Head
                                drawRoundRect(headCol, topLeft = Offset(size.width * 0.18f, size.height * 0.28f), size = Size(size.width * 0.64f, size.height * 0.44f), cornerRadius = CornerRadius(28f, 28f))
                                // Visor
                                drawRoundRect(Color(0xFF0B1020), topLeft = Offset(size.width * 0.26f, size.height * 0.37f), size = Size(size.width * 0.48f, size.height * 0.20f), cornerRadius = CornerRadius(14f, 14f))
                                // Eyes
                                drawCircle(eyeCol, radius = 12f, center = Offset(size.width * 0.40f, size.height * 0.47f))
                                drawCircle(eyeCol, radius = 12f, center = Offset(size.width * 0.60f, size.height * 0.47f))
                                // Smile
                                drawArc(eyeCol, startAngle = 10f, sweepAngle = 160f, useCenter = false, topLeft = Offset(size.width * 0.38f, size.height * 0.56f), size = Size(size.width * 0.24f, size.height * 0.10f), style = Stroke(width = 6f, cap = StrokeCap.Round))
                                // Body
                                drawRoundRect(headCol.copy(alpha = 0.8f), topLeft = Offset(size.width * 0.28f, size.height * 0.74f), size = Size(size.width * 0.44f, size.height * 0.20f), cornerRadius = CornerRadius(16f, 16f))
                            }
                            Text("Gövde Rengi", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                palette.take(5).forEachIndexed { i, c ->
                                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(c).border(if (i == headColorIdx) 3.dp else 1.dp, Color.White, CircleShape).tvFocusableAction(CircleShape) { headColorIdx = i })
                                }
                            }
                            Text("Göz Rengi", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                palette.take(5).forEachIndexed { i, c ->
                                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(c).border(if (i == eyeColorIdx) 3.dp else 1.dp, Color.White, CircleShape).tvFocusableAction(CircleShape) { eyeColorIdx = i })
                                }
                            }
                            OutlinedTextField(
                                value = robotName,
                                onValueChange = { robotName = it },
                                label = { Text("Robotunun Adı") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = {
                                    onSaveCreation("ROBOT", robotName, "Gövde: #${headColorIdx + 1}, Göz: #${eyeColorIdx + 1} özel robot tasarımı")
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Rounded.SmartToy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Robotumu Kaydet")
                            }
                        }
                    }
                }

                WorkshopMode.RHYTHM -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("8 Adımlı Ritim Tahtası", style = MaterialTheme.typography.titleMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                beats.forEachIndexed { i, on ->
                                    Surface(
                                        color = if (on) AmberSecondary else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .tvFocusableAction(RoundedCornerShape(10.dp)) {
                                                beats[i] = !beats[i]
                                                if (beats[i]) onPlayBeatTone(i)
                                            },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("${i + 1}", style = MaterialTheme.typography.labelLarge, color = if (on) Color(0xFF0B1020) else MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        beats.forEachIndexed { i, on -> if (on) onPlayBeatTone(i) }
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Çal")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val pattern = beats.joinToString("-") { if (it) "●" else "○" }
                                        onSaveCreation("RHYTHM", "Ritim Desenim", "8 adımlı ritim: $pattern")
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.MusicNote, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Kaydet")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved creations
        item {
            Text("Kaydedilen Çalışmalar (${creations.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (creations.isEmpty()) {
            item {
                Text("Henüz kaydedilmiş çalışma yok. Yukarıdaki araçlardan birini deneyip kaydet!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(creations, key = { it.id }) { item ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Brush, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall)
                            Text(item.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteCreation(item.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Çalışmayı sil", tint = CoralWarn)
                        }
                    }
                }
            }
        }
    }
}
