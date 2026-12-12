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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.localization.AppCopy
import com.example.localization.AppLang
import com.example.localization.bi
import com.example.model.CustomTest
import com.example.model.Question
import com.example.model.TestAttempt
import com.example.model.TestSeries
import com.example.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.util.AppUtils
import java.util.Locale

@Composable
fun TestSeriesScreen(
    lang: AppLang,
    initialCategory: String = "ALL",
    profile: UserProfile?,
    seriesList: List<TestSeries>,
    questions: List<Question>,
    customTests: List<CustomTest>,
    attempts: List<TestAttempt>,
    onStartSeries: (TestSeries) -> Unit,
    onStartCustomTest: (CustomTest) -> Unit,
    onPurchaseSeries: (TestSeries, String, () -> Unit) -> Unit,
    onOpenCreateTest: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var checkoutSeries by remember { mutableStateOf<TestSeries?>(null) }
    var selectedPayMethod by remember { mutableStateOf("UPI") }
    val enrolledIds = profile?.enrolledSeriesIds.orEmpty()

    val categories = listOf(
        "ALL" to bi("सभी", "All", lang),
        "PET" to "PET",
        "WEEKLY_FREE" to bi("साप्ताहिक", "Weekly Free", lang),
        "PAID" to bi("पेड सीरीज", "Paid", lang),
        "SUBJECT" to bi("विषयवार", "Subject", lang),
        "CHAPTER" to bi("अध्यायवार", "Chapter", lang),
        "FULL_MOCK" to bi("फुल मॉक", "Full Mock", lang),
        "QUIZ" to bi("क्विज़", "Quiz", lang)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(bi("टेस्ट सीरीज", "Test Series", lang)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(bi("कस्टम टेस्ट (${customTests.size})", "My Tests (${customTests.size})", lang)) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text(bi("रिपोर्ट (${attempts.size})", "History (${attempts.size})", lang)) }
            )
        }

        when (selectedTab) {
            0 -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { (key, label) ->
                        FilterChip(
                            selected = selectedCategory == key,
                            onClick = { selectedCategory = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandRoyalBlue,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }

                val filtered = seriesList.filter { s ->
                    when (selectedCategory) {
                        "ALL" -> true
                        "PAID" -> s.paidSeries || s.category == "PAID"
                        else -> s.category.equals(selectedCategory, ignoreCase = true)
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedButton(
                            onClick = onOpenCreateTest,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BrandOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("create_custom_test_shortcut")
                        ) {
                            Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = BrandOrange)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                bi("अपना कस्टम टेस्ट बनाएँ (Create Test)", "Create Your Own Custom Test", lang),
                                color = BrandOrange,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Quiz,
                                title = bi("कोई टेस्ट सीरीज नहीं मिली", "No Test Series Available", lang),
                                subtitle = bi("इस श्रेणी में जल्द ही टेस्ट जोड़े जाएंगे।", "Check back or switch category filter.", lang)
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { series ->
                            val isUnlocked = !series.paidSeries || series.priceInr == 0L || enrolledIds.contains(series.id)
                            val liveQCount = questions.count { it.seriesId == series.id }
                            val qCount = if (liveQCount > 0) liveQCount else series.questionCount.toInt()
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = BrandRoyalBlue.copy(alpha = 0.1f)
                                        ) {
                                            Text(
                                                text = "${series.examTag} • ${series.category}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BrandRoyalBlue,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (!series.paidSeries) SuccessGreen else if (isUnlocked) BrandRoyalBlue else BrandOrange
                                        ) {
                                            Text(
                                                text = when {
                                                    !series.paidSeries -> AppCopy.freeLabel(lang)
                                                    isUnlocked -> AppCopy.unlocked(lang)
                                                    else -> "₹${series.priceInr}"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PureWhite,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = bi(series.titleHi.ifBlank { series.title }, series.title, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = bi(series.descriptionHi.ifBlank { series.description }, series.description, lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandRoyalBlue)
                                            Spacer(Modifier.width(4.dp))
                                            Text("$qCount Qs", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandOrange)
                                            Spacer(Modifier.width(4.dp))
                                            Text("${series.durationMinutes} min", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Text(
                                            text = "+${series.marksPerQuestion} / -${series.negativeMarking}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    if (isUnlocked) {
                                        Button(
                                            onClick = { onStartSeries(series) },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("start_series_${series.id}")
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text(AppCopy.startTest(lang))
                                        }
                                    } else {
                                        Button(
                                            onClick = { checkoutSeries = series },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("unlock_series_${series.id}")
                                        ) {
                                            Icon(Icons.Default.Lock, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text(AppCopy.buyNow(series.priceInr.toInt(), lang))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Button(
                            onClick = onOpenCreateTest,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(bi("नया कस्टम टेस्ट बनाएँ", "Create New Custom Test", lang))
                        }
                    }
                    if (customTests.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.AddCircleOutline,
                                title = bi("कोई कस्टम टेस्ट नहीं", "No Custom Tests Yet", lang),
                                subtitle = bi("ऊपर दिए गए बटन से विषय और समय चुनकर टेस्ट बनाएँ।", "Build a custom practice test by topic & timer.", lang)
                            )
                        }
                    } else {
                        items(customTests, key = { it.id }) { ct ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, BrandRoyalBlue.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ct.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${ct.examTag} • ${ct.subject} • ${ct.questionIds.size} Qs • ${ct.durationMinutes} min",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = { onStartCustomTest(ct) },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue)
                                    ) {
                                        Text(bi("शुरू करें", "Start", lang))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (attempts.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.History,
                                title = bi("कोई टेस्ट इतिहास नहीं", "No Test History Yet", lang),
                                subtitle = bi("अपनी पहली परीक्षा सबमिट करने के बाद रिपोर्ट यहाँ देखें।", "Submit your first test to see detailed scorecards.", lang)
                            )
                        }
                    } else {
                        items(attempts, key = { it.id }) { att ->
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
                                        Text(
                                            att.seriesTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (att.percentage >= 50.0) SuccessGreen else BrandOrange
                                        ) {
                                            Text(
                                                text = String.format(Locale.US, "%.1f%%", att.percentage),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = PureWhite,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${bi("अंक", "Score", lang)}: ${String.format(Locale.US, "%.2f", att.totalMarks)} / ${String.format(Locale.US, "%.1f", att.maxMarks)}  •  ✓ ${att.correctCount}  ✗ ${att.wrongCount}  − ${att.unattemptedCount}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = { AppUtils.exportScorecardPdf(context, att) },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandOrange)
                                        Spacer(Modifier.width(6.dp))
                                        Text(bi("स्कोरकार्ड PDF डाउनलोड", "Export Scorecard PDF", lang))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Payment Checkout Dialog
    checkoutSeries?.let { series ->
        val methods = listOf(
            "UPI" to Pair(bi("UPI (PhonePe / GPay / Paytm)", "UPI (PhonePe / GPay / Paytm)", lang), Icons.Default.QrCode2),
            "CARD" to Pair(bi("डेबिट / क्रेडिट कार्ड", "Debit / Credit Card", lang), Icons.Default.CreditCard),
            "NET_BANKING" to Pair(bi("नेट बैंकिंग", "Net Banking", lang), Icons.Default.AccountBalance),
            "WALLET" to Pair(bi("मोबाइल वॉलेट", "Mobile Wallet", lang), Icons.Default.LockOpen)
        )
        AlertDialog(
            onDismissRequest = { checkoutSeries = null },
            title = {
                Text(
                    bi("सुरक्षित पेमेंट गेटवे", "Secure Payment Checkout", lang),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = bi(series.titleHi.ifBlank { series.title }, series.title, lang),
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandRoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = bi("कुल देय राशि: ₹${series.priceInr}", "Total Payable: ₹${series.priceInr}", lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandOrange,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    methods.forEach { (key, info) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPayMethod == key,
                                onClick = { selectedPayMethod = key }
                            )
                            Icon(info.second, contentDescription = null, modifier = Modifier.size(18.dp), tint = BrandRoyalBlue)
                            Spacer(Modifier.width(8.dp))
                            Text(info.first, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(
                        text = bi(
                            "भुगतान के तुरंत बाद टेस्ट सीरीज स्वतः अनलॉक हो जाएगी। सहायता: ${AppCopy.OWNER_MOBILE}",
                            "Course unlocks immediately after payment. Support: ${AppCopy.OWNER_MOBILE}",
                            lang
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPurchaseSeries(series, selectedPayMethod) {
                            checkoutSeries = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier.testTag("confirm_payment_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(bi("₹${series.priceInr} भुगतान करें", "Pay ₹${series.priceInr}", lang))
                }
            },
            dismissButton = {
                TextButton(onClick = { checkoutSeries = null }) {
                    Text(bi("रद्द करें", "Cancel", lang))
                }
            }
        )
    }
}

@Composable
fun CreateTestScreen(
    lang: AppLang,
    allQuestions: List<Question>,
    onCreateAndStart: (title: String, examTag: String, subject: String, questionIds: List<String>, durationMin: Long, negMark: Double) -> Unit
) {
    var title by remember { mutableStateOf("My Custom Practice Test") }
    var selectedExam by remember { mutableStateOf("ALL") }
    var selectedSubject by remember { mutableStateOf("ALL") }
    var questionCount by remember { mutableFloatStateOf(5f) }
    var durationMinutes by remember { mutableFloatStateOf(15f) }
    var negativeMarking by remember { mutableFloatStateOf(0.25f) }

    val subjects = listOf("ALL") + allQuestions.map { it.subject }.distinct().sorted()
    val exams = listOf("ALL", "UPSSSC PET", "SSC", "Railway", "Police", "Lekhpal", "Teaching")
    val matching = allQuestions.filter { q ->
        (selectedSubject == "ALL" || q.subject.equals(selectedSubject, ignoreCase = true))
    }
    val maxSelectable = matching.size.coerceAtLeast(1).toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = bi("कस्टम ऑनलाइन टेस्ट बनाएँ", "Create Custom Online Test", lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = bi(
                    "प्रश्न बैंक (${allQuestions.size} उपलब्ध प्रश्न) से विषय, समय व नकारात्मक अंकन चुनें।",
                    "Pick subject, duration & negative marking from ${allQuestions.size} live questions.",
                    lang
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(bi("टेस्ट का नाम", "Test Title", lang)) },
                modifier = Modifier.fillMaxWidth().testTag("custom_test_title_input")
            )
        }

        item {
            Text(bi("परीक्षा श्रेणी", "Exam Tag", lang), style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(exams) { ex ->
                    FilterChip(
                        selected = selectedExam == ex,
                        onClick = { selectedExam = ex },
                        label = { Text(ex) }
                    )
                }
            }
        }

        item {
            Text(bi("विषय चुनें", "Select Subject", lang), style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects) { sub ->
                    FilterChip(
                        selected = selectedSubject == sub,
                        onClick = { selectedSubject = sub },
                        label = { Text(sub) }
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val actualQ = questionCount.toInt().coerceIn(1, matching.size.coerceAtLeast(1))
                    Text(
                        bi("प्रश्नों की संख्या: $actualQ (उपलब्ध: ${matching.size})", "Questions: $actualQ (Available: ${matching.size})", lang),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = questionCount.coerceAtMost(maxSelectable),
                        onValueChange = { questionCount = it },
                        valueRange = 1f..maxSelectable.coerceAtLeast(1.1f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        bi("समय सीमा: ${durationMinutes.toInt()} मिनट", "Duration: ${durationMinutes.toInt()} minutes", lang),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = durationMinutes,
                        onValueChange = { durationMinutes = it },
                        valueRange = 5f..120f
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        bi("नकारात्मक अंकन: -${String.format(Locale.US, "%.2f", negativeMarking)}", "Negative Marking: -${String.format(Locale.US, "%.2f", negativeMarking)}", lang),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.0f, 0.25f, 0.33f, 0.50f).forEach { neg ->
                            FilterChip(
                                selected = kotlin.math.abs(negativeMarking - neg) < 0.01f,
                                onClick = { negativeMarking = neg },
                                label = { Text("-$neg") }
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val chosen = matching.shuffled().take(questionCount.toInt().coerceAtLeast(1)).map { it.id }
                    if (chosen.isNotEmpty()) {
                        onCreateAndStart(
                            title,
                            if (selectedExam == "ALL") "UPSSSC PET" else selectedExam,
                            selectedSubject,
                            chosen,
                            durationMinutes.toLong(),
                            negativeMarking.toDouble()
                        )
                    }
                },
                enabled = matching.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("launch_custom_test_btn")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(bi("टेस्ट बनाएँ और शुरू करें", "Save & Start Test", lang))
            }
        }
    }
}
