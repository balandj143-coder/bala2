package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppCopy
import com.example.localization.AppLang
import com.example.localization.bi
import com.example.model.AppNotification
import com.example.model.AppRelease
import com.example.model.LeaderboardEntry
import com.example.model.TestAttempt
import com.example.model.TestSeries
import com.example.model.UserProfile
import com.example.ui.components.FounderBannerCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatBadgeCard
import com.example.ui.theme.BrandDeepNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.util.AppUtils
import java.util.Locale

data class DashboardSectionItem(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val icon: ImageVector,
    val accent: Color,
    val route: String
)

object AppRoutes {
    const val HOME = "home"
    const val TESTS = "tests"
    const val STUDY = "study"
    const val JOBS = "jobs"
    const val PROFILE = "profile"
    const val ADMIN = "admin"
    const val DOWNLOAD_APP = "download_app"
    const val CREATE_TEST = "create_test"
    const val DAILY_PRACTICE = "daily_practice"
    const val TIMETABLE = "timetable"
    const val SCORE_CALC = "score_calc"
    const val RANK_CALC = "rank_calc"
    const val LEADERBOARD = "leaderboard"
    const val JOIN_US = "join_us"
    const val ABOUT_US = "about_us"
    const val CONTACT_US = "contact_us"
    const val NOTIFICATIONS = "notifications"
    const val LIVE_TEST = "live_test"
    const val STUDY_FILTERED = "study_filtered"
    const val TESTS_FILTERED = "tests_filtered"
    const val JOBS_FILTERED = "jobs_filtered"
}

