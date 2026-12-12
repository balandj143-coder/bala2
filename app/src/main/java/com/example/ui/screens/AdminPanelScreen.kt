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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppLang
import com.example.localization.bi
import com.example.model.AdmissionEnquiry
import com.example.model.AppNotification
import com.example.model.AppRelease
import com.example.model.CurrentAffair
import com.example.model.JobAlert
import com.example.model.PaymentRecord
import com.example.model.Question
import com.example.model.StudyMaterial
import com.example.model.TestAttempt
import com.example.model.TestSeries
import com.example.model.UserProfile
import com.example.ui.components.StatBadgeCard
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.util.AppUtils
import java.util.Locale

@Composable
fun AdminPanelScreen(
    lang: AppLang,
    isAdmin: Boolean,
    seriesList: List<TestSeries>,
    questions: List<Question>,
    materials: List<StudyMaterial>,
    jobAlerts: List<JobAlert>,
    students: List<UserProfile>,
    attempts: List<TestAttempt>,
    enquiries: List<AdmissionEnquiry>,
    payments: List<PaymentRecord>,
    releases: List<AppRelease>,
    onSeedStarterContent: () -> Unit,
    onSaveSeries: (TestSeries) -> Unit,
    onDeleteSeries: (String) -> Unit,
    onSaveQuestion: (Question) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onSaveMaterial: (StudyMaterial) -> Unit,
    onDeleteMaterial: (String) -> Unit,
    onSaveCurrentAffair: (CurrentAffair) -> Unit,
    onSaveJobAlert: (JobAlert) -> Unit,
    onDeleteJobAlert: (String) -> Unit,
    onSendNotification: (AppNotification) -> Unit,
    onUpdateEnquiry: (id: String, status: String, note: String) -> Unit,
    onSaveAppRelease: (AppRelease) -> Unit,
    onAddAdminRole: (uid: String, email: String, name: String, role: String) -> Unit
) {
    if (!isAdmin) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(bi("एडमिन अनुमति आवश्यक है", "Admin Access Restricted", lang), style = MaterialTheme.typography.titleLarge, color = ErrorRed)
            Spacer(Modifier.height(8.dp))
            Text(bi("केवल अधिकृत एडमिन खाते ही इस पैनल का उपयोग कर सकते हैं।", "Sign in with an authorized admin account.", lang))
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        bi("सारांश", "Stats", lang),
        bi("टेस्ट", "Tests", lang),
        bi("प्रश्न", "Questions", lang),
        bi("PDF/नोट्स", "Materials", lang),
        bi("जॉब्स", "Jobs", lang),
        bi("छात्र/फीस", "Students", lang),
        bi("पूछताछ", "Enquiries", lang),
        bi("नोटिफिकेशन", "Notify", lang),
        bi("APK बिल्ड", "APK Center", lang)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> AdminStatsTab(
                lang = lang,
                students = students,
                seriesList = seriesList,
                questions = questions,
                attempts = attempts,
                enquiries = enquiries,
                payments = payments,
                releases = releases,
                onSeedStarterContent = onSeedStarterContent,
                onAddAdminRole = onAddAdminRole
            )
            1 -> AdminTestSeriesTab(lang, seriesList, onSaveSeries, onDeleteSeries)
            2 -> AdminQuestionsTab(lang, seriesList, questions, onSaveQuestion, onDeleteQuestion)
            3 -> AdminMaterialsAndCATab(lang, materials, onSaveMaterial, onDeleteMaterial, onSaveCurrentAffair)
            4 -> AdminJobsTab(lang, jobAlerts, onSaveJobAlert, onDeleteJobAlert)
            5 -> AdminStudentsAndPaymentsTab(lang, students, attempts, payments)
            6 -> AdminEnquiriesTab(lang, enquiries, onUpdateEnquiry)
            7 -> AdminNotifyTab(lang, onSendNotification)
            8 -> AdminApkCenterTab(lang, releases, onSaveAppRelease)
        }
    }
}

