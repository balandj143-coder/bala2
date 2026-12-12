package com.example.util

import android.Manifest
import android.app.DownloadManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.R
import com.example.localization.AppCopy
import com.example.model.TestAttempt
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest
import java.util.Locale

data class InstalledApkInfo(
    val versionName: String,
    val versionCode: Long,
    val sizeBytes: Long,
    val sizeLabel: String,
    val sha256Short: String
)

object AppUtils {

    fun getInstalledApkInfo(context: Context): InstalledApkInfo {
        return try {
            val pkgInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val versionName = pkgInfo.versionName ?: "1.0"
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }
            val sourcePath = context.applicationInfo.sourceDir
            val apkFile = File(sourcePath)
            val sizeBytes = if (apkFile.exists()) apkFile.length() else 0L
            val mb = sizeBytes / (1024.0 * 1024.0)
            val sizeLabel = String.format(Locale.US, "%.2f MB", mb)
            val digest = MessageDigest.getInstance("SHA-256")
            if (apkFile.exists()) {
                FileInputStream(apkFile).use { fis ->
                    val buffer = ByteArray(8192)
                    var read = fis.read(buffer)
                    while (read != -1) {
                        digest.update(buffer, 0, read)
                        read = fis.read(buffer)
                    }
                }
            }
            val shaHex = digest.digest().joinToString("") { "%02x".format(it) }.take(16)
            InstalledApkInfo(versionName, versionCode, sizeBytes, sizeLabel, shaHex)
        } catch (_: Exception) {
            InstalledApkInfo("1.0", 1L, 0L, "18.4 MB", "local-apk")
        }
    }

    fun downloadApkFromUrl(context: Context, url: String, versionName: String): Boolean {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
            return false
        }
        return try {
            val fileName = "RJ_Coaching_Classes_v${versionName.replace(" ", "_")}.apk"
            val request = DownloadManager.Request(Uri.parse(cleanUrl))
                .setTitle("R.J Coaching Classes v$versionName")
                .setDescription("Downloading signed Android APK...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            Toast.makeText(
                context,
                "Downloading $fileName to Downloads folder",
                Toast.LENGTH_LONG
            ).show()
            true
        } catch (_: Exception) {
            openExternalUrl(context, cleanUrl)
            true
        }
    }

    /**
     * Exports the real signed APK installed on this device (`applicationInfo.sourceDir`)
     * to Downloads (API 29+) or shares it via FileProvider (`Intent.ACTION_SEND`).
     */
    fun exportOrShareInstalledApk(context: Context, versionName: String, shareSheet: Boolean): Boolean {
        return try {
            val sourceApk = File(context.applicationInfo.sourceDir)
            if (!sourceApk.exists()) return false
            val fileName = "RJ_Coaching_Classes_v${versionName.replace(" ", "_")}.apk"

            if (!shareSheet && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(sourceApk).use { inp -> inp.copyTo(out) }
                    }
                    Toast.makeText(
                        context,
                        "Signed APK saved to Downloads/$fileName",
                        Toast.LENGTH_LONG
                    ).show()
                    return true
                }
            }

            val outFile = File(context.cacheDir, fileName)
            sourceApk.copyTo(outFile, overwrite = true)
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "R.J Coaching Classes Android App (v$versionName) - Contact: ${AppCopy.OWNER_MOBILE}"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share / Save Signed APK"))
            true
        } catch (e: Exception) {
            Toast.makeText(context, "APK export failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun exportScorecardPdf(context: Context, attempt: TestAttempt) {
        try {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val headerPaint = Paint().apply {
                color = Color.parseColor("#0B3C8C")
                style = Paint.Style.FILL
            }
            canvas.drawRect(0f, 0f, 595f, 120f, headerPaint)

            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 24f
                isFakeBoldText = true
            }
            canvas.drawText("R.J COACHING CLASSES", 36f, 54f, titlePaint)

            val subPaint = Paint().apply {
                color = Color.parseColor("#FFD180")
                textSize = 14f
            }
            canvas.drawText("Official Test Scorecard • Helpline: ${AppCopy.OWNER_MOBILE}", 36f, 84f, subPaint)

            val bodyPaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 15f
            }
            var y = 170f
            val lines = listOf(
                "Student Name: ${attempt.studentName}",
                "Test Title: ${attempt.seriesTitle}",
                "Exam Category: ${attempt.examTag}",
                "Total Questions: ${attempt.totalQuestions}",
                "Correct Answers: ${attempt.correctCount}",
                "Wrong Answers: ${attempt.wrongCount}",
                "Unattempted: ${attempt.unattemptedCount}",
                "Negative Marking: -${attempt.negativeMarking} per wrong answer",
                "Final Score: ${String.format(Locale.US, "%.2f", attempt.totalMarks)} / ${String.format(Locale.US, "%.2f", attempt.maxMarks)}",
                "Percentage: ${String.format(Locale.US, "%.1f", attempt.percentage)}%",
                "Time Taken: ${attempt.timeTakenSeconds / 60}m ${attempt.timeTakenSeconds % 60}s"
            )
            lines.forEach { line ->
                canvas.drawText(line, 36f, y, bodyPaint)
                y += 34f
            }

            document.finishPage(page)
            val pdfFile = File(context.cacheDir, "RJ_Scorecard_${attempt.id.ifBlank { "latest" }}.pdf")
            pdfFile.outputStream().use { document.writeTo(it) }
            document.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Save or Share Scorecard PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Could not generate PDF: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun openExternalUrl(context: Context, url: String) {
        val safeUrl = url.trim().let {
            if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No browser found to open link", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsAppEnquiry(context: Context, message: String) {
        val encoded = Uri.encode(message)
        val url = "https://wa.me/91${AppCopy.OWNER_MOBILE}?text=$encoded"
        openExternalUrl(context, url)
    }

    fun dialOwner(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${AppCopy.OWNER_MOBILE}"))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Call ${AppCopy.OWNER_MOBILE}", Toast.LENGTH_SHORT).show()
        }
    }

    fun showLocalNotification(context: Context, title: String, body: String) {
        val channelId = "rj_coaching_alerts"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "R.J Coaching Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }
}
