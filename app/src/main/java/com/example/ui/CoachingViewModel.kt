package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CoachingRepository
import com.example.localization.AppLang
import com.example.localization.LanguagePreferences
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
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CoachingViewModel(
    private val repository: CoachingRepository,
    private val langPrefs: LanguagePreferences,
    private val currentUserId: String,
    private val firebaseUser: FirebaseUser?
) : ViewModel() {

    val language: StateFlow<AppLang> = langPrefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLang.HI)

    val isAdmin: StateFlow<Boolean> = repository.observeIsAdmin(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val userProfile: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .asUiState("Failed to load profile")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val testSeries: StateFlow<UiState<List<TestSeries>>> = isAdmin
        .flatMapLatest { admin -> repository.observeTestSeries(admin) }
        .asUiState("Failed to load test series")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val questions: StateFlow<UiState<List<Question>>> = isAdmin
        .flatMapLatest { admin -> repository.observeQuestions(admin) }
        .asUiState("Failed to load question bank")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val customTests: StateFlow<UiState<List<CustomTest>>> = repository.observeCustomTests(currentUserId)
        .asUiState("Failed to load custom tests")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myAttempts: StateFlow<UiState<List<TestAttempt>>> = repository.observeMyAttempts(currentUserId)
        .asUiState("Failed to load test history")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val leaderboard: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard()
        .asUiState("Failed to load leaderboard")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val studyMaterials: StateFlow<UiState<List<StudyMaterial>>> = isAdmin
        .flatMapLatest { admin -> repository.observeStudyMaterials(admin) }
        .asUiState("Failed to load study materials")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val currentAffairs: StateFlow<UiState<List<CurrentAffair>>> = isAdmin
        .flatMapLatest { admin -> repository.observeCurrentAffairs(admin) }
        .asUiState("Failed to load current affairs")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val jobAlerts: StateFlow<UiState<List<JobAlert>>> = isAdmin
        .flatMapLatest { admin -> repository.observeJobAlerts(admin) }
        .asUiState("Failed to load job alerts")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notifications: StateFlow<UiState<List<AppNotification>>> = isAdmin
        .flatMapLatest { admin -> repository.observeNotifications(admin) }
        .asUiState("Failed to load notifications")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myEnquiries: StateFlow<UiState<List<AdmissionEnquiry>>> = repository.observeMyEnquiries(currentUserId)
        .asUiState("Failed to load enquiries")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myPayments: StateFlow<UiState<List<PaymentRecord>>> = repository.observeMyPayments(currentUserId)
        .asUiState("Failed to load payment records")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val appReleases: StateFlow<UiState<List<AppRelease>>> = isAdmin
        .flatMapLatest { admin -> repository.observeAppReleases(admin) }
        .asUiState("Failed to load app releases")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val timetable: StateFlow<UiState<List<TimetableSlot>>> = repository.observeTimetable(currentUserId)
        .asUiState("Failed to load timetable")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    // Admin-only collections (only attached when isAdmin == true)
    val allAttempts: StateFlow<List<TestAttempt>> = isAdmin
        .flatMapLatest { admin -> if (admin) repository.observeAllAttempts() else flowOf(emptyList()) }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allEnquiries: StateFlow<List<AdmissionEnquiry>> = isAdmin
        .flatMapLatest { admin -> if (admin) repository.observeAllEnquiries() else flowOf(emptyList()) }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allPayments: StateFlow<List<PaymentRecord>> = isAdmin
        .flatMapLatest { admin -> if (admin) repository.observeAllPayments() else flowOf(emptyList()) }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allStudents: StateFlow<List<UserProfile>> = isAdmin
        .flatMapLatest { admin -> if (admin) repository.observeAllStudents() else flowOf(emptyList()) }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminRoles: StateFlow<List<AdminRole>> = isAdmin
        .flatMapLatest { admin -> if (admin) repository.observeAdmins() else flowOf(emptyList()) }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            if (firebaseUser != null) {
                repository.ensureUserProfile(firebaseUser, language.value)
            }
        }
        // Automatically seed starter coaching data on first admin login if database is empty
        viewModelScope.launch {
            isAdmin.collect { admin ->
                if (admin) {
                    repository.seedStarterContentIfNeeded(force = false)
                }
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun toggleLanguage() {
        val next = if (language.value == AppLang.HI) AppLang.EN else AppLang.HI
        viewModelScope.launch {
            langPrefs.setLanguage(next)
            repository.updateLanguageInProfile(next)
        }
    }

    fun setLanguage(lang: AppLang) {
        viewModelScope.launch {
            langPrefs.setLanguage(lang)
            repository.updateLanguageInProfile(lang)
        }
    }

    fun updateProfile(
        displayName: String,
        phone: String,
        targetExam: String,
        qualification: String
    ) {
        viewModelScope.launch {
            repository.updateUserProfile(displayName, phone, targetExam, qualification, language.value)
                .onSuccess { _toastMessage.value = "Profile saved" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update profile" }
        }
    }

    suspend fun submitTestAttempt(
        series: TestSeries,
        correct: Int,
        wrong: Int,
        unattempted: Int,
        totalMarks: Double,
        maxMarks: Double,
        percentage: Double,
        timeTakenSeconds: Int
    ): Result<TestAttempt> {
        val profileName = (userProfile.value as? UiState.Success)?.data?.displayName
            ?: firebaseUser?.displayName
            ?: "Student"
        return repository.submitTestAttempt(
            studentName = profileName,
            series = series,
            correctCount = correct,
            wrongCount = wrong,
            unattemptedCount = unattempted,
            totalMarks = totalMarks,
            maxMarks = maxMarks,
            percentage = percentage,
            timeTakenSeconds = timeTakenSeconds
        )
    }

    fun saveCustomTest(
        title: String,
        examTag: String,
        subject: String,
        questionIds: List<String>,
        durationMinutes: Long,
        negativeMarking: Double,
        onCreated: (CustomTest) -> Unit
    ) {
        viewModelScope.launch {
            repository.saveCustomTest(title, examTag, subject, questionIds, durationMinutes, negativeMarking)
                .onSuccess { onCreated(it) }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to create test" }
        }
    }

    fun submitEnquiry(
        studentName: String,
        mobile: String,
        email: String,
        qualification: String,
        examPreference: String,
        message: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.submitEnquiry(studentName, mobile, email, qualification, examPreference, message)
                .onSuccess {
                    _toastMessage.value = "Admission enquiry submitted!"
                    onSuccess()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Submission failed" }
        }
    }

    fun purchaseSeries(series: TestSeries, paymentMethod: String, onSuccess: (PaymentRecord) -> Unit) {
        val profileName = (userProfile.value as? UiState.Success)?.data?.displayName
            ?: firebaseUser?.displayName
            ?: "Student"
        viewModelScope.launch {
            repository.purchaseSeries(profileName, series, paymentMethod)
                .onSuccess {
                    _toastMessage.value = "Course unlocked successfully!"
                    onSuccess(it)
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Payment failed" }
        }
    }

    fun addTimetableSlot(dayOfWeek: String, timeSlot: String, subject: String, topic: String) {
        viewModelScope.launch {
            repository.addTimetableSlot(dayOfWeek, timeSlot, subject, topic)
                .onSuccess { _toastMessage.value = "Study slot added" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to add slot" }
        }
    }

    fun toggleTimetableSlot(slotId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleTimetableSlot(slotId, completed)
        }
    }

    fun deleteTimetableSlot(slotId: String) {
        viewModelScope.launch {
            repository.deleteTimetableSlot(slotId)
        }
    }

    // --- ADMIN ACTIONS ---

    fun seedStarterContent() {
        viewModelScope.launch {
            repository.seedStarterContentIfNeeded(force = true)
                .onSuccess { count -> _toastMessage.value = "Synced $count starter coaching records" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Sync failed" }
        }
    }

    fun saveTestSeries(series: TestSeries, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveTestSeries(series)
                .onSuccess {
                    _toastMessage.value = "Test series saved"
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Save failed" }
        }
    }

    fun deleteTestSeries(id: String) {
        viewModelScope.launch {
            repository.deleteTestSeries(id)
                .onSuccess { _toastMessage.value = "Series deleted" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    fun saveQuestion(question: Question, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveQuestion(question)
                .onSuccess {
                    _toastMessage.value = "Question saved"
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Save failed" }
        }
    }

    fun deleteQuestion(id: String) {
        viewModelScope.launch {
            repository.deleteQuestion(id)
                .onSuccess { _toastMessage.value = "Question deleted" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    fun saveStudyMaterial(material: StudyMaterial, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveStudyMaterial(material)
                .onSuccess {
                    _toastMessage.value = "Material uploaded"
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Upload failed" }
        }
    }

    fun deleteStudyMaterial(id: String) {
        viewModelScope.launch {
            repository.deleteStudyMaterial(id)
                .onSuccess { _toastMessage.value = "Material removed" }
        }
    }

    fun saveCurrentAffair(affair: CurrentAffair, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCurrentAffair(affair)
                .onSuccess {
                    _toastMessage.value = "Current Affair published"
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed" }
        }
    }

    fun saveJobAlert(alert: JobAlert, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveJobAlert(alert)
                .onSuccess {
                    _toastMessage.value = "Job alert published"
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed" }
        }
    }

    fun deleteJobAlert(id: String) {
        viewModelScope.launch {
            repository.deleteJobAlert(id)
                .onSuccess { _toastMessage.value = "Job alert removed" }
        }
    }

    fun sendNotification(notification: AppNotification, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.sendNotification(notification)
                .onSuccess {
                    _toastMessage.value = "Notification broadcast sent"
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed" }
        }
    }

    fun updateEnquiryStatus(enquiryId: String, status: String, adminNote: String) {
        viewModelScope.launch {
            repository.updateEnquiryStatus(enquiryId, status, adminNote)
                .onSuccess { _toastMessage.value = "Enquiry updated" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed" }
        }
    }

    fun saveAppRelease(release: AppRelease, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveAppRelease(release)
                .onSuccess {
                    _toastMessage.value = "APK release published"
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed" }
        }
    }

    fun addAdminRole(uid: String, email: String, name: String, role: String) {
        viewModelScope.launch {
            repository.addAdminRole(uid, email, name, role)
                .onSuccess { _toastMessage.value = "Admin role assigned" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed" }
        }
    }

    private fun <T> Flow<T>.asUiState(defaultError: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                emit(UiState.Error(root.message ?: defaultError))
            }
}
