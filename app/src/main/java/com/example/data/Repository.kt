package com.example.data

import com.example.data.db.*
import kotlinx.coroutines.flow.Flow

class Repository(private val db: AppDatabase) {

    val userProfile: Flow<UserProfileEntity?> = db.userProfileDao().getUserProfile()
    val allPractitioners: Flow<List<PractitionerEntity>> = db.practitionerDao().getAllPractitioners()
    val favoritePractitioners: Flow<List<PractitionerEntity>> = db.practitionerDao().getFavoritePractitioners()
    val upcomingAppointments: Flow<List<AppointmentEntity>> = db.appointmentDao().getUpcomingAppointments()
    val allAppointments: Flow<List<AppointmentEntity>> = db.appointmentDao().getAllAppointments()
    val medicationReminders: Flow<List<MedicationReminderEntity>> = db.medicationReminderDao().getAllReminders()
    val prescriptions: Flow<List<PrescriptionEntity>> = db.prescriptionDao().getAllPrescriptions()
    val chatMessages: Flow<List<ChatMessageEntity>> = db.chatMessageDao().getAllMessages()

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        db.userProfileDao().insertOrUpdateProfile(profile)
    }

    suspend fun toggleSeniorMode(isSenior: Boolean) {
        db.userProfileDao().updateSeniorMode(isSenior)
    }

    suspend fun toggleFavoritePractitioner(id: String, isFav: Boolean) {
        db.practitionerDao().toggleFavorite(id, isFav)
    }

    suspend fun addAppointment(appointment: AppointmentEntity) {
        db.appointmentDao().insertAppointment(appointment)
    }

    suspend fun cancelAppointment(id: Long) {
        db.appointmentDao().updateAppointmentStatus(id, "CANCELLED")
    }

    suspend fun addMedicationReminder(reminder: MedicationReminderEntity) {
        db.medicationReminderDao().insertReminder(reminder)
    }

    suspend fun toggleMedicationTaken(id: Long, isTaken: Boolean) {
        db.medicationReminderDao().updateTakenState(id, isTaken)
    }

    suspend fun addPrescription(prescription: PrescriptionEntity) {
        db.prescriptionDao().insertPrescription(prescription)
    }

    suspend fun sendChatMessage(message: ChatMessageEntity) {
        db.chatMessageDao().insertMessage(message)
    }

    suspend fun updateProfilePhoto(photoUri: String) {
        val current = db.userProfileDao().getUserProfile()
        db.userProfileDao().insertOrUpdateProfile(
            UserProfileEntity(
                id = "current_user",
                role = "PATIENT",
                firstName = "",
                lastName = "",
                email = "",
                phone = "",
                profileImageUri = photoUri
            )
        )
    }

    suspend fun registerPatient(
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        photoUri: String?
    ) {
        db.userProfileDao().insertOrUpdateProfile(
            UserProfileEntity(
                id = "current_user",
                role = "PATIENT",
                firstName = firstName,
                lastName = lastName,
                email = email,
                phone = phone,
                profileImageUri = photoUri,
                isVerified = true
            )
        )
    }

    suspend fun registerPractitioner(
        doctorName: String,
        specialty: String,
        rppsNumber: String,
        photoUri: String?
    ) {
        db.userProfileDao().insertOrUpdateProfile(
            UserProfileEntity(
                id = "current_user",
                role = "PRATICIEN",
                firstName = doctorName,
                lastName = "",
                email = "",
                phone = "",
                specialty = specialty,
                rppsNumber = rppsNumber,
                profileImageUri = photoUri,
                isVerified = true
            )
        )
    }

    suspend fun seedInitialDataIfNeeded() {
        // Initial user profile
        db.userProfileDao().insertOrUpdateProfile(
            UserProfileEntity(
                id = "current_user",
                role = "PATIENT",
                firstName = "Joseph",
                lastName = "Makula",
                email = "joseph.makula@example.com",
                phone = "+243 812 345 678",
                isSeniorMode = false
            )
        )

        // Initial Doctors
        val samplePractitioners = listOf(
            PractitionerEntity(
                id = "doc_1",
                name = "Dr. Amina Kalala",
                specialty = "Médecin Généraliste",
                address = "Avenue Tombalbaye 45, Kinshasa Gombe",
                avatarDrawableName = "img_doctor_hero",
                rating = 4.9f,
                reviewCount = 124,
                price = "25 000 FC / 15$",
                bio = "Spécialiste en médecine de famille et suivi préventif. 12 ans d'expérience.",
                rpps = "CNOM-CD-89412",
                isFavorite = true,
                isOnlineForTeleconsult = true
            ),
            PractitionerEntity(
                id = "doc_2",
                name = "Dr. Jean-Marc Lukusa",
                specialty = "Pédiatre & Néonatologue",
                address = "Clinique Ngaliema, Kinshasa",
                avatarDrawableName = "img_doctor_hero",
                rating = 4.8f,
                reviewCount = 98,
                price = "30 000 FC / 20$",
                bio = "Ancien chef de clinique, expert en accompagnement pédiatrique et développement.",
                rpps = "CNOM-CD-74102",
                isFavorite = true,
                isOnlineForTeleconsult = true
            ),
            PractitionerEntity(
                id = "doc_3",
                name = "Dr. Chantal Mukendi",
                specialty = "Cardiologue",
                address = "Centre Médical de Limete, 7ème Rue",
                avatarDrawableName = "img_doctor_hero",
                rating = 4.95f,
                reviewCount = 210,
                price = "40 000 FC / 25$",
                bio = "Consultations cardiologiques complètes, suivi hypertension et dépistage électrocardiogramme.",
                rpps = "CNOM-CD-33219",
                isFavorite = false,
                isOnlineForTeleconsult = true
            ),
            PractitionerEntity(
                id = "doc_4",
                name = "Dr. Sarah Tshiala",
                specialty = "Dermatologue & Vénérologue",
                address = "Avenue de la Justice, Gombe",
                avatarDrawableName = "img_doctor_hero",
                rating = 4.7f,
                reviewCount = 86,
                price = "35 000 FC / 22$",
                bio = "Dermatologie esthétique et médicale. Téléconsultation rapide pour avis cutané.",
                rpps = "CNOM-CD-55120",
                isFavorite = false,
                isOnlineForTeleconsult = true
            )
        )
        db.practitionerDao().insertPractitioners(samplePractitioners)

        // Seed sample appointment
        db.appointmentDao().insertAppointment(
            AppointmentEntity(
                practitionerId = "doc_1",
                practitionerName = "Dr. Amina Kalala",
                practitionerSpecialty = "Médecin Généraliste",
                practitionerAvatar = "img_doctor_hero",
                date = "Demain, 14:30",
                time = "14:30",
                type = "TELECONSULTATION",
                motif = "Consultation de suivi tensionnel",
                status = "CONFIRMED",
                userNote = "Prendre connaissance du dernier relevé de tension.",
                address = "Téléconsultation en ligne sécurisée"
            )
        )

        // Seed sample medication reminders
        val sampleReminders = listOf(
            MedicationReminderEntity(
                medicineName = "Amoxicilline 500mg",
                dosage = "1 gélule",
                frequency = "2 fois par jour",
                timeOfDay = "08:00, 20:00",
                isTakenToday = true,
                startDate = "2026-07-28",
                notes = "Prendre pendant le repas du matin et soir."
            ),
            MedicationReminderEntity(
                medicineName = "Paracétamol 1000mg",
                dosage = "1 comprimé",
                frequency = "3 fois par jour si besoin",
                timeOfDay = "08:00, 14:00, 20:00",
                isTakenToday = false,
                startDate = "2026-07-30",
                notes = "En cas de douleur ou fièvre."
            ),
            MedicationReminderEntity(
                medicineName = "Amlodipine 5mg",
                dosage = "1 comprimé le matin",
                frequency = "Tous les matins",
                timeOfDay = "08:00",
                isTakenToday = false,
                startDate = "2026-06-01",
                notes = "Traitement quotidien tensionnel."
            )
        )
        for (r in sampleReminders) {
            db.medicationReminderDao().insertReminder(r)
        }

        // Seed sample prescription
        db.prescriptionDao().insertPrescription(
            PrescriptionEntity(
                practitionerName = "Dr. Amina Kalala",
                date = "30 Juillet 2026",
                medicinesSummary = "1. Amoxicilline 500mg - 2/jour (7 jours)\n2. Paracétamol 1g - 3/jour si besoin",
                isSigned = true,
                pdfSummary = "Ordonnance Numérique Certifiée #DOCTA-2026-8891\nSignature Électronique e-CPS Validée."
            )
        )

        // Seed sample chat messages
        val sampleMessages = listOf(
            ChatMessageEntity(
                senderName = "Dr. Amina Kalala",
                isFromPractitioner = true,
                message = "Bonjour Joseph, j'ai bien reçu votre bilan sanguin. Tout semble très encourageant.",
                timestamp = "10:15",
                isVerified = true
            ),
            ChatMessageEntity(
                senderName = "Joseph Makula",
                isFromPractitioner = false,
                message = "Merci Docteur ! Dois-je continuer l'Amlodipine à la même dose ?",
                timestamp = "10:18"
            ),
            ChatMessageEntity(
                senderName = "Dr. Amina Kalala",
                isFromPractitioner = true,
                message = "Oui, conservez la dose de 5mg chaque matin. Je vous envoie la prescription renouvelée.",
                timestamp = "10:20",
                attachmentName = "Ordonnance_30_07_2026.pdf",
                isVerified = true
            )
        )
        for (m in sampleMessages) {
            db.chatMessageDao().insertMessage(m)
        }
    }
}