@Composable
fun HomeDashboardScreen(
    lang: AppLang,
    profile: UserProfile?,
    isAdmin: Boolean,
    seriesList: List<TestSeries>,
    attempts: List<TestAttempt>,
    leaderboard: List<LeaderboardEntry>,
    notifications: List<AppNotification>,
    latestRelease: AppRelease?,
    onNavigate: (String) -> Unit,
    onStartSeries: (TestSeries) -> Unit
) {
    val context = LocalContext.current
    val installedInfo = AppUtils.getInstalledApkInfo(context)
    val hasUpdate = latestRelease != null && latestRelease.versionCode > installedInfo.versionCode

    val all25Sections = listOf(
        DashboardSectionItem("s1", "PET टेस्ट सीरीज", "PET Test Series", Icons.Default.School, BrandRoyalBlue, "${AppRoutes.TESTS_FILTERED}/PET"),
        DashboardSectionItem("s2", "फ्री साप्ताहिक टेस्ट", "Free Weekly Test", Icons.Default.Bolt, BrandOrange, "${AppRoutes.TESTS_FILTERED}/WEEKLY_FREE"),
        DashboardSectionItem("s3", "पेड टेस्ट सीरीज", "Paid Test Series", Icons.Default.Star, BrandRoyalBlue, "${AppRoutes.TESTS_FILTERED}/PAID"),
        DashboardSectionItem("s4", "पिछले वर्ष के पेपर", "Previous Year Papers", Icons.Default.Description, BrandOrange, "${AppRoutes.STUDY_FILTERED}/PYQ"),
        DashboardSectionItem("s5", "PDF पुस्तकें", "PDF Books", Icons.AutoMirrored.Filled.MenuBook, BrandRoyalBlue, "${AppRoutes.STUDY_FILTERED}/PDF_BOOK"),
        DashboardSectionItem("s6", "जॉब अलर्ट", "Job Alerts", Icons.Default.Campaign, BrandOrange, "${AppRoutes.JOBS_FILTERED}/ALL"),
        DashboardSectionItem("s7", "क्लास नोट्स", "Class Notes", Icons.Default.LibraryBooks, BrandRoyalBlue, "${AppRoutes.STUDY_FILTERED}/CLASS_NOTES"),
        DashboardSectionItem("s8", "परीक्षा पाठ्यक्रम", "Exam Syllabus", Icons.AutoMirrored.Filled.Assignment, BrandOrange, "${AppRoutes.STUDY_FILTERED}/SYLLABUS"),
        DashboardSectionItem("s9", "टेस्ट बनाएँ", "Create Test", Icons.Default.Create, BrandRoyalBlue, AppRoutes.CREATE_TEST),
        DashboardSectionItem("s10", "ऑनलाइन क्विज़", "Online Quiz", Icons.Default.Quiz, BrandOrange, "${AppRoutes.TESTS_FILTERED}/QUIZ"),
        DashboardSectionItem("s11", "दैनिक करंट अफेयर्स", "Daily Current Affairs", Icons.Default.Newspaper, BrandRoyalBlue, "${AppRoutes.STUDY_FILTERED}/CA"),
        DashboardSectionItem("s12", "दैनिक अभ्यास प्रश्न", "Daily Practice Qs", Icons.Default.FactCheck, BrandOrange, AppRoutes.DAILY_PRACTICE),
        DashboardSectionItem("s13", "नई सरकारी भर्तियाँ", "New Vacancies", Icons.Default.WorkOutline, BrandRoyalBlue, "${AppRoutes.JOBS_FILTERED}/VACANCY"),
        DashboardSectionItem("s14", "एडमिट कार्ड", "Admit Card", Icons.Default.Badge, BrandOrange, "${AppRoutes.JOBS_FILTERED}/ADMIT_CARD"),
        DashboardSectionItem("s15", "उत्तर कुंजी", "Answer Key", Icons.Default.Key, BrandRoyalBlue, "${AppRoutes.JOBS_FILTERED}/ANSWER_KEY"),
        DashboardSectionItem("s16", "परीक्षा परिणाम", "Exam Results", Icons.Default.AssignmentTurnedIn, BrandOrange, "${AppRoutes.JOBS_FILTERED}/RESULT"),
        DashboardSectionItem("s17", "स्टडी टाइम टेबल", "Study Time Table", Icons.Default.CalendarMonth, BrandRoyalBlue, AppRoutes.TIMETABLE),
        DashboardSectionItem("s18", "स्कोर कैलकुलेटर", "Score Calculator", Icons.Default.Calculate, BrandOrange, AppRoutes.SCORE_CALC),
        DashboardSectionItem("s19", "रैंक कैलकुलेटर", "Rank Calculator", Icons.Default.EmojiEvents, BrandRoyalBlue, AppRoutes.RANK_CALC),
        DashboardSectionItem("s20", "लीडरबोर्ड", "Leaderboard", Icons.Default.Leaderboard, BrandOrange, AppRoutes.LEADERBOARD),
        DashboardSectionItem("s21", "हमसे जुड़ें (प्रवेश)", "Join Us", Icons.Default.GroupAdd, BrandRoyalBlue, AppRoutes.JOIN_US),
        DashboardSectionItem("s22", "हमारे बारे में", "About Us", Icons.Default.Info, BrandOrange, AppRoutes.ABOUT_US),
        DashboardSectionItem("s23", "संपर्क करें", "Contact Us", Icons.Default.ContactPhone, BrandRoyalBlue, AppRoutes.CONTACT_US),
        DashboardSectionItem("s24", "सूचनाएँ", "Notifications", Icons.Default.Notifications, BrandOrange, AppRoutes.NOTIFICATIONS),
        DashboardSectionItem("s25", "छात्र प्रोफ़ाइल", "Student Profile", Icons.Default.Person, BrandRoyalBlue, AppRoutes.PROFILE)
    )

    val myRank = profile?.userId?.let { uid ->
        val idx = leaderboard.indexOfFirst { it.userId == uid }
        if (idx >= 0) "#${idx + 1}" else "-"
    } ?: "-"
    val bestPct = attempts.maxOfOrNull { it.percentage }?.let {
        String.format(Locale.US, "%.0f%%", it)
    } ?: "--"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Greeting Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandRoyalBlue)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(BrandDeepNavy, BrandRoyalBlue, BrandOrange.copy(alpha = 0.85f))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Image(
                                    painter = painterResource(id = R.drawable.rj_coaching_icon_1797090026994),
                                    contentDescription = "Logo",
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.5.dp, PureWhite, RoundedCornerShape(14.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = bi(
                                            "नमस्ते, ${profile?.displayName ?: "विद्यार्थी"}",
                                            "Hello, ${profile?.displayName ?: "Student"}",
                                            lang
                                        ),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${profile?.targetExam ?: "UPSSSC PET"} • ${AppCopy.TAGLINE}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandOrangeSoft
                                    )
                                }
                            }
                            if (isAdmin) {
                                Surface(
                                    onClick = { onNavigate(AppRoutes.ADMIN) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = BrandOrange,
                                    modifier = Modifier.testTag("open_admin_panel_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.AdminPanelSettings,
                                            contentDescription = "Admin",
                                            tint = PureWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Admin", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatBadgeCard(
                                value = "${attempts.size}",
                                label = bi("कुल टेस्ट", "Tests Taken", lang),
                                accent = BrandRoyalBlue,
                                modifier = Modifier.weight(1f)
                            )
                            StatBadgeCard(
                                value = bestPct,
                                label = bi("सर्वश्रेष्ठ %", "Best Score", lang),
                                accent = BrandOrange,
                                modifier = Modifier.weight(1f)
                            )
                            StatBadgeCard(
                                value = myRank,
                                label = bi("लाइव रैंक", "Live Rank", lang),
                                accent = SuccessGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // In-App Update Notification Banner
        if (hasUpdate && latestRelease != null) {
            item {
                Card(
                    onClick = { onNavigate(AppRoutes.DOWNLOAD_APP) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandOrangeSoft),
                    border = BorderStroke(1.5.dp, BrandOrange),
                    modifier = Modifier.testTag("in_app_update_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.SystemUpdate,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bi(
                                    "नया ऐप अपडेट उपलब्ध: v${latestRelease.versionName}",
                                    "New App Update Available: v${latestRelease.versionName}",
                                    lang
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = BrandDeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = bi(
                                    "नवीनतम APK (${latestRelease.fileSizeLabel}) डाउनलोड करने के लिए टैप करें।",
                                    "Tap to download latest APK (${latestRelease.fileSizeLabel}).",
                                    lang
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.Download, contentDescription = null, tint = BrandRoyalBlue)
                    }
                }
            }
        }

        // Founder Banner with Photo & Mobile 8934926614
        item {
            FounderBannerCard(lang = lang)
        }

        // Quick Action Row: Download App + Admin Panel (if admin)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onNavigate(AppRoutes.DOWNLOAD_APP) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("download_app_quick_btn")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(bi("ऐप डाउनलोड (APK)", "Download APK", lang), maxLines = 1)
                }
                Button(
                    onClick = { onNavigate(AppRoutes.JOIN_US) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("join_us_quick_btn")
                ) {
                    Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(bi("एडमिशन / Join Us", "Join Coaching", lang), maxLines = 1)
                }
            }
        }

        // Live Featured Test Series Carousel
        if (seriesList.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    title = bi("लाइव टेस्ट सीरीज", "Featured Test Series", lang),
                    subtitle = bi("तुरंत ऑनलाइन परीक्षा शुरू करें", "Start bilingual timed tests now", lang),
                    actionLabel = bi("सभी देखें", "View All", lang),
                    onAction = { onNavigate(AppRoutes.TESTS) }
                )
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(seriesList.take(5), key = { it.id }) { series ->
                        Card(
                            onClick = { onStartSeries(series) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, BrandRoyalBlue.copy(alpha = 0.2f)),
                            modifier = Modifier.width(235.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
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
                                            text = series.examTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandRoyalBlue,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (series.paidSeries) BrandOrange else SuccessGreen
                                    ) {
                                        Text(
                                            text = if (series.paidSeries) "₹${series.priceInr}" else AppCopy.freeLabel(lang),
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
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${series.durationMinutes} min • -${series.negativeMarking} Neg",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // All 25 Student Modules Grid (rendered cleanly in 3-column rows inside LazyColumn)
        item {
            SectionHeaderRow(
                title = bi("सभी 25 छात्र अनुभाग", "All 25 Student Sections", lang),
                subtitle = bi("तैयारी, प्रैक्टिस, जॉब्स और टूल्स", "Tests, study resources, alerts & calculators", lang)
            )
        }

        val rows = all25Sections.chunked(3)
        items(rows) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { item ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onNavigate(item.route) }
                            .testTag("section_${item.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, item.accent.copy(alpha = 0.2f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(item.accent.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = bi(item.titleHi, item.titleEn, lang),
                                    tint = item.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = bi(item.titleHi, item.titleEn, lang),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // Latest Announcement Snippet
        if (notifications.isNotEmpty()) {
            val latest = notifications.first()
            item {
                Card(
                    onClick = { onNavigate(AppRoutes.NOTIFICATIONS) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = BrandOrange)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bi(latest.titleHi, latest.title, lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = bi(latest.bodyHi, latest.body, lang),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
