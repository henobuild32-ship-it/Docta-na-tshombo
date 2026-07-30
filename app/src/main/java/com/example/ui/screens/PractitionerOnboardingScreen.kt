package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.*

/**
 * Practitioner Registration Wizard (3 steps)
 * 1. Identité et Spécialité (Specialty picker & Doctor photo upload)
 * 2. Documents Professionnels (CPS / Diploma dropzone scanner)
 * 3. Vérification et Engagement (RPPS/Adeli timeline verification)
 */
@Composable
fun PractitionerOnboardingWizard(
    onComplete: (String, String, String, String?) -> Unit,
    onBackToLanding: () -> Unit,
    isSeniorMode: Boolean
) {
    var step by remember { mutableIntStateOf(1) }

    // Form states - Empty defaults (no pre-filled fake data)
    var doctorName by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("") }
    var rppsNumber by remember { mutableStateOf("") }
    var uploadedDocName by remember { mutableStateOf<String?>(null) }
    var photoUri by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    val specialtiesList = listOf(
        "Médecin Généraliste", "Pédiatre", "Cardiologue",
        "Dermatologue", "Gynécologue-Obstétricien", "Ophtalmologue", "Neurologue"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { if (step > 1) step-- else onBackToLanding() }) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "Retour", tint = TextDark)
            }
            Text("Espace Praticien • Étape $step/3", fontWeight = FontWeight.Bold, color = SageDeep)
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (step) {
            1 -> {
                Text(
                    text = "Identité & Spécialité",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Doctor Photo Picker
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(WaterGreen)
                            .border(2.5.dp, SageDeep, CircleShape)
                            .clickable { photoPickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUri != null) {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = "Photo du médecin",
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.AddAPhoto,
                                    contentDescription = "Photo professionnelle",
                                    tint = SageDeep,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Photo", fontSize = 11.sp, color = SageDeep, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (photoUri == null) "Photo de profil professionnelle (recommandée)" else "✓ Photo médicale sélectionnée",
                        fontSize = 12.sp,
                        color = SageMedium,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = doctorName,
                    onValueChange = { doctorName = it },
                    label = { Text("Nom complet avec Titre (ex: Dr. Kabeya)") },
                    placeholder = { Text("Dr. Prénom Nom") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Spécialité médicale", fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    specialtiesList.forEach { item ->
                        val isSelected = specialty == item
                        Surface(
                            onClick = { specialty = item },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) SageDeep else SurfaceCard,
                            border = BorderStroke(1.dp, if (isSelected) SageDeep else SurfaceCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item,
                                    color = if (isSelected) Color.White else TextDark,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                if (isSelected) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Color.White)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { step = 2 },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SageDeep)
                ) {
                    Text("Continuer vers les documents")
                }
            }

            2 -> {
                Text(
                    text = "Documents Professionnels",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Téléversez votre carte CPS ou votre Diplôme médical pour validation.", color = TextMuted)

                Spacer(modifier = Modifier.height(20.dp))

                // Dropzone area with shield icon
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(WaterGreen)
                        .border(2.dp, SageMedium, RoundedCornerShape(24.dp))
                        .clickable {
                            uploadedDocName = "Carte_CPS_Validation.pdf"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = "Dropzone",
                            tint = SageDeep,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (uploadedDocName == null) "Appuyez pour scanner/charger votre carte CPS" else "✓ Document chargé : $uploadedDocName",
                            fontWeight = FontWeight.Bold,
                            color = SageDeep
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { step = 3 },
                    enabled = uploadedDocName != null,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SageDeep)
                ) {
                    Text("Étape finale de vérification")
                }
            }

            3 -> {
                Text(
                    text = "Vérification et Engagement",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = rppsNumber,
                    onValueChange = { rppsNumber = it },
                    label = { Text("Numéro RPPS / CNOM") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Verification Timeline
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Processus de certification :", fontWeight = FontWeight.Bold, color = TextDark)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("1. Soumission du dossier RPPS", color = SageDeep)
                        Text("2. Vérification par notre conseil médical (sous 24h)", color = TextMuted)
                        Text("3. Activation de la téléconsultation certifiée", color = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = { onComplete(doctorName, specialty, rppsNumber, photoUri) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(8.dp, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SageDeep)
                ) {
                    Text("Soumettre pour vérification", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
