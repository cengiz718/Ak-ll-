package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.local.CategoryRestrictionEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.CustomQuestionEntity
import com.example.data.local.EngineSettingsEntity
import com.example.engine.ChildDevelopmentReport
import com.example.engine.DomainStatus
import com.example.engine.PdfExportResult
import com.example.ui.components.MetricCardTile
import com.example.ui.components.tvFocusRing
import com.example.ui.components.tvFocusableAction
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarn
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.VioletAccent

@Composable
fun ParentDashboardScreen(
    profiles: List<ChildProfileEntity>,
    activeChild: ChildProfileEntity,
    report: ChildDevelopmentReport,
    restrictions: List<CategoryRestrictionEntity>,
    settings: EngineSettingsEntity,
    lastPdfResult: PdfExportResult?,
    assistantReply: String,
    assistantError: String?,
    assistantLoading: Boolean,
    customQuestions: List<CustomQuestionEntity>,
    onSelectChild: (Long) -> Unit,
    onAddChild: (String, Int, String, Int) -> Unit,
    onDeleteChild: (Long) -> Unit,
    onUpdateDailyLimit: (ChildProfileEntity, Int) -> Unit,
    onToggleCategoryAllowed: (String, Boolean) -> Unit,
    onStartWorld: (String) -> Unit,
    onExportPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onAskAssistant: (String) -> Unit,
    onOpenTeacherPanel: () -> Unit,
    onAddCustomQuestion: (String, String, String, String, String, Int, String) -> Unit,
    onToggleCustomQuestionPublished: (CustomQuestionEntity) -> Unit,
    onDeleteCustomQuestion: (Long) -> Unit,
    onWipeChildData: () -> Unit,
    onSetVoiceGuidance: (Boolean) -> Unit,
    onSetSpeechRate: (Float) -> Unit,
    onSetLargeText: (Boolean) -> Unit,
    onSetDyslexiaFriendly: (Boolean) -> Unit,
    onSetAnimationSpeed: (Float) -> Unit,
    onSetColorBlindFriendly: (Boolean) -> Unit,
    onSetSimpleMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showAddQuestionDialog by remember { mutableStateOf(false) }
    var showWipeConfirm by remember { mutableStateOf(false) }
    var assistantQuery by remember { mutableStateOf("") }
    val restrictionMap = remember(restrictions) { restrictions.associate { it.categoryId to it.isAllowed } }

    if (showAddDialog) {
        AddChildDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, age, limit ->
                onAddChild(name, age, "robot_cyan", limit)
                showAddDialog = false
            },
        )
    }

    if (showAddQuestionDialog) {
        var qPrompt by remember { mutableStateOf("") }
        var optA by remember { mutableStateOf("") }
        var optB by remember { mutableStateOf("") }
        var optC by remember { mutableStateOf("") }
        var correctIdx by remember { mutableIntStateOf(0) }
        var expl by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddQuestionDialog = false },
            title = { Text("Yeni Soru Ekle (CMS)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = qPrompt, onValueChange = { qPrompt = it }, label = { Text("Soru metni") })
                    OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Seçenek A") }, singleLine = true)
                    OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Seçenek B") }, singleLine = true)
                    OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Seçenek C") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("A", "B", "C").forEachIndexed { i, lbl ->
                            FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text("Doğru: $lbl") })
                        }
                    }
                    OutlinedTextField(value = expl, onValueChange = { expl = it }, label = { Text("Açıklama") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddCustomQuestion("math", qPrompt, optA, optB, optC, correctIdx, expl)
                    showAddQuestionDialog = false
                }) { Text("Doğrula & Ekle") }
            },
            dismissButton = { TextButton(onClick = { showAddQuestionDialog = false }) { Text("İptal") } },
        )
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text("Verileri Temizle") },
            text = { Text("${activeChild.name} için kaydedilen gelişim gözlemleri ve atölye çalışmaları silinsin mi? Bu işlem geri alınamaz.") },
            confirmButton = {
                Button(
                    onClick = { onWipeChildData(); showWipeConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralWarn),
                ) { Text("Sil") }
            },
            dismissButton = { TextButton(onClick = { showWipeConfirm = false }) { Text("Vazgeç") } },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Veli Paneli", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "${activeChild.name} (${activeChild.age} yaş) • Gerçek gelişim analizi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusRing(RoundedCornerShape(12.dp))
                        .testTag("parent_add_child_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Çocuk Ekle")
                }
            }
        }

        // Multi-Child Profile Switcher
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(profiles, key = { it.id }) { child ->
                    val selected = child.id == activeChild.id
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .tvFocusableAction(shape = RoundedCornerShape(16.dp)) { onSelectChild(child.id) }
                            .testTag("child_profile_${child.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Face,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(child.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${child.age} yaş • ${child.todayPlayedSeconds / 60}/${child.dailyLimitMinutes} dk",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (profiles.size > 1 && selected) {
                                IconButton(
                                    onClick = { onDeleteChild(child.id) },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Profili sil", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Break Recommendation Banner
        if (report.shouldRecommendBreak) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AmberSecondary),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.PauseCircle, contentDescription = null, tint = AmberSecondary)
                        Text(
                            text = "${activeChild.name} bugünkü ekran süresi sınırına yaklaştı (${activeChild.todayPlayedSeconds / 60}/${activeChild.dailyLimitMinutes} dk). Kısa bir mola önerilir.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        // Real Metrics Overview Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(report.summaryMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricCardTile(
                        label = "Doğruluk",
                        value = if (report.totalAttempts > 0) "%${report.overallAccuracyPercent}" else "—",
                        sublabel = "${report.totalAttempts} gözlem",
                        accent = EmeraldOk,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCardTile(
                        label = "Ort. Süre",
                        value = if (report.totalAttempts > 0) "${String.format("%.1f", report.avgResponseMs / 1000.0)}s" else "—",
                        sublabel = "Tekrar: ${report.totalRetries}",
                        accent = CyanPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCardTile(
                        label = "İpucu",
                        value = if (report.totalAttempts > 0) "%${report.hintUsagePercent}" else "—",
                        sublabel = "Kullanım oranı",
                        accent = AmberSecondary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // PDF Export & Share
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("PDF Gelişim Raporu", style = MaterialTheme.typography.titleSmall)
                    }
                    if (lastPdfResult != null) {
                        Text(lastPdfResult.message, style = MaterialTheme.typography.bodySmall, color = if (lastPdfResult.success) EmeraldOk else CoralWarn)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onExportPdf,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .tvFocusRing(RoundedCornerShape(12.dp))
                                .testTag("parent_export_pdf_button"),
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("PDF Oluştur")
                        }
                        if (lastPdfResult?.shareFile != null) {
                            OutlinedButton(
                                onClick = onSharePdf,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .tvFocusRing(RoundedCornerShape(12.dp))
                                    .testTag("parent_share_pdf_button"),
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Paylaş")
                            }
                        }
                    }
                }
            }
        }

        // Real AI Parent Assistant (strictly data-grounded!)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, VioletAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = VioletAccent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("AI Veli Asistanı (Veri Tabanlı)", style = MaterialTheme.typography.titleSmall)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val quickQs = listOf(
                            "Çocuğum bugün ne öğrendi?",
                            "Hangi konularda tekrar yapmalı?",
                            "Evde hangi etkinlikleri yapabiliriz?",
                            "Günlük çalışma süresini nasıl düzenleyelim?",
                        )
                        items(quickQs) { q ->
                            FilterChip(
                                selected = false,
                                onClick = { onAskAssistant(q) },
                                label = { Text(q, maxLines = 1) },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = assistantQuery,
                            onValueChange = { assistantQuery = it },
                            placeholder = { Text("Asistana sorun...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                if (assistantQuery.isNotBlank()) {
                                    onAskAssistant(assistantQuery)
                                    assistantQuery = ""
                                }
                            },
                            enabled = !assistantLoading && assistantQuery.isNotBlank(),
                        ) { Text("Sor") }
                    }
                    if (assistantLoading && assistantReply.isEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text("Gerçek veriler analiz ediliyor...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (assistantError != null) {
                        Text(assistantError, style = MaterialTheme.typography.bodySmall, color = CoralWarn)
                    }
                    if (assistantReply.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(assistantReply, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }

        // Teacher Panel Shortcut & Local CMS
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenTeacherPanel,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("parent_open_teacher_panel"),
                ) {
                    Icon(Icons.Rounded.Class, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Öğretmen Paneli")
                }
                OutlinedButton(
                    onClick = { showAddQuestionDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("parent_open_cms_add"),
                ) {
                    Icon(Icons.Rounded.LibraryAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Soru Ekle")
                }
            }
        }

        // Personalized Daily Study Plan
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Kişiselleştirilmiş Günlük Program", style = MaterialTheme.typography.titleSmall)
                    }
                    report.dailyPlan.forEach { block ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFocusableAction(shape = RoundedCornerShape(12.dp)) { onStartWorld(block.targetWorldId) },
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${block.suggestedMinutes} dk • ${block.domainTitle}", style = MaterialTheme.typography.titleSmall)
                                    Text("${block.suggestedDifficultyLabel} • ${block.reason}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Başla", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // 15 Development Domains Live Analysis
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("15 Temel Gelişim Alanı", style = MaterialTheme.typography.titleMedium)
            }
        }

        items(report.domainReports, key = { it.domain.id }) { dr ->
            val color = when (dr.status) {
                DomainStatus.STRONG -> EmeraldOk
                DomainStatus.NEEDS_PRACTICE -> CoralWarn
                DomainStatus.BALANCED -> CyanPrimary
                DomainStatus.COLLECTING -> VioletAccent
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("${dr.domain.number}. ${dr.domain.title}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text(dr.status.labelTr, style = MaterialTheme.typography.labelSmall, color = color)
                    }
                    LinearProgressIndicator(
                        progress = { if (dr.totalAttempts > 0) dr.accuracyPercent / 100f else 0f },
                        color = color,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                    Text(
                        text = "Doğru: ${dr.correctCount} • Yanlış: ${dr.wrongCount} • İpucu: %${dr.hintUsagePercent} • ${dr.recommendation}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Daily Screen Time Limit
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ChildCare, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text("Günlük Ekran Süresi Sınırı: ${activeChild.dailyLimitMinutes} dk", style = MaterialTheme.typography.titleSmall)
                    }
                    Slider(
                        value = activeChild.dailyLimitMinutes.toFloat(),
                        onValueChange = { onUpdateDailyLimit(activeChild, it.toInt()) },
                        valueRange = 15f..120f,
                        steps = 20,
                    )
                }
            }
        }

        // Category Restrictions
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Oyun Kategorisi İzinleri", style = MaterialTheme.typography.titleSmall)
                    }
                    GameCatalog.worlds.forEach { world ->
                        val allowed = restrictionMap[world.id] ?: true
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${world.title} (${world.count})", style = MaterialTheme.typography.bodySmall)
                            Switch(checked = allowed, onCheckedChange = { onToggleCategoryAllowed(world.id, it) })
                        }
                    }
                }
            }
        }

        // Accessibility & Speech Controls
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Ses & Erişilebilirlik", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Türkçe Sesli Yönlendirme", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.voiceGuidanceEnabled, onCheckedChange = onSetVoiceGuidance)
                    }
                    Text("Konuşma Hızı: ${String.format("%.2f", settings.speechRate)}x", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.8f to "Yavaş", 1.0f to "Normal", 1.2f to "Hızlı").forEach { (r, label) ->
                            FilterChip(
                                selected = kotlin.math.abs(settings.speechRate - r) < 0.08f,
                                onClick = { onSetSpeechRate(r) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                ),
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Büyük Yazı Seçeneği", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.largeTextEnabled, onCheckedChange = onSetLargeText)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Disleksi Dostu Okuma Aralığı", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.dyslexiaFriendlyEnabled, onCheckedChange = onSetDyslexiaFriendly)
                    }
                    Text("Animasyon Hızı: ${String.format("%.1f", settings.animationSpeed)}x", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.5f to "Sakin", 1.0f to "Normal", 1.3f to "Canlı").forEach { (spd, lbl) ->
                            FilterChip(
                                selected = kotlin.math.abs(settings.animationSpeed - spd) < 0.12f,
                                onClick = { onSetAnimationSpeed(spd) },
                                label = { Text(lbl) },
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Renk Körlüğüne Uygun Kontrast", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.colorBlindFriendly, onCheckedChange = onSetColorBlindFriendly)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Basit Kullanım Modu", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.simpleModeEnabled, onCheckedChange = onSetSimpleMode)
                    }
                }
            }
        }

        // Custom Questions List (Local CMS)
        if (customQuestions.isNotEmpty()) {
            item {
                Text("Özel Eklenen Sorular (${customQuestions.size})", style = MaterialTheme.typography.titleSmall)
            }
            items(customQuestions, key = { it.id }) { cq ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cq.prompt, style = MaterialTheme.typography.bodySmall)
                            Text(if (cq.isPublished) "Yayında" else "Taslak", style = MaterialTheme.typography.labelSmall, color = if (cq.isPublished) EmeraldOk else AmberSecondary)
                        }
                        Switch(checked = cq.isPublished, onCheckedChange = { onToggleCustomQuestionPublished(cq) })
                        IconButton(onClick = { onDeleteCustomQuestion(cq.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Soruyu sil", tint = CoralWarn)
                        }
                    }
                }
            }
        }

        // Privacy / Data Deletion
        item {
            OutlinedButton(
                onClick = { showWipeConfirm = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = CoralWarn)
                Spacer(Modifier.width(6.dp))
                Text("${activeChild.name} Etkinlik Verilerini Temizle", color = CoralWarn)
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun AddChildDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, age: Int, limitMinutes: Int) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableIntStateOf(7) }
    var limit by remember { mutableIntStateOf(45) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Çocuk Profili") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Çocuğun Adı") },
                    singleLine = true,
                )
                Text("Yaş: $age", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (5..10).forEach { a ->
                        FilterChip(
                            selected = age == a,
                            onClick = { age = a },
                            label = { Text("$a") },
                        )
                    }
                }
                Text("Günlük Süre Sınırı: $limit dk", style = MaterialTheme.typography.labelMedium)
                Slider(value = limit.toFloat(), onValueChange = { limit = it.toInt() }, valueRange = 15f..120f)
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name.ifBlank { "Yeni Kâşif" }, age, limit) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        },
    )
}
