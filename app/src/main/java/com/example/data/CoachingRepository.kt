package com.example.data

import android.content.Context
import com.example.R
import com.example.localization.AppCopy
import com.example.localization.AppLang
import com.example.model.AdminRole
import com.example.model.AdmissionEnquiry
import com.example.model.AppNotification
import com.example.model.AppRelease
import com.example.model.CurrentAffair
import com.example.model.CustomTest
import com.example.model.JobAlert
import com.example.model.LeaderboardEntry
import com.example.model.PaymentRecord
import com.example.model.Question
import com.example.model.StudyMaterial
import com.example.model.TestAttempt
import com.example.model.TestSeries
import com.example.model.TimetableSlot
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CoachingRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun isOwnerEmailAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(AppCopy.OWNER_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    private fun <T> Flow<T>.guardFirestoreErrors(
        op: OperationType,
        path: String,
        uid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, op, path)
        }
        throw error
    }

    fun observeIsAdmin(uid: String): Flow<Boolean> {
        if (uid.isBlank()) return flow { emit(false) }
        return db.collection("admins").document(uid)
            .snapshots()
            .map { snap -> isOwnerEmailAdmin() || snap.exists() }
            .catch { error ->
                if (error is CancellationException &&
                    generateSequence<Throwable>(error) { it.cause }.none { it is com.google.firebase.firestore.FirebaseFirestoreException }
                ) throw error
                emit(isOwnerEmailAdmin())
            }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .guardFirestoreErrors(OperationType.GET, "users/$uid", uid)
        )
    }

    suspend fun ensureUserProfile(user: FirebaseUser, preferredLang: AppLang): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user.displayName ?: "Student").take(80).ifBlank { "Student" }
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to (user.email ?: "").take(120),
                    "phone" to "",
                    "targetExam" to "UPSSSC PET",
                    "qualification" to "",
                    "language" to preferredLang.code,
                    "photoUrl" to (user.photoUrl?.toString() ?: "").take(500),
                    "enrolledSeriesIds" to emptyList<String>(),
                    "totalScore" to 0.0,
                    "testsTaken" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String,
        phone: String,
        targetExam: String,
        qualification: String,
        language: AppLang
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().take(80).ifBlank { "Student" }
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "phone" to phone.trim().take(20),
                    "targetExam" to targetExam.trim().take(60),
                    "qualification" to qualification.trim().take(80),
                    "language" to language.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLanguageInProfile(language: AppLang): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "language" to language.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    fun observeTestSeries(isAdmin: Boolean): Flow<List<TestSeries>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("test_series")
        } else {
            db.collection("test_series").whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(TestSeries::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.paidSeries }
                }
                .guardFirestoreErrors(OperationType.LIST, "test_series", uid)
        )
    }

    fun observeQuestions(isAdmin: Boolean): Flow<List<Question>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("questions")
        } else {
            db.collection("questions").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Question::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .guardFirestoreErrors(OperationType.LIST, "questions", uid)
        )
    }

    fun observeCustomTests(uid: String): Flow<List<CustomTest>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("users").document(uid).collection("custom_tests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomTest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "users/$uid/custom_tests", uid)
        )
    }

    fun observeMyAttempts(uid: String): Flow<List<TestAttempt>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("test_attempts")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "test_attempts", uid)
        )
    }

    fun observeAllAttempts(): Flow<List<TestAttempt>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("test_attempts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "test_attempts", uid)
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("publicVisible", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<LeaderboardEntry> { it.bestPercentage }
                                .thenByDescending { it.bestMarks }
                        )
                }
                .guardFirestoreErrors(OperationType.LIST, "leaderboard", uid)
        )
    }

    fun observeStudyMaterials(isAdmin: Boolean): Flow<List<StudyMaterial>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("study_materials")
        } else {
            db.collection("study_materials").whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(StudyMaterial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "study_materials", uid)
        )
    }

    fun observeCurrentAffairs(isAdmin: Boolean): Flow<List<CurrentAffair>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("current_affairs")
        } else {
            db.collection("current_affairs").whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(CurrentAffair::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "current_affairs", uid)
        )
    }

    fun observeJobAlerts(isAdmin: Boolean): Flow<List<JobAlert>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("job_alerts")
        } else {
            db.collection("job_alerts").whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(JobAlert::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "job_alerts", uid)
        )
    }

    fun observeNotifications(isAdmin: Boolean): Flow<List<AppNotification>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("notifications")
        } else {
            db.collection("notifications").whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "notifications", uid)
        )
    }

    fun observeMyEnquiries(uid: String): Flow<List<AdmissionEnquiry>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("enquiries")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdmissionEnquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "enquiries", uid)
        )
    }

    fun observeAllEnquiries(): Flow<List<AdmissionEnquiry>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("enquiries")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdmissionEnquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "enquiries", uid)
        )
    }

    fun observeMyPayments(uid: String): Flow<List<PaymentRecord>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("payments")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "payments", uid)
        )
    }

    fun observeAllPayments(): Flow<List<PaymentRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("payments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(OperationType.LIST, "payments", uid)
        )
    }

    fun observeAllStudents(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalScore }
                }
                .guardFirestoreErrors(OperationType.LIST, "users", uid)
        )
    }

    fun observeAdmins(): Flow<List<AdminRole>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("admins")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminRole::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .guardFirestoreErrors(OperationType.LIST, "admins", uid)
        )
    }

    fun observeAppReleases(isAdmin: Boolean): Flow<List<AppRelease>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("app_releases")
        } else {
            db.collection("app_releases").whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(AppRelease::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.versionCode }
                }
                .guardFirestoreErrors(OperationType.LIST, "app_releases", uid)
        )
    }

    fun observeTimetable(uid: String): Flow<List<TimetableSlot>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("users").document(uid).collection("timetable")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TimetableSlot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.dayOfWeek + it.timeSlot }
                }
                .guardFirestoreErrors(OperationType.LIST, "users/$uid/timetable", uid)
        )
    }

    // --- STUDENT MUTATIONS ---

    suspend fun submitTestAttempt(
        studentName: String,
        series: TestSeries,
        correctCount: Int,
        wrongCount: Int,
        unattemptedCount: Int,
        totalMarks: Double,
        maxMarks: Double,
        percentage: Double,
        timeTakenSeconds: Int
    ): Result<TestAttempt> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("test_attempts").document()
        return try {
            val totalQ = correctCount + wrongCount + unattemptedCount
            val cleanName = studentName.trim().take(80).ifBlank { "Student" }
            val payload = mapOf(
                "userId" to uid,
                "studentName" to cleanName,
                "seriesId" to series.id.ifBlank { "custom" }.take(128),
                "seriesTitle" to series.title.take(150).ifBlank { "Practice Test" },
                "examTag" to series.examTag.take(60).ifBlank { "General" },
                "totalQuestions" to totalQ.toLong(),
                "correctCount" to correctCount.toLong(),
                "wrongCount" to wrongCount.toLong(),
                "unattemptedCount" to unattemptedCount.toLong(),
                "marksPerQuestion" to series.marksPerQuestion,
                "negativeMarking" to series.negativeMarking,
                "totalMarks" to totalMarks,
                "maxMarks" to maxMarks.coerceAtLeast(1.0),
                "percentage" to percentage.coerceIn(-100.0, 100.0),
                "timeTakenSeconds" to timeTakenSeconds.coerceAtLeast(0).toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            // Update student cumulative score
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (userSnap.exists()) {
                val prevScore = (userSnap.getDouble("totalScore") ?: 0.0)
                val prevTests = (userSnap.getLong("testsTaken") ?: 0L)
                userRef.update(
                    mapOf(
                        "totalScore" to (prevScore + totalMarks).coerceAtLeast(0.0),
                        "testsTaken" to prevTests + 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Update public non-PII leaderboard entry for this student
            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            val prevBestPct = lbSnap.getDouble("bestPercentage") ?: -100.0
            val prevBestMarks = lbSnap.getDouble("bestMarks") ?: -100.0
            val prevCompleted = lbSnap.getLong("testsCompleted") ?: 0L
            val bestPct = maxOf(prevBestPct, percentage).coerceIn(-100.0, 100.0)
            val bestMarks = maxOf(prevBestMarks, totalMarks)
            lbRef.set(
                mapOf(
                    "userId" to uid,
                    "studentName" to cleanName,
                    "examTag" to series.examTag.take(60).ifBlank { "General" },
                    "seriesId" to series.id.ifBlank { "custom" }.take(128),
                    "seriesTitle" to series.title.take(150).ifBlank { "Practice Test" },
                    "bestMarks" to bestMarks,
                    "bestPercentage" to bestPct,
                    "testsCompleted" to prevCompleted + 1L,
                    "publicVisible" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val attempt = TestAttempt(
                id = docRef.id,
                userId = uid,
                studentName = cleanName,
                seriesId = series.id,
                seriesTitle = series.title,
                examTag = series.examTag,
                totalQuestions = totalQ.toLong(),
                correctCount = correctCount.toLong(),
                wrongCount = wrongCount.toLong(),
                unattemptedCount = unattemptedCount.toLong(),
                marksPerQuestion = series.marksPerQuestion,
                negativeMarking = series.negativeMarking,
                totalMarks = totalMarks,
                maxMarks = maxMarks,
                percentage = percentage,
                timeTakenSeconds = timeTakenSeconds.toLong()
            )
            Result.success(attempt)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveCustomTest(
        title: String,
        examTag: String,
        subject: String,
        questionIds: List<String>,
        durationMinutes: Long,
        negativeMarking: Double
    ): Result<CustomTest> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("users").document(uid).collection("custom_tests").document()
        return try {
            require(questionIds.isNotEmpty()) { "Select at least 1 question" }
            val cleanIds = questionIds.take(100)
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(120).ifBlank { "Custom Practice Test" },
                "examTag" to examTag.trim().take(60).ifBlank { "General" },
                "subject" to subject.trim().take(60).ifBlank { "All" },
                "questionIds" to cleanIds,
                "durationMinutes" to durationMinutes.coerceIn(1L, 300L),
                "negativeMarking" to negativeMarking.coerceIn(0.0, 5.0),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                CustomTest(
                    id = docRef.id,
                    userId = uid,
                    title = title,
                    examTag = examTag,
                    subject = subject,
                    questionIds = cleanIds,
                    durationMinutes = durationMinutes,
                    negativeMarking = negativeMarking
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitEnquiry(
        studentName: String,
        mobile: String,
        email: String,
        qualification: String,
        examPreference: String,
        message: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("enquiries").document()
        return try {
            require(studentName.trim().isNotEmpty()) { "Name required" }
            require(mobile.trim().length in 8..20) { "Valid mobile number required" }
            require(email.trim().length >= 3) { "Valid email required" }
            val payload = mapOf(
                "userId" to uid,
                "studentName" to studentName.trim().take(80),
                "mobile" to mobile.trim().take(20),
                "email" to email.trim().take(120),
                "qualification" to qualification.trim().take(100).ifBlank { "Graduate" },
                "examPreference" to examPreference.trim().take(80).ifBlank { "UPSSSC PET" },
                "message" to message.trim().take(800),
                "status" to "NEW",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun purchaseSeries(
        studentName: String,
        series: TestSeries,
        paymentMethod: String
    ): Result<PaymentRecord> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("payments").document()
        return try {
            val txRef = "RJTXN${System.currentTimeMillis()}"
            val cleanMethod = if (paymentMethod in listOf("UPI", "CARD", "NET_BANKING", "WALLET")) {
                paymentMethod
            } else "UPI"
            val payload = mapOf(
                "userId" to uid,
                "studentName" to studentName.trim().take(80).ifBlank { "Student" },
                "seriesId" to series.id.take(128),
                "seriesTitle" to series.title.take(150),
                "amountInr" to series.priceInr.coerceIn(0L, 50000L),
                "paymentMethod" to cleanMethod,
                "transactionRef" to txRef,
                "status" to "SUCCESS",
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            // Automatically unlock series in user profile
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (snap.exists()) {
                val currentList = (snap.get("enrolledSeriesIds") as? List<*>)
                    ?.mapNotNull { it as? String }
                    ?.toMutableSet() ?: mutableSetOf()
                currentList.add(series.id)
                userRef.update(
                    mapOf(
                        "enrolledSeriesIds" to currentList.toList().take(50),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(
                PaymentRecord(
                    id = docRef.id,
                    userId = uid,
                    studentName = studentName,
                    seriesId = series.id,
                    seriesTitle = series.title,
                    amountInr = series.priceInr,
                    paymentMethod = cleanMethod,
                    transactionRef = txRef,
                    status = "SUCCESS"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun addTimetableSlot(
        dayOfWeek: String,
        timeSlot: String,
        subject: String,
        topic: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("users").document(uid).collection("timetable").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "dayOfWeek" to dayOfWeek.trim().take(30),
                    "timeSlot" to timeSlot.trim().take(40),
                    "subject" to subject.trim().take(80),
                    "topic" to topic.trim().take(200),
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleTimetableSlot(slotId: String, completed: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("users").document(uid).collection("timetable").document(slotId)
        return try {
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteTimetableSlot(slotId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("users").document(uid).collection("timetable").document(slotId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- ADMIN MUTATIONS ---

    suspend fun saveTestSeries(series: TestSeries): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val isNew = series.id.isBlank()
        val docRef = if (isNew) db.collection("test_series").document() else db.collection("test_series").document(series.id)
        return try {
            if (isNew) {
                docRef.set(
                    mapOf(
                        "title" to series.title.trim().take(150),
                        "titleHi" to series.titleHi.trim().take(150).ifBlank { series.title.trim().take(150) },
                        "category" to series.category,
                        "examTag" to series.examTag.trim().take(60),
                        "description" to series.description.trim().take(500),
                        "descriptionHi" to series.descriptionHi.trim().take(500),
                        "priceInr" to series.priceInr.coerceIn(0L, 50000L),
                        "durationMinutes" to series.durationMinutes.coerceIn(1L, 300L),
                        "marksPerQuestion" to series.marksPerQuestion.coerceIn(0.25, 10.0),
                        "negativeMarking" to series.negativeMarking.coerceIn(0.0, 5.0),
                        "questionCount" to series.questionCount.coerceIn(0L, 500L),
                        "paidSeries" to (series.priceInr > 0L || series.paidSeries),
                        "published" to series.published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to series.title.trim().take(150),
                        "titleHi" to series.titleHi.trim().take(150).ifBlank { series.title.trim().take(150) },
                        "category" to series.category,
                        "examTag" to series.examTag.trim().take(60),
                        "description" to series.description.trim().take(500),
                        "descriptionHi" to series.descriptionHi.trim().take(500),
                        "priceInr" to series.priceInr.coerceIn(0L, 50000L),
                        "durationMinutes" to series.durationMinutes.coerceIn(1L, 300L),
                        "marksPerQuestion" to series.marksPerQuestion.coerceIn(0.25, 10.0),
                        "negativeMarking" to series.negativeMarking.coerceIn(0.0, 5.0),
                        "questionCount" to series.questionCount.coerceIn(0L, 500L),
                        "paidSeries" to (series.priceInr > 0L || series.paidSeries),
                        "published" to series.published,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteTestSeries(seriesId: String): Result<Unit> {
        val docRef = db.collection("test_series").document(seriesId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveQuestion(q: Question): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val isNew = q.id.isBlank()
        val docRef = if (isNew) db.collection("questions").document() else db.collection("questions").document(q.id)
        return try {
            require(q.options.size == 4) { "Exactly 4 options are required" }
            if (isNew) {
                docRef.set(
                    mapOf(
                        "seriesId" to q.seriesId.trim().take(128).ifBlank { "pet_full_mock_01" },
                        "subject" to q.subject.trim().take(80),
                        "chapter" to q.chapter.trim().take(100),
                        "questionText" to q.questionText.trim().take(1000),
                        "questionTextHi" to q.questionTextHi.trim().take(1000),
                        "options" to q.options.map { it.trim() },
                        "optionsHi" to q.optionsHi.take(4),
                        "correctIndex" to q.correctIndex.coerceIn(0L, 3L),
                        "explanation" to q.explanation.trim().take(1500),
                        "explanationHi" to q.explanationHi.trim().take(1500),
                        "difficulty" to q.difficulty,
                        "active" to q.active,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "seriesId" to q.seriesId.trim().take(128),
                        "subject" to q.subject.trim().take(80),
                        "chapter" to q.chapter.trim().take(100),
                        "questionText" to q.questionText.trim().take(1000),
                        "questionTextHi" to q.questionTextHi.trim().take(1000),
                        "options" to q.options.map { it.trim() },
                        "optionsHi" to q.optionsHi.take(4),
                        "correctIndex" to q.correctIndex.coerceIn(0L, 3L),
                        "explanation" to q.explanation.trim().take(1500),
                        "explanationHi" to q.explanationHi.trim().take(1500),
                        "difficulty" to q.difficulty,
                        "active" to q.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuestion(questionId: String): Result<Unit> {
        val docRef = db.collection("questions").document(questionId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveStudyMaterial(m: StudyMaterial): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("study_materials").document()
        return try {
            docRef.set(
                mapOf(
                    "title" to m.title.trim().take(150),
                    "titleHi" to m.titleHi.trim().take(150).ifBlank { m.title.trim().take(150) },
                    "materialType" to m.materialType,
                    "examTag" to m.examTag.trim().take(60),
                    "subject" to m.subject.trim().take(80),
                    "year" to m.year.trim().take(20),
                    "description" to m.description.trim().take(600),
                    "pdfUrl" to m.pdfUrl.trim().take(500),
                    "fileSizeLabel" to m.fileSizeLabel.trim().take(30),
                    "published" to m.published,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyMaterial(materialId: String): Result<Unit> {
        val docRef = db.collection("study_materials").document(materialId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveCurrentAffair(c: CurrentAffair): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("current_affairs").document()
        return try {
            docRef.set(
                mapOf(
                    "title" to c.title.trim().take(180),
                    "titleHi" to c.titleHi.trim().take(180).ifBlank { c.title.trim().take(180) },
                    "summary" to c.summary.trim().take(2000),
                    "summaryHi" to c.summaryHi.trim().take(2000).ifBlank { c.summary.trim().take(2000) },
                    "category" to c.category.trim().take(60),
                    "dateLabel" to c.dateLabel.trim().take(40),
                    "published" to c.published,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveJobAlert(alert: JobAlert): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("job_alerts").document()
        return try {
            docRef.set(
                mapOf(
                    "title" to alert.title.trim().take(180),
                    "titleHi" to alert.titleHi.trim().take(180).ifBlank { alert.title.trim().take(180) },
                    "organization" to alert.organization.trim().take(120),
                    "alertType" to alert.alertType,
                    "examTag" to alert.examTag.trim().take(60),
                    "totalPosts" to alert.totalPosts.trim().take(40),
                    "startDate" to alert.startDate.trim().take(40),
                    "lastDate" to alert.lastDate.trim().take(40),
                    "eligibility" to alert.eligibility.trim().take(300),
                    "ageLimit" to alert.ageLimit.trim().take(100),
                    "applicationFee" to alert.applicationFee.trim().take(200),
                    "notificationPdfUrl" to alert.notificationPdfUrl.trim().take(500),
                    "applyUrl" to alert.applyUrl.trim().take(500),
                    "published" to alert.published,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteJobAlert(alertId: String): Result<Unit> {
        val docRef = db.collection("job_alerts").document(alertId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendNotification(n: AppNotification): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("notifications").document()
        return try {
            docRef.set(
                mapOf(
                    "title" to n.title.trim().take(150),
                    "titleHi" to n.titleHi.trim().take(150).ifBlank { n.title.trim().take(150) },
                    "body" to n.body.trim().take(600),
                    "bodyHi" to n.bodyHi.trim().take(600).ifBlank { n.body.trim().take(600) },
                    "category" to n.category,
                    "published" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateEnquiryStatus(
        enquiryId: String,
        status: String,
        adminNote: String
    ): Result<Unit> {
        val docRef = db.collection("enquiries").document(enquiryId)
        return try {
            docRef.update(
                mapOf(
                    "status" to status,
                    "adminNote" to adminNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveAppRelease(release: AppRelease): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val safeId = "v${release.versionCode}_${release.buildType.lowercase()}"
        val docRef = db.collection("app_releases").document(safeId)
        return try {
            docRef.set(
                mapOf(
                    "versionName" to release.versionName.trim().take(30),
                    "versionCode" to release.versionCode.coerceIn(1L, 100000L),
                    "buildType" to release.buildType,
                    "fileSizeLabel" to release.fileSizeLabel.trim().take(30),
                    "fileSizeBytes" to release.fileSizeBytes.coerceAtLeast(0L),
                    "releaseDate" to release.releaseDate.trim().take(40),
                    "whatsNew" to release.whatsNew.trim().take(1000),
                    "whatsNewHi" to release.whatsNewHi.trim().take(1000),
                    "downloadUrl" to release.downloadUrl.trim().take(500),
                    "sha256" to release.sha256.trim().take(128),
                    "published" to release.published,
                    "latest" to release.latest,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun addAdminRole(uid: String, email: String, name: String, role: String): Result<Unit> {
        val currentUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) return Result.failure(IllegalArgumentException("UID required"))
        val docRef = db.collection("admins").document(cleanUid)
        return try {
            docRef.set(
                mapOf(
                    "uid" to cleanUid,
                    "email" to email.trim().take(120),
                    "name" to name.trim().take(80),
                    "role" to if (role == "SUPER_ADMIN") "SUPER_ADMIN" else "CONTENT_ADMIN",
                    "addedBy" to currentUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun seedStarterContentIfNeeded(force: Boolean = false): Result<Int> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        return try {
            if (!force) {
                val existing = db.collection("test_series").limit(1).get().await()
                if (!existing.isEmpty) return Result.success(0)
            }
            var count = 0
            val batch = db.batch()
            SeedContent.seedSeries(uid).forEach { (id, s) ->
                val ref = db.collection("test_series").document(id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to s.title,
                        "titleHi" to s.titleHi,
                        "category" to s.category,
                        "examTag" to s.examTag,
                        "description" to s.description,
                        "descriptionHi" to s.descriptionHi,
                        "priceInr" to s.priceInr,
                        "durationMinutes" to s.durationMinutes,
                        "marksPerQuestion" to s.marksPerQuestion,
                        "negativeMarking" to s.negativeMarking,
                        "questionCount" to s.questionCount,
                        "paidSeries" to s.paidSeries,
                        "published" to s.published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            SeedContent.seedQuestions(uid).forEach { (id, q) ->
                val ref = db.collection("questions").document(id)
                batch.set(
                    ref,
                    mapOf(
                        "seriesId" to q.seriesId,
                        "subject" to q.subject,
                        "chapter" to q.chapter,
                        "questionText" to q.questionText,
                        "questionTextHi" to q.questionTextHi,
                        "options" to q.options,
                        "optionsHi" to q.optionsHi,
                        "correctIndex" to q.correctIndex,
                        "explanation" to q.explanation,
                        "explanationHi" to q.explanationHi,
                        "difficulty" to q.difficulty,
                        "active" to q.active,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            SeedContent.seedMaterials(uid).forEach { (id, m) ->
                val ref = db.collection("study_materials").document(id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to m.title,
                        "titleHi" to m.titleHi,
                        "materialType" to m.materialType,
                        "examTag" to m.examTag,
                        "subject" to m.subject,
                        "year" to m.year,
                        "description" to m.description,
                        "pdfUrl" to m.pdfUrl,
                        "fileSizeLabel" to m.fileSizeLabel,
                        "published" to m.published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            SeedContent.seedCurrentAffairs(uid).forEach { (id, c) ->
                val ref = db.collection("current_affairs").document(id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to c.title,
                        "titleHi" to c.titleHi,
                        "summary" to c.summary,
                        "summaryHi" to c.summaryHi,
                        "category" to c.category,
                        "dateLabel" to c.dateLabel,
                        "published" to c.published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            SeedContent.seedJobAlerts(uid).forEach { (id, a) ->
                val ref = db.collection("job_alerts").document(id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to a.title,
                        "titleHi" to a.titleHi,
                        "organization" to a.organization,
                        "alertType" to a.alertType,
                        "examTag" to a.examTag,
                        "totalPosts" to a.totalPosts,
                        "startDate" to a.startDate,
                        "lastDate" to a.lastDate,
                        "eligibility" to a.eligibility,
                        "ageLimit" to a.ageLimit,
                        "applicationFee" to a.applicationFee,
                        "notificationPdfUrl" to a.notificationPdfUrl,
                        "applyUrl" to a.applyUrl,
                        "published" to a.published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            SeedContent.seedNotifications(uid).forEach { (id, n) ->
                val ref = db.collection("notifications").document(id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to n.title,
                        "titleHi" to n.titleHi,
                        "body" to n.body,
                        "bodyHi" to n.bodyHi,
                        "category" to n.category,
                        "published" to n.published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            val (relId, rel) = SeedContent.seedRelease(uid)
            batch.set(
                db.collection("app_releases").document(relId),
                mapOf(
                    "versionName" to rel.versionName,
                    "versionCode" to rel.versionCode,
                    "buildType" to rel.buildType,
                    "fileSizeLabel" to rel.fileSizeLabel,
                    "fileSizeBytes" to rel.fileSizeBytes,
                    "releaseDate" to rel.releaseDate,
                    "whatsNew" to rel.whatsNew,
                    "whatsNewHi" to rel.whatsNewHi,
                    "downloadUrl" to rel.downloadUrl,
                    "sha256" to rel.sha256,
                    "published" to rel.published,
                    "latest" to rel.latest,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            count++
            batch.commit().await()
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed")
            Result.failure(e)
        }
    }
}
