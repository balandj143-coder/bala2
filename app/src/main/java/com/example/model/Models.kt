package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val targetExam: String = "UPSSSC PET",
    val qualification: String = "",
    val language: String = "hi",
    val photoUrl: String = "",
    val enrolledSeriesIds: List<String> = emptyList(),
    val totalScore: Double = 0.0,
    val testsTaken: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRole(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val role: String = "CONTENT_ADMIN",
    val addedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestSeries(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHi: String = "",
    val category: String = "PET", // PET, WEEKLY_FREE, PAID, SUBJECT, CHAPTER, FULL_MOCK, QUIZ
    val examTag: String = "UPSSSC PET",
    val description: String = "",
    val descriptionHi: String = "",
    val priceInr: Long = 0L,
    val durationMinutes: Long = 60L,
    val marksPerQuestion: Double = 1.0,
    val negativeMarking: Double = 0.25,
    val questionCount: Long = 0L,
    val paidSeries: Boolean = false,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Question(
    @DocumentId val id: String = "",
    val seriesId: String = "",
    val subject: String = "General Studies",
    val chapter: String = "General",
    val questionText: String = "",
    val questionTextHi: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val optionsHi: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val explanationHi: String = "",
    val difficulty: String = "MEDIUM", // EASY, MEDIUM, HARD
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomTest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val examTag: String = "UPSSSC PET",
    val subject: String = "All",
    val questionIds: List<String> = emptyList(),
    val durationMinutes: Long = 20L,
    val negativeMarking: Double = 0.25,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val seriesId: String = "",
    val seriesTitle: String = "",
    val examTag: String = "",
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val unattemptedCount: Long = 0L,
    val marksPerQuestion: Double = 1.0,
    val negativeMarking: Double = 0.25,
    val totalMarks: Double = 0.0,
    val maxMarks: Double = 0.0,
    val percentage: Double = 0.0,
    val timeTakenSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val examTag: String = "",
    val seriesId: String = "",
    val seriesTitle: String = "",
    val bestMarks: Double = 0.0,
    val bestPercentage: Double = 0.0,
    val testsCompleted: Long = 1L,
    val publicVisible: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHi: String = "",
    val materialType: String = "PDF_BOOK", // PYQ, PDF_BOOK, CLASS_NOTES, SYLLABUS
    val examTag: String = "UPSSSC PET",
    val subject: String = "General Studies",
    val year: String = "",
    val description: String = "",
    val pdfUrl: String = "",
    val fileSizeLabel: String = "2.4 MB",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CurrentAffair(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHi: String = "",
    val summary: String = "",
    val summaryHi: String = "",
    val category: String = "National",
    val dateLabel: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JobAlert(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHi: String = "",
    val organization: String = "",
    val alertType: String = "VACANCY", // VACANCY, ADMIT_CARD, ANSWER_KEY, RESULT
    val examTag: String = "",
    val totalPosts: String = "",
    val startDate: String = "",
    val lastDate: String = "",
    val eligibility: String = "",
    val ageLimit: String = "",
    val applicationFee: String = "",
    val notificationPdfUrl: String = "",
    val applyUrl: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHi: String = "",
    val body: String = "",
    val bodyHi: String = "",
    val category: String = "GENERAL", // EXAM, JOB, TEST, UPDATE, GENERAL
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdmissionEnquiry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val mobile: String = "",
    val email: String = "",
    val qualification: String = "",
    val examPreference: String = "",
    val message: String = "",
    val status: String = "NEW", // NEW, CONTACTED, ADMITTED, CLOSED
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val seriesId: String = "",
    val seriesTitle: String = "",
    val amountInr: Long = 0L,
    val paymentMethod: String = "UPI", // UPI, CARD, NET_BANKING, WALLET
    val transactionRef: String = "",
    val status: String = "SUCCESS", // SUCCESS, FAILED, PENDING
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppRelease(
    @DocumentId val id: String = "",
    val versionName: String = "1.0.0",
    val versionCode: Long = 1L,
    val buildType: String = "RELEASE_APK", // RELEASE_APK, DEBUG_APK, AAB
    val fileSizeLabel: String = "18.4 MB",
    val fileSizeBytes: Long = 0L,
    val releaseDate: String = "",
    val whatsNew: String = "",
    val whatsNewHi: String = "",
    val downloadUrl: String = "",
    val sha256: String = "",
    val published: Boolean = true,
    val latest: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TimetableSlot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dayOfWeek: String = "Monday",
    val timeSlot: String = "06:00 AM - 07:30 AM",
    val subject: String = "",
    val topic: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
