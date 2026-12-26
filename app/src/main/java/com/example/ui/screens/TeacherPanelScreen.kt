package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.example.data.local.AssignmentEntity
import com.example.data.local.ClassroomEntity
import com.example.data.local.StudentEntity
import com.example.ui.components.tvFocusRing
import com.example.ui.theme.CoralWarn
import com.example.ui.theme.EmeraldOk

@Composable
fun TeacherPanelScreen(
    classrooms: List<ClassroomEntity>,
    students: List<StudentEntity>,
    assignments: List<AssignmentEntity>,
    onAddClassroom: (String, String) -> Unit,
    onDeleteClassroom: (Long) -> Unit,
    onAddStudent: (Long, String, Int, String) -> Unit,
    onDeleteStudent: (Long) -> Unit,
    onAddAssignment: (Long, String, String, Int) -> Unit,
    onIncrementAssignment: (AssignmentEntity) -> Unit,
    onDeleteAssignment: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }
    var selectedClassId by remember(classrooms) { mutableStateOf(classrooms.firstOrNull()?.id) }
    var showAddClass by remember { mutableStateOf(false) }
    var showAddStudent by remember { mutableStateOf(false) }
    var showAddAssignment by remember { mutableStateOf(false) }

    val activeStudents = remember(students, selectedClassId) {
        students.filter { it.classroomId == selectedClassId }
    }
    val activeAssignments = remember(assignments, selectedClassId) {
        assignments.filter { it.classroomId == selectedClassId }
    }

    if (showAddClass) {
        var name by remember { mutableStateOf("") }
        var grade by remember { mutableStateOf("1. Sınıf") }
        AlertDialog(
            onDismissRequest = { showAddClass = false },
            title = { Text("Yeni Sınıf Oluştur") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Sınıf Adı (Örn: 1-A)") }, singleLine = true)
                    OutlinedTextField(value = grade, onValueChange = { grade = it }, label = { Text("Seviye") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = { onAddClassroom(name, grade); showAddClass = false }, enabled = name.isNotBlank()) { Text("Ekle") }
            },
            dismissButton = { TextButton(onClick = { showAddClass = false }) { Text("İptal") } },
        )
    }

    if (showAddStudent && selectedClassId != null) {
        var sName by remember { mutableStateOf("") }
        var sAge by remember { mutableIntStateOf(7) }
        var sNote by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddStudent = false },
            title = { Text("Öğrenci Ekle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sName, onValueChange = { sName = it }, label = { Text("Öğrenci Adı") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5, 6, 7, 8, 9, 10).forEach { a ->
                            FilterChip(selected = sAge == a, onClick = { sAge = a }, label = { Text("$a") })
                        }
                    }
                    OutlinedTextField(value = sNote, onValueChange = { sNote = it }, label = { Text("Gözlem Notu (isteğe bağlı)") })
                }
            },
            confirmButton = {
                Button(onClick = { onAddStudent(selectedClassId!!, sName, sAge, sNote); showAddStudent = false }, enabled = sName.isNotBlank()) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { showAddStudent = false }) { Text("İptal") } },
        )
    }

    if (showAddAssignment && selectedClassId != null) {
        var title by remember { mutableStateOf("") }
        var catId by remember { mutableStateOf("math") }
        AlertDialog(
            onDismissRequest = { showAddAssignment = false },
            title = { Text("Etkinlik / Görev Ata") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Görev Başlığı") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GameCatalog.worlds, key = { it.id }) { w ->
                            FilterChip(selected = catId == w.id, onClick = { catId = w.id }, label = { Text(w.title) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onAddAssignment(selectedClassId!!, title, catId, 3); showAddAssignment = false }, enabled = title.isNotBlank()) { Text("Ata") }
            },
            dismissButton = { TextButton(onClick = { showAddAssignment = false }) { Text("İptal") } },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.tvFocusRing()) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Öğretmen Paneli", style = MaterialTheme.typography.headlineSmall)
                    Text("Yetkili yerel sınıf ve görev yönetimi (çevrimdışı)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { showAddClass = true }, modifier = Modifier.testTag("teacher_add_class_btn")) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sınıf Oluştur")
                }
                if (selectedClassId != null) {
                    OutlinedButton(onClick = { showAddStudent = true }) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Öğrenci")
                    }
                }
            }
        }

        if (classrooms.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Class, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Henüz sınıf oluşturulmadı.", style = MaterialTheme.typography.titleSmall)
                        Text("Gerçek sınıf listesi, öğrenci notları ve görev takibi için ilk sınıfınızı ekleyin.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(classrooms, key = { it.id }) { c ->
                        FilterChip(
                            selected = c.id == selectedClassId,
                            onClick = { selectedClassId = c.id },
                            label = { Text("${c.name} (${c.gradeLabel})") },
                        )
                    }
                }
            }

            if (selectedClassId != null) {
                item {
                    val activeClass = classrooms.firstOrNull { it.id == selectedClassId }
                    if (activeClass != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Öğrenciler (${activeStudents.size})", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { onDeleteClassroom(activeClass.id) }) {
                                Text("Sınıfı Sil", color = CoralWarn)
                            }
                        }
                    }
                }

                items(activeStudents, key = { it.id }) { st ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${st.name} • ${st.age} yaş", style = MaterialTheme.typography.titleSmall)
                                if (st.notes.isNotBlank()) {
                                    Text(st.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = { onDeleteStudent(st.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Öğrenciyi sil", tint = CoralWarn)
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Atanan Görevler (${activeAssignments.size})", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { showAddAssignment = true }) {
                            Icon(Icons.Rounded.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Görev Ata")
                        }
                    }
                }

                items(activeAssignments, key = { it.id }) { a ->
                    val w = GameCatalog.worldById(a.categoryId)
                    val pct = (a.completedCount.toFloat() / a.targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (pct >= 1f) EmeraldOk.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(a.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${w.title} • ${a.completedCount}/${a.targetCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onIncrementAssignment(a) }) {
                                    Icon(Icons.Rounded.Check, contentDescription = "İlerlemeyi artır", tint = EmeraldOk)
                                }
                                IconButton(onClick = { onDeleteAssignment(a.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Görevi sil", tint = CoralWarn)
                                }
                            }
                            LinearProgressIndicator(
                                progress = { pct },
                                color = EmeraldOk,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                            )
                        }
                    }
                }
            }
        }
    }
}
