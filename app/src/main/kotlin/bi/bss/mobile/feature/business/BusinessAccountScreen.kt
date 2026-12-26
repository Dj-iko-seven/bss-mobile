package bi.bss.mobile.feature.business

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import bi.bss.mobile.R
import bi.bss.mobile.core.common.UiState
import bi.bss.mobile.core.designsystem.BssPicker
import bi.bss.mobile.core.designsystem.BssPrimaryButton
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.BssTextField
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.designsystem.StatusTone
import bi.bss.mobile.core.network.model.ProfilEntrepriseReponse
import bi.bss.mobile.core.network.model.ProfilEntrepriseRequete

@Composable
fun BusinessAccountScreen(
    modifier: Modifier = Modifier,
    viewModel: BusinessAccountViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var attachId by remember { mutableStateOf<Long?>(null) }
    var typeId by remember { mutableStateOf<Long?>(null) }
    var pieceType by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var specialtyLabel by remember { mutableStateOf("") }
    var activityLabel by remember { mutableStateOf("") }
    var activityDescription by remember { mutableStateOf("") }
    var interventionLabel by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val requestId = attachId
        val documentType = typeId
        if (uri != null && requestId != null && documentType != null) {
            runCatching {
                val name = context.contentResolver.getFileName(uri) ?: "justificatif"
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) viewModel.attachDocument(requestId, documentType, name, bytes, pieceType)
            }
        }
        attachId = null
    }

    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.role_business), style = MaterialTheme.typography.headlineSmall)
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }

        BssUiState(state = state.profile, onRetry = viewModel::load) { profile ->
            BusinessProfileEditor(profile, state.busy, viewModel::saveProfile)
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Spécialités", style = MaterialTheme.typography.titleMedium)
                state.specialties.forEach { item ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.libelle.orEmpty())
                        item.id?.let { id -> TextButton(onClick = { viewModel.deleteSpecialty(id) }) { Text(stringResource(R.string.action_delete)) } }
                    }
                }
                BssTextField(specialtyLabel, { specialtyLabel = it }, "Ajouter une spécialité")
                BssPrimaryButton(text = stringResource(R.string.action_add), enabled = specialtyLabel.isNotBlank(), loading = state.busy, onClick = {
                    viewModel.addSpecialty(specialtyLabel.trim()); specialtyLabel = ""
                })

                Text("Activités", style = MaterialTheme.typography.titleMedium)
                state.activities.forEach { item ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(item.libelle.orEmpty())
                            item.description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        }
                        item.id?.let { id -> TextButton(onClick = { viewModel.deleteActivity(id) }) { Text(stringResource(R.string.action_delete)) } }
                    }
                }
                BssTextField(activityLabel, { activityLabel = it }, "Nom de l'activité")
                BssTextField(activityDescription, { activityDescription = it }, stringResource(R.string.field_description), singleLine = false)
                BssPrimaryButton(text = stringResource(R.string.action_add), enabled = activityLabel.isNotBlank(), loading = state.busy, onClick = {
                    viewModel.addActivity(activityLabel.trim(), activityDescription.trim().ifBlank { null })
                    activityLabel = ""; activityDescription = ""
                })

                Text("Zones d'intervention", style = MaterialTheme.typography.titleMedium)
                state.interventionZones.forEach { item ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.libelleZone.orEmpty())
                        item.id?.let { id -> TextButton(onClick = { viewModel.deleteInterventionZone(id) }) { Text(stringResource(R.string.action_delete)) } }
                    }
                }
                BssTextField(interventionLabel, { interventionLabel = it }, "Zone d'intervention")
                BssPrimaryButton(text = stringResource(R.string.action_add), enabled = interventionLabel.isNotBlank(), loading = state.busy, onClick = {
                    viewModel.addInterventionZone(null, null, interventionLabel.trim()); interventionLabel = ""
                })
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.info_business_verification), style = MaterialTheme.typography.titleSmall)
                Text("Statut légal : " + (state.requests.firstOrNull()?.statut?.name ?: "PENDING"))
                BssTextField(note, { note = it }, stringResource(R.string.field_description), singleLine = false)
                BssPrimaryButton(
                    text = "Soumettre une demande de vérification",
                    loading = state.busy,
                    onClick = { viewModel.requestVerification(note.takeIf { it.isNotBlank() }); note = "" }
                )
                state.requests.forEach { request ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BssStatusBadge(request.statut?.name ?: "PENDING", when (request.statut?.name) {
                            "VERIFIED" -> StatusTone.SUCCESS
                            "REJECTED", "SUSPENDED" -> StatusTone.ERROR
                            "UNDER_REVIEW" -> StatusTone.INFO
                            else -> StatusTone.WARNING
                        })
                        request.motifRejet?.let { Text(stringResource(R.string.rejection_reason_label) + ": " + it, color = MaterialTheme.colorScheme.error) }
                        Text("Documents associés : " + request.documentIds.orEmpty().size)
                        TextButton(onClick = { attachId = request.id }) { Text(stringResource(R.string.account_attach_document)) }
                    }
                }
                if (attachId != null) {
                    val options = state.documentTypes.mapNotNull { d -> d.id?.let { it to (d.libelle ?: d.code ?: it.toString()) } }
                    BssPicker(stringResource(R.string.account_document_type), options, typeId) { typeId = it }
                    BssTextField(pieceType, { pieceType = it }, stringResource(R.string.account_type_justificatif))
                    BssPrimaryButton(
                        text = stringResource(R.string.action_add_file),
                        enabled = typeId != null && pieceType.isNotBlank(),
                        loading = state.busy,
                        onClick = { picker.launch("*/*") }
                    )
                    TextButton(onClick = { attachId = null }) { Text(stringResource(R.string.action_cancel)) }
                }
            }
        }
    }
}