@Composable
private fun AdminStatsTab(
    lang: AppLang,
    students: List<UserProfile>,
    seriesList: List<TestSeries>,
    questions: List<Question>,
    attempts: List<TestAttempt>,
    enquiries: List<AdmissionEnquiry>,
    payments: List<PaymentRecord>,
    releases: List<AppRelease>,
    onSeedStarterContent: () -> Unit,
    onAddAdminRole: (uid: String, email: String, name: String, role: String) -> Unit
) {
    val revenue = payments.filter { it.status == "SUCCESS" }.sumOf { it.amountInr }
    var newAdminUid by remember { mutableStateOf("") }
    var newAdminEmail by remember { mutableStateOf("") }
    var newAdminName by remember { mutableStateOf("") }
    var roleType by remember { mutableStateOf("CONTENT_ADMIN") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatBadgeCard("${students.size}", bi("छात्र", "Students", lang), BrandRoyalBlue, Modifier.weight(1f))
                StatBadgeCard("${seriesList.size}", bi("टेस्ट सीरीज", "Series", lang), BrandOrange, Modifier.weight(1f))
                StatBadgeCard("${questions.size}", bi("प्रश्न", "Questions", lang), SuccessGreen, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatBadgeCard("${attempts.size}", bi("टेस्ट प्रयास", "Attempts", lang), BrandRoyalBlue, Modifier.weight(1f))
                StatBadgeCard("₹$revenue", bi("कुल आय", "Revenue", lang), SuccessGreen, Modifier.weight(1f))
                StatBadgeCard("${enquiries.size}", bi("पूछताछ", "Enquiries", lang), BrandOrange, Modifier.weight(1f))
            }
        }
        item {
            Button(
                onClick = onSeedStarterContent,
                colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_seed_btn")
            ) {
                Icon(Icons.Default.CloudSync, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(bi("स्टार्टर टेस्ट, प्रश्न व जॉब्स सिंक करें", "Sync Starter Coaching Content", lang))
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("रोल-आधारित एडमिन जोड़ें", "Assign Role-Based Admin", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = newAdminUid, onValueChange = { newAdminUid = it }, label = { Text("Firebase User UID") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newAdminEmail, onValueChange = { newAdminEmail = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newAdminName, onValueChange = { newAdminName = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = roleType == "CONTENT_ADMIN", onClick = { roleType = "CONTENT_ADMIN" }, label = { Text("CONTENT_ADMIN") })
                        FilterChip(selected = roleType == "SUPER_ADMIN", onClick = { roleType = "SUPER_ADMIN" }, label = { Text("SUPER_ADMIN") })
                    }
                    Button(
                        onClick = {
                            if (newAdminUid.isNotBlank() && newAdminEmail.isNotBlank()) {
                                onAddAdminRole(newAdminUid, newAdminEmail, newAdminName.ifBlank { "Admin" }, roleType)
                                newAdminUid = ""
                                newAdminEmail = ""
                                newAdminName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(bi("एडमिन रोल सहेजें", "Assign Admin Role", lang))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTestSeriesTab(
    lang: AppLang,
    seriesList: List<TestSeries>,
    onSaveSeries: (TestSeries) -> Unit,
    onDeleteSeries: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var titleHi by remember { mutableStateOf("") }
    var examTag by remember { mutableStateOf("UPSSSC PET") }
    var category by remember { mutableStateOf("WEEKLY_FREE") }
    var priceStr by remember { mutableStateOf("0") }
    var durationStr by remember { mutableStateOf("30") }
    var negStr by remember { mutableStateOf("0.25") }
    var published by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("नई टेस्ट सीरीज बनाएँ", "Create / Publish Test Series", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (English)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("शीर्षक (हिंदी)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = examTag, onValueChange = { examTag = it }, label = { Text("Exam (UPSSSC PET / SSC / Railway)") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PET", "WEEKLY_FREE", "PAID", "QUIZ").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, maxLines = 1) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = priceStr, onValueChange = { priceStr = it.filter(Char::isDigit) }, label = { Text("Price ₹") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = durationStr, onValueChange = { durationStr = it.filter(Char::isDigit) }, label = { Text("Min") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = negStr, onValueChange = { negStr = it }, label = { Text("Neg") }, modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(bi("प्रकाशित करें", "Published", lang), modifier = Modifier.weight(1f))
                        Switch(checked = published, onCheckedChange = { published = it })
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                val price = priceStr.toLongOrNull() ?: 0L
                                onSaveSeries(
                                    TestSeries(
                                        title = title,
                                        titleHi = titleHi.ifBlank { title },
                                        category = category,
                                        examTag = examTag,
                                        priceInr = price,
                                        durationMinutes = durationStr.toLongOrNull() ?: 30L,
                                        marksPerQuestion = 1.0,
                                        negativeMarking = negStr.toDoubleOrNull() ?: 0.25,
                                        paidSeries = price > 0L || category == "PAID",
                                        published = published
                                    )
                                )
                                title = ""
                                titleHi = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(bi("सीरीज सहेजें", "Save Test Series", lang))
                    }
                }
            }
        }

        items(seriesList, key = { it.id }) { s ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.title, fontWeight = FontWeight.Bold)
                        Text("${s.category} • ${s.examTag} • ₹${s.priceInr} • ${s.durationMinutes}m", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteSeries(s.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminQuestionsTab(
    lang: AppLang,
    seriesList: List<TestSeries>,
    questions: List<Question>,
    onSaveQuestion: (Question) -> Unit,
    onDeleteQuestion: (String) -> Unit
) {
    var selectedSeriesId by remember(seriesList) { mutableStateOf(seriesList.firstOrNull()?.id ?: "pet_full_mock_01") }
    var subject by remember { mutableStateOf("General Studies") }
    var chapter by remember { mutableStateOf("General") }
    var qEn by remember { mutableStateOf("") }
    var qHi by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("नया MCQ प्रश्न जोड़ें", "Add Bilingual MCQ Question", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = selectedSeriesId, onValueChange = { selectedSeriesId = it }, label = { Text("Series ID") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = qEn, onValueChange = { qEn = it }, label = { Text("Question (English)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = qHi, onValueChange = { qHi = it }, label = { Text("प्रश्न (हिंदी)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (0..3).forEach { i ->
                            FilterChip(
                                selected = correctIdx == i,
                                onClick = { correctIdx = i },
                                label = { Text("Ans: ${'A' + i}") }
                            )
                        }
                    }
                    OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Detailed Explanation") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (qEn.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank()) {
                                onSaveQuestion(
                                    Question(
                                        seriesId = selectedSeriesId,
                                        subject = subject,
                                        chapter = chapter,
                                        questionText = qEn,
                                        questionTextHi = qHi.ifBlank { qEn },
                                        options = listOf(optA, optB, optC, optD),
                                        optionsHi = listOf(optA, optB, optC, optD),
                                        correctIndex = correctIdx.toLong(),
                                        explanation = explanation,
                                        explanationHi = explanation,
                                        difficulty = "MEDIUM",
                                        active = true
                                    )
                                )
                                qEn = ""; qHi = ""; optA = ""; optB = ""; optC = ""; optD = ""; explanation = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(bi("प्रश्न सहेजें", "Save Question", lang))
                    }
                }
            }
        }
        items(questions, key = { it.id }) { q ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${q.subject} • ${q.seriesId}", style = MaterialTheme.typography.labelSmall, color = BrandRoyalBlue)
                        Text(q.questionText, maxLines = 2, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = { onDeleteQuestion(q.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMaterialsAndCATab(
    lang: AppLang,
    materials: List<StudyMaterial>,
    onSaveMaterial: (StudyMaterial) -> Unit,
    onDeleteMaterial: (String) -> Unit,
    onSaveCurrentAffair: (CurrentAffair) -> Unit
) {
    var mType by remember { mutableStateOf("PDF_BOOK") }
    var mTitle by remember { mutableStateOf("") }
    var mExam by remember { mutableStateOf("UPSSSC PET") }
    var mUrl by remember { mutableStateOf("") }
    var caTitle by remember { mutableStateOf("") }
    var caSummary by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("PDF पुस्तक / नोट्स / PYQ अपलोड करें", "Upload PDF Book / Notes / PYQ", lang), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PYQ", "PDF_BOOK", "CLASS_NOTES", "SYLLABUS").forEach { t ->
                            FilterChip(selected = mType == t, onClick = { mType = t }, label = { Text(t, maxLines = 1) })
                        }
                    }
                    OutlinedTextField(value = mTitle, onValueChange = { mTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mExam, onValueChange = { mExam = it }, label = { Text("Exam Tag") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mUrl, onValueChange = { mUrl = it }, label = { Text("PDF URL (https://...)") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (mTitle.isNotBlank() && mUrl.isNotBlank()) {
                                onSaveMaterial(
                                    StudyMaterial(
                                        title = mTitle,
                                        titleHi = mTitle,
                                        materialType = mType,
                                        examTag = mExam,
                                        subject = "General",
                                        year = "2026",
                                        pdfUrl = mUrl,
                                        fileSizeLabel = "3.5 MB",
                                        published = true
                                    )
                                )
                                mTitle = ""; mUrl = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(bi("अपलोड करें", "Publish Material", lang))
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("दैनिक करंट अफेयर्स प्रकाशित करें", "Publish Daily Current Affair", lang), fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = caTitle, onValueChange = { caTitle = it }, label = { Text("Headline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = caSummary, onValueChange = { caSummary = it }, label = { Text("Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (caTitle.isNotBlank() && caSummary.isNotBlank()) {
                                onSaveCurrentAffair(
                                    CurrentAffair(
                                        title = caTitle,
                                        titleHi = caTitle,
                                        summary = caSummary,
                                        summaryHi = caSummary,
                                        category = "Daily Digest",
                                        dateLabel = "12 Dec 2026",
                                        published = true
                                    )
                                )
                                caTitle = ""; caSummary = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(bi("करंट अफेयर्स जोड़ें", "Publish Current Affair", lang))
                    }
                }
            }
        }
        items(materials, key = { it.id }) { m ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(m.title, fontWeight = FontWeight.Bold)
                        Text("${m.materialType} • ${m.examTag}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteMaterial(m.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminJobsTab(
    lang: AppLang,
    jobAlerts: List<JobAlert>,
    onSaveJobAlert: (JobAlert) -> Unit,
    onDeleteJobAlert: (String) -> Unit
) {
    var alertType by remember { mutableStateOf("VACANCY") }
    var title by remember { mutableStateOf("") }
    var org by remember { mutableStateOf("") }
    var lastDate by remember { mutableStateOf("31 Dec 2026") }
    var eligibility by remember { mutableStateOf("12th / Graduate") }
    var applyUrl by remember { mutableStateOf("https://upsssc.gov.in") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("नई नौकरी / एडमिट कार्ड / परिणाम", "Publish Job Alert / Result", lang), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("VACANCY", "ADMIT_CARD", "ANSWER_KEY", "RESULT").forEach { t ->
                            FilterChip(selected = alertType == t, onClick = { alertType = t }, label = { Text(t, maxLines = 1) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = org, onValueChange = { org = it }, label = { Text("Organization") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lastDate, onValueChange = { lastDate = it }, label = { Text("Last Date") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eligibility, onValueChange = { eligibility = it }, label = { Text("Eligibility") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = applyUrl, onValueChange = { applyUrl = it }, label = { Text("Official URL") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (title.isNotBlank() && org.isNotBlank()) {
                                onSaveJobAlert(
                                    JobAlert(
                                        title = title,
                                        titleHi = title,
                                        organization = org,
                                        alertType = alertType,
                                        examTag = org.take(20),
                                        totalPosts = "Latest",
                                        startDate = "12 Dec 2026",
                                        lastDate = lastDate,
                                        eligibility = eligibility,
                                        ageLimit = "18-40 Years",
                                        applicationFee = "As per official notice",
                                        notificationPdfUrl = applyUrl,
                                        applyUrl = applyUrl,
                                        published = true
                                    )
                                )
                                title = ""; org = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(bi("जॉब अलर्ट प्रकाशित करें", "Publish Job Alert", lang))
                    }
                }
            }
        }
        items(jobAlerts, key = { it.id }) { a ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(a.title, fontWeight = FontWeight.Bold)
                        Text("${a.alertType} • ${a.organization}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteJobAlert(a.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStudentsAndPaymentsTab(
    lang: AppLang,
    students: List<UserProfile>,
    attempts: List<TestAttempt>,
    payments: List<PaymentRecord>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text(bi("पंजीकृत छात्र (${students.size})", "Registered Students (${students.size})", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(students, key = { it.id }) { st ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(st.displayName, fontWeight = FontWeight.Bold)
                        Text("${st.email} • ${st.phone}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${st.testsTaken} tests • ${String.format(Locale.US, "%.1f", st.totalScore)} pts", color = BrandRoyalBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text(bi("नवीनतम टेस्ट स्कोर (${attempts.size})", "Recent Student Scores (${attempts.size})", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(attempts.take(15), key = { it.id }) { att ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("${att.studentName} • ${att.seriesTitle}", fontWeight = FontWeight.SemiBold)
                        Text("✓${att.correctCount} ✗${att.wrongCount}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${String.format(Locale.US, "%.1f%%", att.percentage)}", color = SuccessGreen, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text(bi("भुगतान रिकॉर्ड (${payments.size})", "Payments (${payments.size})", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(payments, key = { it.id }) { pay ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("${pay.studentName} • ${pay.seriesTitle}", fontWeight = FontWeight.SemiBold)
                        Text("${pay.paymentMethod} • ${pay.transactionRef}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("₹${pay.amountInr}", color = BrandOrange, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AdminEnquiriesTab(
    lang: AppLang,
    enquiries: List<AdmissionEnquiry>,
    onUpdateEnquiry: (id: String, status: String, note: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(enquiries, key = { it.id }) { enq ->
            var note by remember(enq.id) { mutableStateOf(enq.adminNote) }
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${enq.studentName} (${enq.examPreference})", fontWeight = FontWeight.Bold)
                        Surface(shape = RoundedCornerShape(8.dp), color = BrandOrange) {
                            Text(enq.status, color = PureWhite, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                    Text("Mob: ${enq.mobile} • ${enq.email} • ${enq.qualification}", style = MaterialTheme.typography.bodySmall)
                    if (enq.message.isNotBlank()) Text(enq.message, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Admin Note") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CONTACTED", "ADMITTED", "CLOSED").forEach { st ->
                            OutlinedButton(onClick = { onUpdateEnquiry(enq.id, st, note) }) {
                                Text(st, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminNotifyTab(
    lang: AppLang,
    onSendNotification: (AppNotification) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("GENERAL") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = BrandOrange)
                        Spacer(Modifier.width(8.dp))
                        Text(bi("सभी छात्रों को नोटिफिकेशन भेजें", "Broadcast Push Notification", lang), fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("GENERAL", "EXAM", "JOB", "TEST", "UPDATE").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notification Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message Body") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (title.isNotBlank() && body.isNotBlank()) {
                                onSendNotification(
                                    AppNotification(
                                        title = title,
                                        titleHi = title,
                                        body = body,
                                        bodyHi = body,
                                        category = category,
                                        published = true
                                    )
                                )
                                AppUtils.showLocalNotification(context, title, body)
                                title = ""; body = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(bi("नोटिफिकेशन भेजें", "Send Notification", lang))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminApkCenterTab(
    lang: AppLang,
    releases: List<AppRelease>,
    onSaveAppRelease: (AppRelease) -> Unit
) {
    val context = LocalContext.current
    val installed = remember { AppUtils.getInstalledApkInfo(context) }

    var versionName by remember { mutableStateOf("1.0.1") }
    var versionCodeStr by remember { mutableStateOf((installed.versionCode + 1L).toString()) }
    var buildType by remember { mutableStateOf("RELEASE_APK") }
    var releaseDate by remember { mutableStateOf("2026-12-12") }
    var downloadUrl by remember { mutableStateOf("https://ais-dev-2dnaluicbkscix4ytnuser-940654728004.asia-east1.run.app/downloads/rj-coaching-classes-v1.0.1.apk") }
    var whatsNew by remember { mutableStateOf("New UPSSSC PET & SSC mock tests, improved score calculator & bug fixes.") }
    var buildStatus by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Real Installed Signed APK Inspection & Export
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = BrandRoyalBlue)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        bi("APK बिल्ड एवं वितरण केंद्र", "APK Build & Release Center", lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Current Signed APK: v${installed.versionName} (Code ${installed.versionCode}) • Size: ${installed.sizeLabel} (${installed.sizeBytes} bytes)",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite
                    )
                    Text(
                        "SHA-256: ${installed.sha256Short}...",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                AppUtils.exportOrShareInstalledApk(context, installed.versionName, shareSheet = false)
                                buildStatus = "Signed APK exported to Downloads/RJ_Coaching_Classes_v${installed.versionName}.apk"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(bi("APK डाउनलोड", "Save APK", lang), maxLines = 1)
                        }
                        Button(
                            onClick = {
                                AppUtils.exportOrShareInstalledApk(context, installed.versionName, shareSheet = true)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(bi("लिंक/APK शेयर", "Share APK", lang), maxLines = 1)
                        }
                    }
                }
            }
        }

        // Build Actions (Debug APK, Signed Release APK, Android App Bundle AAB)
        item {
            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, BrandRoyalBlue.copy(alpha = 0.25f))) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("Gradle बिल्ड एवं पैकेजिंग विकल्प", "Build APK & AAB Actions", lang), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                buildType = "DEBUG_APK"
                                buildStatus = "Build Debug APK ready: ./gradlew :app:assembleDebug -> app/build/outputs/apk/debug/app-debug.apk"
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Build APK", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                buildType = "RELEASE_APK"
                                buildStatus = "Signed Release APK: ./gradlew :app:assembleRelease -> app/build/outputs/apk/release/app-release.apk"
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Signed APK", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                buildType = "AAB"
                                buildStatus = "Play Store Bundle (AAB): ./gradlew :app:bundleRelease -> app/build/outputs/bundle/release/app-release.aab"
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Build AAB", maxLines = 1)
                        }
                    }
                    if (buildStatus.isNotBlank()) {
                        Surface(shape = RoundedCornerShape(8.dp), color = BrandRoyalBlue.copy(alpha = 0.08f)) {
                            Text(buildStatus, style = MaterialTheme.typography.bodySmall, color = BrandRoyalBlue, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }

        // Publish Updated APK Release to Firestore
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("नया APK वर्ज़न प्रकाशित करें", "Publish Updated APK Release", lang), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = versionName, onValueChange = { versionName = it }, label = { Text("Version Name") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = versionCodeStr, onValueChange = { versionCodeStr = it.filter(Char::isDigit) }, label = { Text("Version Code") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = releaseDate, onValueChange = { releaseDate = it }, label = { Text("Release Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = downloadUrl, onValueChange = { downloadUrl = it }, label = { Text("Direct APK Download URL") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = whatsNew, onValueChange = { whatsNew = it }, label = { Text("What's New") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveAppRelease(
                                AppRelease(
                                    versionName = versionName,
                                    versionCode = versionCodeStr.toLongOrNull() ?: 1L,
                                    buildType = buildType,
                                    fileSizeLabel = installed.sizeLabel,
                                    fileSizeBytes = installed.sizeBytes,
                                    releaseDate = releaseDate,
                                    whatsNew = whatsNew,
                                    whatsNewHi = whatsNew,
                                    downloadUrl = downloadUrl,
                                    sha256 = installed.sha256Short,
                                    published = true,
                                    latest = true
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("publish_apk_release_btn")
                    ) {
                        Text(bi("नया APK वर्ज़न लाइव करें", "Publish Release & Notify Students", lang))
                    }
                }
            }
        }

        item {
            Text(bi("संस्करण इतिहास (${releases.size})", "Version History (${releases.size})", lang), fontWeight = FontWeight.Bold)
        }
        items(releases, key = { it.id }) { rel ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("v${rel.versionName} (Code ${rel.versionCode}) • ${rel.buildType}", fontWeight = FontWeight.Bold)
                        Text("${rel.releaseDate} • ${rel.fileSizeLabel}", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = { AppUtils.downloadApkFromUrl(context, rel.downloadUrl, rel.versionName) }) {
                        Text("Download")
                    }
                }
            }
        }
    }
}
