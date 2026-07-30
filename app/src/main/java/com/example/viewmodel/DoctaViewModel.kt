package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Repository
import com.example.data.db.*
import com.example.data.models.UserRole
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppScreen {
    ONBOARDING_LANDING,
    ONBOARDING_PATIENT,
    ONBOARDING_PRO,
    LOGIN,
    PATIENT_MAIN,
    BOOKING_FLOW,
    TELECONSULTATION,
    PRO_MAIN,
    PRO_CONSULTATION,
    MESSAGING,
    REMINDERS_THERAPEUTIC
}

class DoctaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: Repository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = Repository(db)
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }

    // UI Navigation State
    private val _currentScreen = MutableStateFlow(AppScreen.ONBOARDING_LANDING)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _activeUserRole = MutableStateFlow(UserRole.PATIENT)
    val activeUserRole: StateFlow<UserRole> = _activeUserRole.asStateFlow()

    // Selected Doctor for Booking / Call
    private val _selectedPractitioner = MutableStateFlow<PractitionerEntity?>(null)
    val selectedPractitioner: StateFlow<PractitionerEntity?> = _selectedPractitioner.asStateFlow()

    // Push Notification Banner Trigger (for iOS & Android simulated push alerts)
    private val _notificationMessage = MutableStateFlow<String?>(null)
    val notificationMessage: StateFlow<String?> = _notificationMessage.asStateFlow()

    // Cabinet Status for Practitioner (En consultation / Absent)
    private val _isPractitionerPresent = MutableStateFlow(true)
    val isPractitionerPresent: StateFlow<Boolean> = _isPractitionerPresent.asStateFlow()

    // Database Flows
    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allPractitioners: StateFlow<List<PractitionerEntity>> = repository.allPractitioners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritePractitioners: StateFlow<List<PractitionerEntity>> = repository.favoritePractitioners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val upcomingAppointments: StateFlow<List<AppointmentEntity>> = repository.upcomingAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAppointments: StateFlow<List<AppointmentEntity>> = repository.allAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val medicationReminders: StateFlow<List<MedicationReminderEntity>> = repository.medicationReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val prescriptions: StateFlow<List<PrescriptionEntity>> = repository.prescriptions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // User Actions
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun selectRoleAndLogin(role: UserRole) {
        _activeUserRole.value = role
        viewModelScope.launch {
            val current = userProfile.value
            if (current != null) {
                repository.saveUserProfile(current.copy(role = role.name))
            }
        }
        if (role == UserRole.PATIENT) {
            _currentScreen.value = AppScreen.PATIENT_MAIN
        } else {
            _currentScreen.value = AppScreen.PRO_MAIN
        }
    }

    fun registerPatient(firstName: String, lastName: String, email: String, phone: String, photoUri: String?) {
        _activeUserRole.value = UserRole.PATIENT
        viewModelScope.launch {
            repository.registerPatient(firstName, lastName, email, phone, photoUri)
            showPushNotification("Bienvenue $firstName ! Votre compte patient est créé.")
        }
        _currentScreen.value = AppScreen.PATIENT_MAIN
    }

    fun registerPractitioner(doctorName: String, specialty: String, rppsNumber: String, photoUri: String?) {
        _activeUserRole.value = UserRole.PRATICIEN
        viewModelScope.launch {
            repository.registerPractitioner(doctorName, specialty, rppsNumber, photoUri)
            showPushNotification("Bienvenue $doctorName ! Votre profil praticien est enregistré.")
        }
        _currentScreen.value = AppScreen.PRO_MAIN
    }

    fun updateUserPhoto(photoUri: String) {
        viewModelScope.launch {
            val current = userProfile.value
            if (current != null) {
                repository.saveUserProfile(current.copy(profileImageUri = photoUri))
                showPushNotification("Photo de profil mise à jour avec succès.")
            }
        }
    }

    fun startBookingFor(doctor: PractitionerEntity) {
        _selectedPractitioner.value = doctor
        _currentScreen.value = AppScreen.BOOKING_FLOW
    }

    fun startTeleconsultationFor(doctor: PractitionerEntity?) {
        if (doctor != null) {
            _selectedPractitioner.value = doctor
        }
        _currentScreen.value = AppScreen.TELECONSULTATION
    }

    fun toggleSeniorMode() {
        viewModelScope.launch {
            val current = userProfile.value?.isSeniorMode ?: false
            repository.toggleSeniorMode(!current)
            showPushNotification(
                if (!current) "Mode Ergonomique / Senior activé : Affichage agrandi et épuré"
                else "Mode Standard réactivé"
            )
        }
    }

    fun toggleFavorite(id: String, isFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavoritePractitioner(id, isFav)
        }
    }

    fun confirmAppointment(
        doctor: PractitionerEntity,
        date: String,
        time: String,
        type: String,
        motif: String,
        note: String
    ) {
        viewModelScope.launch {
            val appt = AppointmentEntity(
                practitionerId = doctor.id,
                practitionerName = doctor.name,
                practitionerSpecialty = doctor.specialty,
                practitionerAvatar = doctor.avatarDrawableName,
                date = "$date, $time",
                time = time,
                type = type,
                motif = motif,
                userNote = note,
                address = if (type == "TELECONSULTATION") "Téléconsultation en ligne sécurisée" else doctor.address
            )
            repository.addAppointment(appt)
            showPushNotification("Rendez-vous confirmé avec ${doctor.name} le $date à $time")
        }
    }

    fun cancelAppointment(id: Long) {
        viewModelScope.launch {
            repository.cancelAppointment(id)
            showPushNotification("Rendez-vous annulé avec succès")
        }
    }

    fun toggleMedicationTaken(id: Long, currentTakenState: Boolean) {
        viewModelScope.launch {
            repository.toggleMedicationTaken(id, !currentTakenState)
            if (!currentTakenState) {
                showPushNotification("🔔 Prise de médicament enregistrée ! Bravo pour votre suivi thérapeutique.")
            }
        }
    }

    fun addMedicationReminder(name: String, dosage: String, frequency: String, time: String) {
        viewModelScope.launch {
            repository.addMedicationReminder(
                MedicationReminderEntity(
                    medicineName = name,
                    dosage = dosage,
                    frequency = frequency,
                    timeOfDay = time,
                    isTakenToday = false,
                    startDate = "Aujourd'hui"
                )
            )
            showPushNotification("Rappel de traitement programmé pour $name ($time)")
        }
    }

    fun sendChatMessage(text: String) {
        viewModelScope.launch {
            val isPro = _activeUserRole.value == UserRole.PRATICIEN
            val sender = if (isPro) "Dr. Amina Kalala" else "Joseph Makula"
            repository.sendChatMessage(
                ChatMessageEntity(
                    senderName = sender,
                    isFromPractitioner = isPro,
                    message = text,
                    timestamp = "À l'instant"
                )
            )
        }
    }

    fun issueDigitalPrescription(medicinesText: String, doctorName: String) {
        viewModelScope.launch {
            repository.addPrescription(
                PrescriptionEntity(
                    practitionerName = doctorName,
                    date = "Aujourd'hui",
                    medicinesSummary = medicinesText,
                    isSigned = true,
                    pdfSummary = "Ordonnance Numérique Validée e-CPS Docta na Tshombo"
                )
            )
            showPushNotification("📄 Nouvelle ordonnance numérique délivrée et signée électroniquement !")
        }
    }

    fun togglePractitionerPresence() {
        _isPractitionerPresent.value = !_isPractitionerPresent.value
        val statusText = if (_isPractitionerPresent.value) "En consultation" else "Absent (RDV en ligne suspendus)"
        showPushNotification("Cabinet statut : $statusText")
    }

    fun showPushNotification(msg: String) {
        _notificationMessage.value = msg
    }

    fun clearNotification() {
        _notificationMessage.value = null
    }
}