@Composable
private fun BusinessProfileEditor(
    profile: ProfilEntrepriseReponse,
    busy: Boolean,
    onSave: (ProfilEntrepriseRequete) -> Unit
) {
    var official by remember(profile) { mutableStateOf(profile.nomOfficiel.orEmpty()) }
    var commercial by remember(profile) { mutableStateOf(profile.nomCommercial.orEmpty()) }
    var registration by remember(profile) { mutableStateOf(profile.numeroEnregistrement.orEmpty()) }
    var taxId by remember(profile) { mutableStateOf(profile.identifiantFiscal.orEmpty()) }
    var description by remember(profile) { mutableStateOf(profile.descriptionActivite.orEmpty()) }
    var phone by remember(profile) { mutableStateOf(profile.telephoneEntreprise.orEmpty()) }
    var email by remember(profile) { mutableStateOf(profile.emailEntreprise.orEmpty()) }
    var address by remember(profile) { mutableStateOf(profile.adresse.orEmpty()) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.account_profile_section), style = MaterialTheme.typography.titleMedium)
            Text("Vérification légale : " + (profile.statutVerification?.name ?: "EN_ATTENTE"))
            BssTextField(official, { official = it }, stringResource(R.string.field_official_name))
            BssTextField(commercial, { commercial = it }, stringResource(R.string.field_commercial_name))
            BssTextField(registration, { registration = it }, stringResource(R.string.field_rccm))
            BssTextField(taxId, { taxId = it }, stringResource(R.string.field_tax_id))
            BssTextField(description, { description = it }, stringResource(R.string.field_description), singleLine = false)
            BssTextField(phone, { phone = it }, stringResource(R.string.field_professional_phone))
            BssTextField(email, { email = it }, stringResource(R.string.field_email))
            BssTextField(address, { address = it }, stringResource(R.string.field_address), singleLine = false)
            BssPrimaryButton(text = stringResource(R.string.action_save), loading = busy, onClick = {
                onSave(ProfilEntrepriseRequete(
                    nomOfficiel = official,
                    nomCommercial = commercial,
                    numeroEnregistrement = registration,
                    identifiantFiscal = taxId,
                    descriptionActivite = description,
                    telephoneEntreprise = phone,
                    emailEntreprise = email,
                    adresse = address,
                    localisationId = profile.localisationId,
                    documentLogoId = profile.documentLogoId
                ))
            })
        }
    }
}

private fun android.content.ContentResolver.getFileName(uri: android.net.Uri): String? =
    query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (index >= 0) cursor.getString(index) else null
        } else null
    }
