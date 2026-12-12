package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SeedContent
import com.example.localization.AppLang
import com.example.localization.bi
import com.example.model.CurrentAffair
import com.example.model.Question
import com.example.model.StudyMaterial
import com.example.model.TimetableSlot
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.util.AppUtils

@Composable
fun StudyHubScreen(
    lang: AppLang,
    initialFilter: String = "PYQ",
    materials: List<StudyMaterial>,
    currentAffairs: List<CurrentAffair>,
    onOpenDailyPractice: () -> Unit,
    onOpenTimetable: () -> Unit
) {
    val context = LocalContext.current
    val tabKeys = listOf("PYQ", "PDF_BOOK", "CLASS_NOTES", "SYLLABUS", "CA")
    val initialIdx = tabKeys.indexOf(initialFilter).coerceAtLeast(0)
    var selectedTab by remember(initialFilter) { mutableIntStateOf(initialIdx) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("PYQ") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(bi("पुस्तकें", "Books", lang)) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(bi("नोट्स", "Notes", lang)) })
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text(bi("सिलेबस", "Syllabus", lang)) })
            Tab(selected = selectedTab == 4, onClick = { selectedTab = 4 }, text = { Text(bi("करंट अफेयर्स", "Current", lang)) })
        }

        when (selectedTab) {
            0, 1, 2 -> {
                val type = tabKeys[selectedTab]
                val filtered = materials.filter { it.materialType == type }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = onOpenDailyPractice,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandOrange)
                                Spacer(Modifier.width(4.dp))
                                Text(bi("डेली प्रैक्टिस", "Daily Practice", lang), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onOpenTimetable,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandRoyalBlue)
                                Spacer(Modifier.width(4.dp))
                                Text(bi("टाइम टेबल", "Time Table", lang), maxLines = 1)
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                title = bi("कोई सामग्री उपलब्ध नहीं", "No Materials Yet", lang),
                                subtitle = bi("एडमिन द्वारा PDF अपलोड करने पर यहाँ दिखेगा।", "Uploaded PDFs will appear here.", lang)
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { m ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = BrandRoyalBlue.copy(alpha = 0.1f)) {
                                            Text(
                                                text = "${m.examTag} • ${m.subject}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BrandRoyalBlue,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = "${m.year} • ${m.fileSizeLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = bi(m.titleHi.ifBlank { m.title }, m.title, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (m.description.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(m.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = { AppUtils.openExternalUrl(context, m.pdfUrl) },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(bi("PDF खोलें / डाउनलोड करें", "Open / Download PDF", lang))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // Exam Syllabus (both built-in detailed syllabus + Firestore uploaded syllabus PDFs)
                val syllabusPdfs = materials.filter { it.materialType == "SYLLABUS" }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(SeedContent.examSyllabusList) { syl ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, BrandRoyalBlue.copy(alpha = 0.25f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Surface(shape = RoundedCornerShape(8.dp), color = BrandOrange) {
                                    Text(
                                        text = syl.exam,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = bi(syl.titleHi, syl.titleEn, lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = syl.weightage,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandRoyalBlue
                                )
                                Spacer(Modifier.height(8.dp))
                                val topics = if (lang == AppLang.HI) syl.topicsHi else syl.topicsEn
                                topics.forEach { t ->
                                    Text("• $t", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }
                        }
                    }
                    items(syllabusPdfs, key = { it.id }) { m ->
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bi(m.titleHi, m.title, lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${m.examTag} • ${m.fileSizeLabel}", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { AppUtils.openExternalUrl(context, m.pdfUrl) }) {
                                    Icon(Icons.Default.OpenInNew, contentDescription = "Open Syllabus", tint = BrandOrange)
                                }
                            }
                        }
                    }
                }
            }

            4 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (currentAffairs.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Newspaper,
                                title = bi("कोई करंट अफेयर्स नहीं", "No Current Affairs Yet", lang),
                                subtitle = bi("जल्द ही दैनिक समाचार जोड़े जाएंगे।", "Daily capsules will appear here.", lang)
                            )
                        }
                    } else {
                        items(currentAffairs, key = { it.id }) { ca ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.25f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = BrandOrange.copy(alpha = 0.14f)) {
                                            Text(
                                                ca.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BrandOrange,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(ca.dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        bi(ca.titleHi, ca.title, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        bi(ca.summaryHi, ca.summary, lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyPracticeScreen(
    lang: AppLang,
    questions: List<Question>
) {
    val selectedOptionMap = remember { mutableStateMapOf<String, Int>() }
    var selectedSubject by remember { mutableStateOf("ALL") }
    val subjects = listOf("ALL") + questions.map { it.subject }.distinct().sorted()
    val filtered = questions.filter { selectedSubject == "ALL" || it.subject == selectedSubject }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(subjects) { sub ->
                FilterChip(
                    selected = selectedSubject == sub,
                    onClick = { selectedSubject = sub },
                    label = { Text(sub) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandRoyalBlue,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.FactCheck,
                        title = bi("अभ्यास प्रश्न उपलब्ध नहीं", "No Practice Questions Yet", lang),
                        subtitle = bi("एडमिन द्वारा प्रश्न जोड़ने के बाद यहाँ अभ्यास करें।", "Questions added by Admin appear here.", lang)
                    )
                }
            } else {
                items(filtered, key = { it.id }) { q ->
                    val chosen = selectedOptionMap[q.id]
                    val opts = if (lang == AppLang.HI && q.optionsHi.size == 4) q.optionsHi else q.options
                    val qText = bi(q.questionTextHi.ifBlank { q.questionText }, q.questionText, lang)
                    val exp = bi(q.explanationHi.ifBlank { q.explanation }, q.explanation, lang)

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "${q.subject} • ${q.chapter} • ${q.difficulty}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandRoyalBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(qText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))

                            opts.forEachIndexed { idx, opt ->
                                val isChosen = chosen == idx
                                val isCorrect = idx.toLong() == q.correctIndex
                                val bg = when {
                                    chosen == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    isCorrect -> SuccessGreenSoft
                                    isChosen -> ErrorRedSoft
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                }
                                Surface(
                                    onClick = { if (chosen == null) selectedOptionMap[q.id] = idx },
                                    shape = RoundedCornerShape(10.dp),
                                    color = bg,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${('A' + idx)}. $opt", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        if (chosen != null && isCorrect) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                        } else if (chosen != null && isChosen) {
                                            Icon(Icons.Default.Close, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }

                            if (chosen != null && exp.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${bi("व्याख्या", "Explanation", lang)}: $exp",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandRoyalBlue
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudyTimetableScreen(
    lang: AppLang,
    slots: List<TimetableSlot>,
    onAddSlot: (day: String, time: String, subject: String, topic: String) -> Unit,
    onToggleSlot: (id: String, completed: Boolean) -> Unit,
    onDeleteSlot: (id: String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var day by remember { mutableStateOf("Monday") }
    var timeSlot by remember { mutableStateOf("06:00 AM - 08:00 AM") }
    var subject by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = BrandOrange,
                contentColor = PureWhite,
                modifier = Modifier.testTag("add_timetable_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = bi("स्लॉट जोड़ें", "Add Slot", lang))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    bi("मेरा स्टडी टाइम टेबल", "My Study Time Table", lang),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            if (slots.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.CalendarMonth,
                        title = bi("टाइम टेबल खाली है", "No Study Slots Added", lang),
                        subtitle = bi("अपनी दैनिक पढ़ाई की योजना बनाने के लिए + बटन दबाएँ।", "Tap + to schedule your daily exam preparation.", lang)
                    )
                }
            } else {
                items(slots, key = { it.id }) { slot ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (slot.completed) SuccessGreen else BrandRoyalBlue.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = slot.completed,
                                onCheckedChange = { onToggleSlot(slot.id, it) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${slot.dayOfWeek} • ${slot.timeSlot}", style = MaterialTheme.typography.labelMedium, color = BrandOrange)
                                Text(slot.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (slot.topic.isNotBlank()) {
                                    Text(slot.topic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = { onDeleteSlot(slot.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(bi("नया स्टडी स्लॉट जोड़ें", "Add Study Slot", lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = day, onValueChange = { day = it }, label = { Text(bi("दिन (जैसे Monday)", "Day", lang)) })
                    OutlinedTextField(value = timeSlot, onValueChange = { timeSlot = it }, label = { Text(bi("समय", "Time Slot", lang)) })
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text(bi("विषय", "Subject", lang)) })
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text(bi("टॉपिक", "Topic", lang)) })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (subject.isNotBlank()) {
                            onAddSlot(day, timeSlot, subject, topic)
                            subject = ""
                            topic = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text(bi("सहेजें", "Save", lang))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(bi("रद्द करें", "Cancel", lang))
                }
            }
        )
    }
}
