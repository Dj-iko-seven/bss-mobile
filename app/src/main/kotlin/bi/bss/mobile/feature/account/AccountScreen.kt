package bi.bss.mobile.feature.account

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import bi.bss.mobile.R
import bi.bss.mobile.core.common.UserRole
import bi.bss.mobile.core.common.UserSession
import bi.bss.mobile.core.designsystem.BssPicker
import bi.bss.mobile.core.designsystem.BssPrimaryButton
import bi.bss.mobile.core.designsystem.BssSecondaryButton
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.BssTextField
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.designsystem.StatusTone
import bi.bss.mobile.core.network.model.PreferenceRequeteCanal
import bi.bss.mobile.feature.business.BusinessAccountScreen

@Composable
fun AccountScreen(
    session: UserSession?,
    onChangeLanguage: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var phone by remember { mutableStateOf("") }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var verificationTarget by remember { mutableStateOf<String?>(null) }
    var attachRequestId by remember { mutableStateOf<Long?>(null) }
    var justificatifType by remember { mutableStateOf("") }
    var selectedDocTypeId by remember { mutableStateOf<Long?>(null) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val reqId = attachRequestId
        val docTypeId = selectedDocTypeId
        if (uri != null && reqId != null && docTypeId != null) {
            runCatching {
                val name = context.contentResolver.getFileName(uri) ?: "justificatif"
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    viewModel.attachDocument(
                        reqId, docTypeId, name, bytes,
                        justificatifType.ifBlank { name.substringBefore('.') }
                    )
                }
            }.onFailure { /* lecture impossible : l'utilisateur peut retenter */ }
        }
        attachRequestId = null
    }

    val langs = listOf("fr" to R.string.lang_fr, "rn" to R.string.lang_rn, "en" to R.string.lang_en, "sw" to R.string.lang_sw)
    val docTypeOptions = state.documentTypes.mapNotNull { it.id?.let { id -> id to (it.libelle ?: it.code ?: id.toString()) } }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.headlineSmall)
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }

        BssUiState(state = state.profile, onRetry = viewModel::load) { profile ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.account_profile_section), style = MaterialTheme.typography.titleMedium)
                    Text("${stringResource(R.string.field_email)}: ${profile.email ?: "-"}")
                    Text("${stringResource(R.string.field_phone)}: ${profile.telephone ?: "-"}")
                    Text("${stringResource(R.string.status_label)}: ${profile.statutCompte ?: "-"} · ${session?.role?.name ?: "-"}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BssStatusBadge(
                            stringResource(if (profile.emailVerifie) R.string.account_verified else R.string.account_unverified) + " (Email)",
                            if (profile.emailVerifie) StatusTone.SUCCESS else StatusTone.WARNING
                        )
                        BssStatusBadge(
                            stringResource(if (profile.telephoneVerifie) R.string.account_verified else R.string.account_unverified) + " (SMS)",
                            if (profile.telephoneVerifie) StatusTone.SUCCESS else StatusTone.WARNING
                        )
                    }
                    BssTextField(phone, { phone = it }, stringResource(R.string.field_phone))
                    BssPrimaryButton(
                        text = stringResource(R.string.action_save),
                        loading = state.busy,
                        onClick = { viewModel.savePhone(phone, profile.codeLangue) }
                    )
                    Text(stringResource(R.string.profile_language), style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        langs.forEach { (tag, label) ->
                            FilterChip(
                                selected = profile.codeLangue == tag || (profile.codeLangue == null && session?.language == tag),
                                onClick = { viewModel.saveLanguage(tag, onChangeLanguage) },
                                label = { Text(stringResource(label)) }
                            )
                        }
                    }
                }
            }
        }

        if (session?.role == UserRole.BUSINESS) {
            BusinessAccountScreen(modifier = Modifier.fillMaxWidth())
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.account_security_section), style = MaterialTheme.typography.titleMedium)
                BssTextField(oldPassword, { oldPassword = it }, stringResource(R.string.account_old_password), password = true)
                BssTextField(newPassword, { newPassword = it }, stringResource(R.string.account_new_password), password = true)
                BssPrimaryButton(
                    text = stringResource(R.string.account_change_password),
                    loading = state.busy,
                    onClick = { viewModel.changePassword(oldPassword, newPassword); oldPassword = ""; newPassword = "" }
                )
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.account_verification_section), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { verificationTarget = "EMAIL"; viewModel.requestVerification("EMAIL") }) {
                        Text(stringResource(R.string.account_email_verification))
                    }
                    TextButton(onClick = { verificationTarget = "PHONE"; viewModel.requestVerification("PHONE") }) {
                        Text(stringResource(R.string.account_phone_verification))
                    }
                }
                if (state.verificationSent != null || verificationTarget != null) {
                    BssTextField(code, { code = it }, stringResource(R.string.account_code))
                    BssSecondaryButton(
                        text = stringResource(R.string.account_verify_code),
                        onClick = {
                            val target = verificationTarget ?: state.verificationSent ?: "EMAIL"
                            viewModel.confirmVerification(target, code)
                            code = ""
                        }
                    )
                }
                if (state.sessions.isNotEmpty()) {
                    Text(stringResource(R.string.account_sessions_section), style = MaterialTheme.typography.titleSmall)
                    state.sessions.forEach { s ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(s.appareil ?: "Session #${s.id}", style = MaterialTheme.typography.bodySmall)
                                Text("${s.adresseIp ?: "-"} · ${s.dateCreation ?: ""}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = { viewModel.revokeSession(s.id) }) {
                                Text(stringResource(R.string.account_revoke_session))
                            }
                        }
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.account_notifications_section), style = MaterialTheme.typography.titleMedium)
                if (state.preferences.isEmpty()) {
                    Text(stringResource(R.string.empty_generic), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                state.preferences.forEach { pref ->
                    val canal = runCatching { PreferenceRequeteCanal.valueOf(pref.canal ?: "APPLICATION") }
                        .getOrDefault(PreferenceRequeteCanal.APPLICATION)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("${pref.typeNotification ?: "-"} (${pref.canal ?: "-"})", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = pref.estActif,
                            onCheckedChange = { pref.typeNotification?.let { t -> viewModel.togglePreference(t, canal, it) } }
                        )
                    }
                }
            }
        }

        if (session?.role == UserRole.PUBLIC_ADMIN) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.account_requests_section), style = MaterialTheme.typography.titleMedium)
                    if (state.requests.isEmpty()) {
                        Text(stringResource(R.string.empty_generic), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    state.requests.forEach { r ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${stringResource(R.string.reference_label)}: ${r.reference ?: "-"} · ${r.type ?: ""}", style = MaterialTheme.typography.titleSmall)
                            BssStatusBadge(r.statut ?: "EN_ATTENTE", StatusTone.WARNING)
                            Text("${r.date ?: ""}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            TextButton(onClick = {
                                attachRequestId = r.id
                                selectedDocTypeId = docTypeOptions.firstOrNull()?.first
                            }) { Text(stringResource(R.string.account_attach_document)) }
                        }
                    }
                    if (attachRequestId != null) {
                        BssPicker(stringResource(R.string.account_document_type), docTypeOptions, selectedDocTypeId) { selectedDocTypeId = it }
                        BssTextField(justificatifType, { justificatifType = it }, stringResource(R.string.account_type_justificatif))
                        BssPrimaryButton(
                            text = stringResource(R.string.action_add_file),
                            onClick = { filePicker.launch("*/*") },
                            enabled = selectedDocTypeId != null
                        )
                        TextButton(onClick = { attachRequestId = null }) { Text(stringResource(R.string.action_cancel)) }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        BssSecondaryButton(text = stringResource(R.string.action_logout), onClick = onLogout)
    }
}

private fun android.content.ContentResolver.getFileName(uri: android.net.Uri): String? {
    return query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (!cursor.moveToFirst()) return null
        val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        if (idx >= 0) cursor.getString(idx) else null
    }
}
