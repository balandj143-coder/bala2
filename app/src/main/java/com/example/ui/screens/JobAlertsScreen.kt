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
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppLang
import com.example.localization.bi
import com.example.model.JobAlert
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.util.AppUtils

@Composable
fun JobAlertsScreen(
    lang: AppLang,
    initialFilter: String = "ALL",
    alerts: List<JobAlert>
) {
    val context = LocalContext.current
    val tabKeys = listOf("ALL", "VACANCY", "ADMIT_CARD", "ANSWER_KEY", "RESULT")
    val initialIdx = tabKeys.indexOf(initialFilter).coerceAtLeast(0)
    var selectedTab by remember(initialFilter) { mutableIntStateOf(initialIdx) }

    val tabLabels = listOf(
        bi("सभी अलर्ट", "All Alerts", lang),
        bi("नई भर्तियाँ", "Vacancies", lang),
        bi("एडमिट कार्ड", "Admit Card", lang),
        bi("उत्तर कुंजी", "Answer Key", lang),
        bi("परीक्षा परिणाम", "Results", lang)
    )

    val activeKey = tabKeys[selectedTab]
    val filtered = if (activeKey == "ALL") alerts else alerts.filter { it.alertType == activeKey }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabLabels.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) }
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
                        icon = Icons.Default.WorkOutline,
                        title = bi("कोई सूचना उपलब्ध नहीं", "No Alerts in This Category", lang),
                        subtitle = bi("नई सरकारी भर्ती या परिणाम आने पर यहाँ तुरंत दिखेगा।", "Latest govt vacancies, admit cards & results appear here.", lang)
                    )
                }
            } else {
                items(filtered, key = { it.id }) { alert ->
                    val badgeColor = when (alert.alertType) {
                        "VACANCY" -> BrandRoyalBlue
                        "ADMIT_CARD" -> BrandOrange
                        "ANSWER_KEY" -> SuccessGreen
                        else -> BrandRoyalBlue
                    }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.28f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(8.dp), color = badgeColor) {
                                    Text(
                                        text = "${alert.alertType.replace("_", " ")} • ${alert.examTag}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (alert.totalPosts.isNotBlank()) {
                                    Text(
                                        alert.totalPosts,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrandOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = bi(alert.titleHi.ifBlank { alert.title }, alert.title, lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = alert.organization,
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandRoyalBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(8.dp))

                            JobInfoLine(bi("आवेदन तिथि", "Dates", lang), "${alert.startDate} → ${alert.lastDate}")
                            JobInfoLine(bi("योग्यता", "Eligibility", lang), alert.eligibility)
                            if (alert.ageLimit.isNotBlank()) {
                                JobInfoLine(bi("आयु सीमा", "Age Limit", lang), alert.ageLimit)
                            }
                            if (alert.applicationFee.isNotBlank()) {
                                JobInfoLine(bi("आवेदन शुल्क", "Fee", lang), alert.applicationFee)
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                if (alert.notificationPdfUrl.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { AppUtils.openExternalUrl(context, alert.notificationPdfUrl) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandOrange)
                                        Spacer(Modifier.width(4.dp))
                                        Text(bi("नोटिफिकेशन", "Notice PDF", lang), maxLines = 1)
                                    }
                                }
                                if (alert.applyUrl.isNotBlank()) {
                                    Button(
                                        onClick = { AppUtils.openExternalUrl(context, alert.applyUrl) },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandRoyalBlue),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(bi("ऑफिशियल लिंक", "Official Link", lang), maxLines = 1)
                                    }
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
private fun JobInfoLine(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text("$label: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
