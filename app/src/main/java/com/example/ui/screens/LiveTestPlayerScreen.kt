package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppCopy
import com.example.localization.AppLang
import com.example.localization.bi
import com.example.model.LeaderboardEntry
import com.example.model.Question
import com.example.model.TestAttempt
import com.example.model.TestSeries
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.util.AppUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun LiveTestPlayerScreen(
    lang: AppLang,
    series: TestSeries,
    questions: List<Question>,
    leaderboard: List<LeaderboardEntry>,
    onSubmitAttempt: suspend (
        series: TestSeries,
        correct: Int,
        wrong: Int,
        unattempted: Int,
        totalMarks: Double,
        maxMarks: Double,
        percentage: Double,
        timeTakenSeconds: Int
    ) -> Result<TestAttempt>,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (questions.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            EmptyStateCard(
                icon = Icons.Default.Timer,
                title = bi("इस टेस्ट में कोई प्रश्न नहीं है", "No Questions Found", lang),
                subtitle = bi("एडमिन पैनल से इस सीरीज में प्रश्न जोड़ें।", "Add questions to this series from Admin Panel.", lang)
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onExit, modifier = Modifier.fillMaxWidth()) {
                Text(bi("वापस जाएँ", "Go Back", lang))
            }
        }
        return
    }

    val totalSeconds = (series.durationMinutes.coerceAtLeast(1L) * 60L).toInt()
    var remainingSeconds by remember(series.id) { mutableIntStateOf(totalSeconds) }
    var currentIndex by remember(series.id) { mutableIntStateOf(0) }
    val selectedAnswers = remember(series.id) { mutableStateMapOf<Int, Int>() }
    val markedForReview = remember(series.id) { mutableStateMapOf<Int, Boolean>() }
    var showConfirmSubmit by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var submittedAttempt by remember(series.id) { mutableStateOf<TestAttempt?>(null) }

    fun finishTest() {
        if (isSubmitting || submittedAttempt != null) return
        isSubmitting = true
        var correct = 0
        var wrong = 0
        var unattempted = 0
        questions.forEachIndexed { idx, q ->
            val ans = selectedAnswers[idx]
            when {
                ans == null -> unattempted++
                ans.toLong() == q.correctIndex -> correct++
                else -> wrong++
            }
        }
        val totalMarks = (correct * series.marksPerQuestion) - (wrong * series.negativeMarking)
        val maxMarks = questions.size * series.marksPerQuestion
        val pct = if (maxMarks > 0.0) (totalMarks / maxMarks) * 100.0 else 0.0
        val timeTaken = (totalSeconds - remainingSeconds).coerceAtLeast(0)

        scope.launch {
            val res = onSubmitAttempt(
                series,
                correct,
                wrong,
                unattempted,
                totalMarks,
                maxMarks,
                pct,
                timeTaken
            )
            isSubmitting = false
            submittedAttempt = res.getOrElse {
                TestAttempt(
                    seriesId = series.id,
                    seriesTitle = series.title,
                    examTag = series.examTag,
                    totalQuestions = questions.size.toLong(),
                    correctCount = correct.toLong(),
                    wrongCount = wrong.toLong(),
                    unattemptedCount = unattempted.toLong(),
                    marksPerQuestion = series.marksPerQuestion,
                    negativeMarking = series.negativeMarking,
                    totalMarks = totalMarks,
                    maxMarks = maxMarks,
                    percentage = pct,
                    timeTakenSeconds = timeTaken.toLong()
                )
            }
        }
    }

    // Countdown timer
    LaunchedEffect(series.id, submittedAttempt) {
        while (submittedAttempt == null && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            if (remainingSeconds == 0) {
                finishTest()
            }
        }
    }

    val attempt = submittedAttempt
    if (attempt != null) {
        // Post-Test Result & Detailed Solution Analysis
        val estimatedRank = leaderboard.count { it.bestPercentage > attempt.percentage } + 1
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandRoyalBlue)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = bi("परीक्षा परिणाम विश्लेषण", "Test Result & Analysis", lang),
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = bi(series.titleHi.ifBlank { series.title }, series.title, lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandOrangeSoft
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "${String.format(Locale.US, "%.2f", attempt.totalMarks)} / ${String.format(Locale.US, "%.1f", attempt.maxMarks)}",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", attempt.percentage)}% • ${bi("अनुमानित रैंक", "Est. Rank", lang)}: #$estimatedRank",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrandOrangeSoft
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (attempt.percentage >= 40.0) SuccessGreen else BrandOrange
                            ) {
                                Text(
                                    text = if (attempt.percentage >= 40.0) bi("उत्तीर्ण", "PASS", lang) else bi("प्रयास करें", "IMPROVE", lang),
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(10.dp), color = PureWhite.copy(alpha = 0.16f), modifier = Modifier.weight(1f)) {
                                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${attempt.correctCount}", color = PureWhite, fontWeight = FontWeight.Bold)
                                    Text(bi("सही", "Correct", lang), style = MaterialTheme.typography.labelSmall, color = PureWhite)
                                }
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = PureWhite.copy(alpha = 0.16f), modifier = Modifier.weight(1f)) {
                                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${attempt.wrongCount}", color = PureWhite, fontWeight = FontWeight.Bold)
                                    Text(bi("गलत", "Wrong", lang), style = MaterialTheme.typography.labelSmall, color = PureWhite)
                                }
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = PureWhite.copy(alpha = 0.16f), modifier = Modifier.weight(1f)) {
                                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${attempt.unattemptedCount}", color = PureWhite, fontWeight = FontWeight.Bold)
                                    Text(bi("छोड़े गए", "Skipped", lang), style = MaterialTheme.typography.labelSmall, color = PureWhite)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { AppUtils.exportScorecardPdf(context, attempt) },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(bi("PDF स्कोरकार्ड", "PDF Report", lang))
                    }
                    OutlinedButton(
                        onClick = onExit,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(bi("पूर्ण करें", "Done", lang))
                    }
                }
            }

            item {
                Text(
                    text = bi("विस्तृत उत्तर एवं व्याख्या", "Detailed Solutions & Explanations", lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            itemsIndexed(questions) { idx, q ->
                val userChoice = selectedAnswers[idx]
                val isRight = userChoice != null && userChoice.toLong() == q.correctIndex
                val opts = if (lang == AppLang.HI && q.optionsHi.size == 4) q.optionsHi else q.options
                val qText = bi(q.questionTextHi.ifBlank { q.questionText }, q.questionText, lang)
                val expText = bi(q.explanationHi.ifBlank { q.explanation }, q.explanation, lang)

                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        when {
                            userChoice == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            isRight -> SuccessGreen
                            else -> ErrorRed
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Q${idx + 1}. $qText",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        opts.forEachIndexed { oIdx, opt ->
                            val isCorrectOpt = oIdx.toLong() == q.correctIndex
                            val isSelectedOpt = userChoice == oIdx
                            val bg = when {
                                isCorrectOpt -> SuccessGreenSoft
                                isSelectedOpt -> ErrorRedSoft
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${('A' + oIdx)}. $opt",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                    fontWeight = if (isCorrectOpt) FontWeight.Bold else FontWeight.Normal
                                )
                                if (isCorrectOpt) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                } else if (isSelectedOpt) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        if (expText.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandRoyalBlue.copy(alpha = 0.08f)
                            ) {
                                Text(
                                    text = "${bi("व्याख्या", "Explanation", lang)}: $expText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandRoyalBlue,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // Active Timed Test Player
    val currentQ = questions[currentIndex]
    val qText = bi(currentQ.questionTextHi.ifBlank { currentQ.questionText }, currentQ.questionText, lang)
    val opts = if (lang == AppLang.HI && currentQ.optionsHi.size == 4) currentQ.optionsHi else currentQ.options
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timeString = String.format(Locale.US, "%02d:%02d", mins, secs)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Timer & Progress Header
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrandRoyalBlue)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bi("प्रश्न ${currentIndex + 1} / ${questions.size}", "Question ${currentIndex + 1} / ${questions.size}", lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (remainingSeconds < 60) ErrorRed else BrandOrange
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(timeString, color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                    color = BrandOrange,
                    trackColor = PureWhite.copy(alpha = 0.25f)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Question Palette Strip
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(questions) { idx, _ ->
                val isCurrent = idx == currentIndex
                val isAnswered = selectedAnswers.containsKey(idx)
                val isMarked = markedForReview[idx] == true
                val bg = when {
                    isCurrent -> BrandRoyalBlue
                    isMarked -> BrandOrange
                    isAnswered -> SuccessGreen
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val fg = if (isCurrent || isMarked || isAnswered) PureWhite else MaterialTheme.colorScheme.onSurface
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .clickable { currentIndex = idx },
                    contentAlignment = Alignment.Center
                ) {
                    Text("${idx + 1}", color = fg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Question & 4 Options
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${currentQ.subject} • ${currentQ.chapter}",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandRoyalBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(
                                onClick = { markedForReview[currentIndex] = !(markedForReview[currentIndex] ?: false) }
                            ) {
                                Icon(
                                    if (markedForReview[currentIndex] == true) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null,
                                    tint = BrandOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(bi("समीक्षा", "Review", lang), color = BrandOrange)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = qText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            itemsIndexed(opts) { oIdx, optionText ->
                val isSelected = selectedAnswers[currentIndex] == oIdx
                Card(
                    onClick = { selectedAnswers[currentIndex] = oIdx },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) BrandRoyalBlue.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) BrandRoyalBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("option_$oIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) BrandRoyalBlue else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ('A' + oIdx).toString(),
                                color = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(optionText, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Bottom Navigation Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { if (currentIndex > 0) currentIndex-- },
                enabled = currentIndex > 0,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(bi("पिछला", "Prev", lang))
            }
            OutlinedButton(
                onClick = { selectedAnswers.remove(currentIndex) },
                modifier = Modifier.height(48.dp)
            ) {
                Text(bi("साफ", "Clear", lang))
            }
            if (currentIndex < questions.lastIndex) {
                Button(
                    onClick = { currentIndex++ },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(bi("अगला", "Next", lang))
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            } else {
                Button(
                    onClick = { showConfirmSubmit = true },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("submit_test_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
                    } else {
                        Text(AppCopy.submitTest(lang))
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        TextButton(
            onClick = { showConfirmSubmit = true },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(bi("अभी टेस्ट सबमिट करें (${selectedAnswers.size}/${questions.size} हल)", "Finish & Submit (${selectedAnswers.size}/${questions.size} answered)", lang))
        }
    }

    if (showConfirmSubmit) {
        AlertDialog(
            onDismissRequest = { showConfirmSubmit = false },
            title = { Text(bi("टेस्ट सबमिट करें?", "Submit Online Test?", lang)) },
            text = {
                Text(
                    bi(
                        "आपने ${questions.size} में से ${selectedAnswers.size} प्रश्न हल किए हैं। क्या आप सबमिट करना चाहते हैं?",
                        "You answered ${selectedAnswers.size} out of ${questions.size} questions. Submit now?",
                        lang
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmSubmit = false
                        finishTest()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) {
                    Text(AppCopy.submitTest(lang))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSubmit = false }) {
                    Text(bi("वापस", "Continue Test", lang))
                }
            }
        )
    }
}
