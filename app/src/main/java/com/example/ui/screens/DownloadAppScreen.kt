package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppCopy
import com.example.localization.AppLang
import com.example.localization.bi
import com.example.model.AppRelease
import com.example.ui.theme.BrandDeepNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.util.AppUtils

@Composable
fun DownloadAppScreen(
    lang: AppLang,
    releases: List<AppRelease>
) {
    val context = LocalContext.current
    val installed = remember { AppUtils.getInstalledApkInfo(context) }
    val latest = releases.firstOrNull { it.latest } ?: releases.firstOrNull()
    val hasUpdate = latest != null && latest.versionCode > installed.versionCode

    val displayVersion = latest?.versionName ?: installed.versionName
    val displaySize = latest?.fileSizeLabel?.ifBlank { installed.sizeLabel } ?: installed.sizeLabel
    val displayDate = latest?.releaseDate?.ifBlank { "2026-12-12" } ?: "2026-12-12"
    val whatsNew = latest?.let { bi(it.whatsNewHi.ifBlank { it.whatsNew }, it.whatsNew, lang) }
        ?: bi(
            "R.J Coaching Classes आधिकारिक एंड्रॉयड ऐप — टेस्ट सीरीज, स्कोर व रैंक कैलकुलेटर, PDF पुस्तकें और जॉब अलर्ट।",
            "Official R.J Coaching Classes Android App — Test Series, Score & Rank Calculator, PDF Books & Job Alerts.",
            lang
        )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandRoyalBlue)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.rj_coaching_icon_1797090026994),
                        contentDescription = "R.J Coaching Classes Logo",
                        modifier = Modifier
                            .size(90.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(2.5.dp, BrandOrange, RoundedCornerShape(22.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        AppCopy.BRAND_NAME,
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(shape = RoundedCornerShape(20.dp), color = BrandOrange) {
                        Text(
                            text = "v$displayVersion • $displaySize • $displayDate",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    if (hasUpdate) {
                        Spacer(Modifier.height(10.dp))
                        Surface(shape = RoundedCornerShape(10.dp), color = BrandOrangeSoft) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    bi("नया अपडेट उपलब्ध (आपका संस्करण: v${installed.versionName})", "Update Available (Installed: v${installed.versionName})", lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandDeepNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Large Primary Download APK Button + Direct Signed APK Export
        item {
            Button(
                onClick = {
                    val url = latest?.downloadUrl.orEmpty()
                    val isRealRemoteApk = url.startsWith("http") &&
                        !url.contains("example.com") &&
                        !url.contains("ais-dev-") &&
                        !url.contains("ais-pre-")
                    if (isRealRemoteApk) {
                        AppUtils.downloadApkFromUrl(context, url, displayVersion)
                    } else {
                        // Export the real signed installable APK directly to Downloads
                        AppUtils.exportOrShareInstalledApk(context, displayVersion, shareSheet = false)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("download_apk_primary_btn")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    bi("APK डाउनलोड करें (v$displayVersion)", "Download Signed APK (v$displayVersion)", lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        AppUtils.exportOrShareInstalledApk(context, installed.versionName, shareSheet = false)
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(bi("लोकल APK सेव करें", "Save Local APK", lang), maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        AppUtils.exportOrShareInstalledApk(context, installed.versionName, shareSheet = true)
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(bi("APK शेयर करें", "Share APK File", lang), maxLines = 1)
                }
            }
        }

        // What's New & Verification
        item {
            Card(shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, BrandRoyalBlue.copy(alpha = 0.25f))) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("नया क्या है (What's New)", "What's New", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BrandRoyalBlue)
                    Text(whatsNew, style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Signed APK • Installed Size: ${installed.sizeLabel} • SHA256: ${installed.sha256Short}...",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen
                        )
                    }
                    if (!latest?.downloadUrl.isNullOrBlank()) {
                        Text(
                            text = "Hosted URL: ${latest?.downloadUrl}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Installation Instructions
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        bi("APK इंस्टॉल करने के निर्देश", "APK Installation Instructions", lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandOrange
                    )
                    val steps = if (lang == AppLang.HI) {
                        listOf(
                            "1. ऊपर दिए गए 'APK डाउनलोड करें' बटन पर टैप करें।",
                            "2. डाउनलोड पूरा होने के बाद अपने फोन के Downloads फ़ोल्डर में RJ_Coaching_Classes.apk खोलें।",
                            "3. यदि 'Install unknown apps' पूछा जाए तो Settings > Allow from this source चालू करें।",
                            "4. 'Install' पर टैप करें और Google से साइन इन करके पढ़ाई शुरू करें।"
                        )
                    } else {
                        listOf(
                            "1. Tap the 'Download Signed APK' button above.",
                            "2. Once downloaded, open RJ_Coaching_Classes.apk from your Downloads folder.",
                            "3. If prompted, enable 'Allow from this source' in Android Settings.",
                            "4. Tap 'Install', open R.J Coaching Classes, and sign in with Google."
                        )
                    }
                    steps.forEach { step ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandRoyalBlue, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(step, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        if (releases.isNotEmpty()) {
            item {
                Text(bi("संस्करण इतिहास (Version History)", "Release Version History", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(releases, key = { it.id }) { rel ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("v${rel.versionName} (${rel.buildType})", fontWeight = FontWeight.Bold)
                            Text("${rel.releaseDate} • ${rel.fileSizeLabel}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (rel.downloadUrl.startsWith("http")) {
                            OutlinedButton(onClick = { AppUtils.downloadApkFromUrl(context, rel.downloadUrl, rel.versionName) }) {
                                Text("APK")
                            }
                        }
                    }
                }
            }
        }
    }
}
