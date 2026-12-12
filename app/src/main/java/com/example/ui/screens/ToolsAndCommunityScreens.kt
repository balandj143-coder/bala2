package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.signOutUser
import com.example.localization.AppCopy
import com.example.localization.AppLang
import com.example.localization.bi
import com.example.model.AdmissionEnquiry
import com.example.model.AppNotification
import com.example.model.LeaderboardEntry
import com.example.model.PaymentRecord
import com.example.model.TestAttempt
import com.example.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FounderBannerCard
import com.example.ui.theme.BrandDeepNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.util.AppUtils
import java.util.Locale

@Composable
fun ScoreAndRankCalculatorScreen(
    lang: AppLang,
    initialModeRank: Boolean,
    leaderboard: List<LeaderboardEntry>,
    myAttempts: List<TestAttempt>
) {
    var correctStr by remember { mutableStateOf("75") }
    var wrongStr by remember { mutableStateOf("12") }
    var unattemptedStr by remember { mutableStateOf("13") }
    var marksPerQStr by remember { mutableStateOf("1.0") }
    var negativeStr by remember { mutableStateOf("0.25") }

    val correct = correctStr.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val wrong = wrongStr.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val unattempted = unattemptedStr.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val marksPerQ = marksPerQStr.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 1.0
    val negative = negativeStr.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val totalQuestions = (correct + wrong + unattempted).coerceAtLeast(1)
    val maxMarks = totalQuestions * marksPerQ
    val positiveMarks = correct * marksPerQ
    val negativeDeducted = wrong * negative
    val totalMarks = positiveMarks - negativeDeducted
    val percentage = if (maxMarks > 0.0) (totalMarks / maxMarks) * 100.0 else 0.0

    // Estimated rank computed against real submitted results in Firestore
    val totalStudentsInDb = leaderboard.size
    val higherCount = leaderboard.count { it.bestPercentage > percentage }
    val estimatedRank = higherCount + 1
    val percentile = if (totalStudentsInDb > 0) {
        ((totalStudentsInDb - higherCount).toDouble() / totalStudentsInDb.toDouble()) * 100.0
    } else 100.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandRoyalBlue)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (initialModeRank) Icons.Default.EmojiEvents else Icons.Default.Calculate,
                            contentDescription = null,
                            tint = BrandOrangeSoft
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = bi("स्कोर और रैंक कैलकुलेटर", "Score & Rank Calculator", lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${String.format(Locale.US, "%.2f", totalMarks)} / ${String.format(Locale.US, "%.1f", maxMarks)}",
                                style = MaterialTheme.typography.displaySmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${bi("प्रतिशत", "Percentage", lang)}: ${String.format(Locale.US, "%.2f", percentage)}%",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrandOrangeSoft
                            )
                        }
                        Surface(shape = RoundedCornerShape(14.dp), color = BrandOrange) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(bi("अनुमानित रैंक", "Est. Rank", lang), style = MaterialTheme.typography.labelSmall, color = PureWhite)
                                Text("#$estimatedRank / ${totalStudentsInDb.coerceAtLeast(1)}", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = bi(
                            "वास्तविक सबमिट टेस्ट डेटा ($totalStudentsInDb छात्र) के आधार पर पर्सेंटाइल: ${String.format(Locale.US, "%.1f", percentile)}%",
                            "Based on actual submitted test records ($totalStudentsInDb students) • Percentile: ${String.format(Locale.US, "%.1f", percentile)}%",
                            lang
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = correctStr,
                            onValueChange = { correctStr = it.filter(Char::isDigit) },
                            label = { Text(bi("सही उत्तर", "Correct", lang)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("calc_correct_input")
                        )
                        OutlinedTextField(
                            value = wrongStr,
                            onValueChange = { wrongStr = it.filter(Char::isDigit) },
                            label = { Text(bi("गलत उत्तर", "Wrong", lang)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("calc_wrong_input")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = unattemptedStr,
                            onValueChange = { unattemptedStr = it.filter(Char::isDigit) },
                            label = { Text(bi("छोड़े गए प्रश्न", "Unattempted", lang)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = marksPerQStr,
                            onValueChange = { marksPerQStr = it },
                            label = { Text(bi("अंक / प्रश्न", "Marks / Q", lang)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = negativeStr,
                        onValueChange = { negativeStr = it },
                        label = { Text(bi("नकारात्मक अंकन (प्रति गलत)", "Negative Marking (per wrong)", lang)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = bi(
                            "गणना: +${String.format(Locale.US, "%.2f", positiveMarks)} (सही) − ${String.format(Locale.US, "%.2f", negativeDeducted)} (नकारात्मक) = ${String.format(Locale.US, "%.2f", totalMarks)}",
                            "Breakdown: +${String.format(Locale.US, "%.2f", positiveMarks)} (Correct) − ${String.format(Locale.US, "%.2f", negativeDeducted)} (Negative) = ${String.format(Locale.US, "%.2f", totalMarks)}",
                            lang
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandRoyalBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (myAttempts.isNotEmpty()) {
            item {
                Text(
                    bi("अपना पिछला टेस्ट चुनकर ऑटो-भरें", "Auto-fill from Your Recent Attempt", lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(myAttempts.take(4), key = { it.id }) { att ->
                OutlinedButton(
                    onClick = {
                        correctStr = att.correctCount.toString()
                        wrongStr = att.wrongCount.toString()
                        unattemptedStr = att.unattemptedCount.toString()
                        marksPerQStr = att.marksPerQuestion.toString()
                        negativeStr = att.negativeMarking.toString()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("${att.seriesTitle} • ${String.format(Locale.US, "%.1f%%", att.percentage)}")
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    lang: AppLang,
    entries: List<LeaderboardEntry>,
    currentUserId: String
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = BrandRoyalBlue)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            bi("ऑल-स्टूडेंट रैंक लीडरबोर्ड", "Live Student Leaderboard", lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            bi("सबमिट किए गए वास्तविक टेस्ट परिणामों पर आधारित", "Ranked by verified submitted test performance", lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandOrangeSoft
                        )
                    }
                }
            }
        }

        if (entries.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Leaderboard,
                    title = bi("अभी कोई रैंक नहीं", "Leaderboard Empty", lang),
                    subtitle = bi("टेस्ट सबमिट करें और नंबर-1 रैंक प्राप्त करें!", "Complete an online test to appear on the leaderboard.", lang)
                )
            }
        } else {
            itemsIndexed(entries, key = { _, e -> e.id }) { idx, entry ->
                val isMe = entry.userId == currentUserId
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isMe) BrandOrangeSoft else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        if (isMe) 2.dp else 1.dp,
                        if (isMe) BrandOrange else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (idx < 3) BrandOrange else BrandRoyalBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("#${idx + 1}", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.studentName + if (isMe) " (${bi("आप", "You", lang)})" else "",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${entry.examTag} • ${entry.testsCompleted} ${bi("टेस्ट", "tests", lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${String.format(Locale.US, "%.1f", entry.bestPercentage)}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandRoyalBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.2f", entry.bestMarks)} pts",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JoinUsScreen(
    lang: AppLang,
    profile: UserProfile?,
    myEnquiries: List<AdmissionEnquiry>,
    onSubmitEnquiry: (name: String, mobile: String, email: String, qual: String, exam: String, msg: String, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var name by remember(profile) { mutableStateOf(profile?.displayName ?: "") }
    var mobile by remember(profile) { mutableStateOf(profile?.phone ?: "") }
    var email by remember(profile) { mutableStateOf(profile?.email ?: "") }
    var qualification by remember(profile) { mutableStateOf(profile?.qualification ?: "Graduate") }
    var examPref by remember(profile) { mutableStateOf(profile?.targetExam ?: "UPSSSC PET") }
    var message by remember { mutableStateOf("") }
    var submittedBanner by remember { mutableStateOf(false) }

    val exams = listOf("UPSSSC PET", "SSC CGL/CHSL", "Railway NTPC", "UP Police", "UP Lekhpal", "Teaching TET")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FounderBannerCard(lang = lang)
        }

        item {
            Card(shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        bi("प्रवेश पूछताछ फॉर्म (Join Us)", "Admission Enquiry Form", lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = BrandRoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(bi("छात्र का नाम *", "Student Name *", lang)) },
                        modifier = Modifier.fillMaxWidth().testTag("enquiry_name_input")
                    )
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it.filter { ch -> ch.isDigit() || ch == '+' } },
                        label = { Text(bi("मोबाइल नंबर *", "Mobile Number *", lang)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("enquiry_mobile_input")
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(bi("ईमेल *", "Email *", lang)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth().testTag("enquiry_email_input")
                    )
                    OutlinedTextField(
                        value = qualification,
                        onValueChange = { qualification = it },
                        label = { Text(bi("शैक्षिक योग्यता *", "Qualification *", lang)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(bi("परीक्षा प्राथमिकता", "Exam Preference", lang), style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        exams.take(3).forEach { ex ->
                            FilterChip(
                                selected = examPref == ex,
                                onClick = { examPref = ex },
                                label = { Text(ex, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        exams.drop(3).forEach { ex ->
                            FilterChip(
                                selected = examPref == ex,
                                onClick = { examPref = ex },
                                label = { Text(ex, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text(bi("संदेश / बैच विवरण", "Message", lang)) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSubmitEnquiry(name, mobile, email, qualification, examPref, message) {
                                message = ""
                                submittedBanner = true
                            }
                        },
                        enabled = name.isNotBlank() && mobile.length >= 8 && email.contains("@"),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_enquiry_btn")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(bi("पूछताछ सबमिट करें", "Submit Enquiry", lang))
                    }

                    Button(
                        onClick = {
                            val waMsg = "नमस्ते R.J Coaching Classes! नाम: $name, मोबाइल: $mobile, परीक्षा: $examPref, योग्यता: $qualification। संदेश: $message"
                            AppUtils.openWhatsAppEnquiry(context, waMsg)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("whatsapp_enquiry_btn")
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(bi("WhatsApp पर पूछताछ करें (${AppCopy.OWNER_MOBILE})", "WhatsApp Enquiry (${AppCopy.OWNER_MOBILE})", lang))
                    }

                    if (submittedBanner) {
                        Surface(shape = RoundedCornerShape(10.dp), color = SuccessGreen.copy(alpha = 0.12f)) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    bi("आपकी पूछताछ सफलतापूर्वक दर्ज हो गई है!", "Your admission enquiry has been submitted!", lang),
                                    color = SuccessGreen,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        if (myEnquiries.isNotEmpty()) {
            item {
                Text(bi("मेरी पूर्व पूछताछ", "My Previous Enquiries", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(myEnquiries, key = { it.id }) { enq ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(enq.examPreference, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(8.dp), color = BrandRoyalBlue) {
                                Text(enq.status, color = PureWhite, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                        Text("${enq.studentName} • ${enq.mobile}", style = MaterialTheme.typography.bodySmall)
                        if (enq.adminNote.isNotBlank()) {
                            Text("Admin: ${enq.adminNote}", style = MaterialTheme.typography.bodySmall, color = BrandOrange)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutAndContactScreen(
    lang: AppLang,
    isContactFocus: Boolean,
    onOpenJoinUs: () -> Unit,
    onOpenDownloadApp: () -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = BrandRoyalBlue)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.founder_rj_photo),
                        contentDescription = "R.J Coaching Director Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .border(3.dp, BrandOrange, CircleShape)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(AppCopy.BRAND_NAME, style = MaterialTheme.typography.headlineSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                    Text(AppCopy.TAGLINE, style = MaterialTheme.typography.bodyMedium, color = BrandOrangeSoft)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = bi("मोबाइल / हेल्पलाइन: ${AppCopy.OWNER_MOBILE}", "Mobile / Helpline: ${AppCopy.OWNER_MOBILE}", lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isContactFocus) bi("संपर्क विवरण", "Contact Us", lang) else bi("संस्थान के बारे में", "About R.J Coaching Classes", lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = BrandRoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = bi(
                            "R.J Coaching Classes भारत के प्रतियोगी परीक्षा छात्रों (UPSSSC PET, SSC, रेलवे, UP पुलिस, लेखपाल, TET/CTET) के लिए समर्पित डिजिटल एवं ऑफलाइन शिक्षण मंच है। यहाँ द्विभाषी (हिंदी + अंग्रेजी) मॉक टेस्ट, सटीक रैंक विश्लेषण, PDF नोट्स और जॉब अलर्ट उपलब्ध हैं।",
                            "R.J Coaching Classes empowers aspirants preparing for UPSSSC PET, SSC, Railway, Police, Lekhpal, and Teaching exams with bilingual test series, live rank analytics, curated PDF books, and real-time job alerts.",
                            lang
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { AppUtils.dialOwner(context) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(bi("कॉल करें", "Call ${AppCopy.OWNER_MOBILE}", lang))
                }
                Button(
                    onClick = { AppUtils.openWhatsAppEnquiry(context, "Hello R.J Coaching Classes!") },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp")
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onOpenJoinUs, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text(bi("एडमिशन फॉर्म", "Join Us Form", lang))
                }
                OutlinedButton(onClick = onOpenDownloadApp, modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(bi("APK डाउनलोड", "Download App", lang))
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    lang: AppLang,
    notifications: List<AppNotification>
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && notifications.isNotEmpty()) {
            val first = notifications.first()
            AppUtils.showLocalNotification(
                context,
                bi(first.titleHi, first.title, lang),
                bi(first.bodyHi, first.body, lang)
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else if (notifications.isNotEmpty()) {
                        val first = notifications.first()
                        AppUtils.showLocalNotification(context, bi(first.titleHi, first.title, lang), bi(first.bodyHi, first.body, lang))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = BrandOrange)
                Spacer(Modifier.width(8.dp))
                Text(bi("पुश नोटिफिकेशन अलर्ट सक्रिय करें", "Enable Device Push Alerts", lang))
            }
        }

        if (notifications.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Notifications,
                    title = bi("कोई सूचना नहीं", "No Notifications", lang),
                    subtitle = bi("एडमिन द्वारा भेजी गई घोषणाएँ यहाँ दिखेंगी।", "Admin announcements appear here.", lang)
                )
            }
        } else {
            items(notifications, key = { it.id }) { n ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BrandRoyalBlue.copy(alpha = 0.25f))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Surface(shape = RoundedCornerShape(8.dp), color = BrandOrange.copy(alpha = 0.14f)) {
                            Text(
                                n.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandOrange,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(bi(n.titleHi, n.title, lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(bi(n.bodyHi, n.body, lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun StudentProfileScreen(
    lang: AppLang,
    profile: UserProfile?,
    isAdmin: Boolean,
    payments: List<PaymentRecord>,
    onUpdateProfile: (name: String, phone: String, targetExam: String, qualification: String) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenDownloadApp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var name by remember(profile) { mutableStateOf(profile?.displayName ?: "") }
    var phone by remember(profile) { mutableStateOf(profile?.phone ?: "") }
    var targetExam by remember(profile) { mutableStateOf(profile?.targetExam ?: "UPSSSC PET") }
    var qualification by remember(profile) { mutableStateOf(profile?.qualification ?: "") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandRoyalBlue)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(BrandOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = PureWhite, modifier = Modifier.size(30.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            profile?.displayName ?: "Student",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            profile?.email ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandOrangeSoft
                        )
                        Text(
                            "${bi("कुल अंक", "Total Score", lang)}: ${String.format(Locale.US, "%.1f", profile?.totalScore ?: 0.0)} • ${profile?.testsTaken ?: 0} ${bi("टेस्ट", "tests", lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite
                        )
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                Button(
                    onClick = onOpenAdmin,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_admin_btn")
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(bi("एडमिन पैनल खोलें", "Open Secure Admin Panel", lang))
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(bi("प्रोफ़ाइल संपादित करें", "Edit Profile", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(bi("नाम", "Full Name", lang)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(bi("मोबाइल", "Mobile", lang)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = targetExam, onValueChange = { targetExam = it }, label = { Text(bi("लक्ष्य परीक्षा", "Target Exam", lang)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = qualification, onValueChange = { qualification = it }, label = { Text(bi("योग्यता", "Qualification", lang)) }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { onUpdateProfile(name, phone, targetExam, qualification) },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(bi("प्रोफ़ाइल सहेजें", "Save Profile", lang))
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onToggleLanguage, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("${bi("भाषा", "Language", lang)}: ${lang.label}")
                }
                OutlinedButton(onClick = onOpenDownloadApp, modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("APK")
                }
            }
        }

        item {
            Text(bi("भुगतान इतिहास (Payment History)", "Payment History", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (payments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Payment,
                    title = bi("कोई भुगतान रिकॉर्ड नहीं", "No Payments Yet", lang),
                    subtitle = bi("पेड टेस्ट सीरीज खरीदने पर रसीद यहाँ दिखेगी।", "Receipts for paid test series appear here.", lang)
                )
            }
        } else {
            items(payments, key = { it.id }) { pay ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(pay.seriesTitle, fontWeight = FontWeight.Bold)
                            Text("${pay.paymentMethod} • ${pay.transactionRef}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text("₹${pay.amountInr}", color = SuccessGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { signOutUser(credentialManager, scope) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(bi("साइन आउट करें", "Sign Out", lang))
            }
        }
    }
}
