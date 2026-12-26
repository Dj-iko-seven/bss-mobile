package bi.bss.mobile.feature.auth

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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import bi.bss.mobile.R
import bi.bss.mobile.core.common.UserRole
import bi.bss.mobile.core.designsystem.BssPicker
import bi.bss.mobile.core.designsystem.BssPrimaryButton
import bi.bss.mobile.core.designsystem.BssSecondaryButton
import bi.bss.mobile.core.designsystem.BssTextField
import bi.bss.mobile.domain.model.RegisterRequest

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    onSubmit: (RegisterRequest) -> Unit,
    references: RegisterViewModel,
    language: String = "fr",
    isLoading: Boolean = false,
    submissionError: String? = null,
    submissionSuccess: Boolean = false,
    submissionDemandeId: Long? = null
) {
    val refState by references.ref.collectAsState()
    var step by remember { mutableIntStateOf(1) }
    var role by remember { mutableStateOf(UserRole.CITIZEN) }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }

    // Localisation (citoyen)
    var provinceId by remember { mutableStateOf<Long?>(null) }
    var communeId by remember { mutableStateOf<Long?>(null) }
    var zoneId by remember { mutableStateOf<Long?>(null) }
    var collineId by remember { mutableStateOf<Long?>(null) }

    // Entreprise (champs OpenAPI InscriptionEntrepriseRequete)
    var orgName by remember { mutableStateOf("") }
    var commercialName by remember { mutableStateOf("") }
    var registrationNumber by remember { mutableStateOf("") }
    var taxId by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    // Agent public (champs OpenAPI InscriptionAgentPublicRequete)
    var institutionId by remember { mutableStateOf<Long?>(null) }
    var professionalEmail by remember { mutableStateOf("") }
    var professionalPhone by remember { mutableStateOf("") }
    var jobTitle by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var responsibilities by remember { mutableStateOf("") }

    var consent by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val required = stringResource(R.string.field_required)
    val passMismatch = stringResource(R.string.passwords_not_match)
    val consentRequired = stringResource(R.string.register_consent_required)

    val provinceOptions = refState.provinces.mapNotNull { it.id?.toLong()?.let { id -> id to (it.nom ?: it.code ?: id.toString()) } }
    val communeOptions = refState.communes.mapNotNull { it.id?.toLong()?.let { id -> id to (it.nom ?: it.code ?: id.toString()) } }
    val zoneOptions = refState.zones.mapNotNull { it.id?.toLong()?.let { id -> id to (it.nom ?: it.code ?: id.toString()) } }
    val collineOptions = refState.collines.mapNotNull { it.id?.toLong()?.let { id -> id to (it.nom ?: it.code ?: id.toString()) } }
    val institutionOptions = refState.institutions.mapNotNull { it.id?.let { id -> id to (it.nomOfficiel ?: it.typeInstitution ?: id.toString()) } }
    val context = LocalContext.current
    var selectedDocumentTypeId by remember { mutableStateOf<Long?>(null) }
    var justificationType by remember { mutableStateOf("") }
    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val requestId = submissionDemandeId
        val documentTypeId = selectedDocumentTypeId
        if (uri != null && requestId != null && documentTypeId != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val fileName = context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            } ?: "justificatif"
            val bytes = runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
            if (bytes == null) references.clearDocumentMessage()
            else references.attachPublicAdminDocument(requestId, documentTypeId, fileName, mime, bytes, justificationType)
        }
    }

    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())) {
        Text(stringResource(R.string.register_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.register_step_of, step, 4), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        if (submissionSuccess) {
            val isPublicAdmin = role == UserRole.PUBLIC_ADMIN
            Text(stringResource(if (isPublicAdmin) R.string.register_pending_title else R.string.register_success_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(if (isPublicAdmin) R.string.register_pending_message else R.string.register_success_message))
            if (isPublicAdmin) {
                Spacer(Modifier.height(8.dp))
                Text("${stringResource(R.string.status_label)}: ${submissionDemandeId?.let { "${stringResource(R.string.reference_label)} #$it" } ?: stringResource(R.string.status_pending)}")
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.info_public_admin_documents), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                BssPicker(
                    stringResource(R.string.account_document_type),
                    refState.documentTypes.mapNotNull { item -> item.id?.let { it to (item.libelle ?: item.code ?: it.toString()) } },
                    selectedDocumentTypeId
                ) { selectedDocumentTypeId = it }
                BssTextField(justificationType, { justificationType = it }, stringResource(R.string.account_type_justificatif))
                refState.documentMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                BssPrimaryButton(
                    text = stringResource(R.string.action_add_file),
                    enabled = submissionDemandeId != null && selectedDocumentTypeId != null && justificationType.isNotBlank(),
                    onClick = { documentPicker.launch("*/*") }
                )
            }
            Spacer(Modifier.height(20.dp))
            BssPrimaryButton(text = stringResource(R.string.action_back_home), onClick = onDone)
            return@Column
        }

        when (step) {
            1 -> {
                Text(stringResource(R.string.register_choose_profile), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                listOf(
                    Triple(UserRole.CITIZEN, R.string.role_citizen, R.string.role_citizen_desc),
                    Triple(UserRole.BUSINESS, R.string.role_business, R.string.role_business_desc),
                    Triple(UserRole.PUBLIC_ADMIN, R.string.role_public_admin, R.string.role_public_admin_desc)
                ).forEach { (r, label, desc) ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).selectable(selected = role == r, onClick = { role = r }, role = Role.RadioButton)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = role == r, onClick = null)
                            Column(Modifier.padding(start = 8.dp)) {
                                Text(stringResource(label), style = MaterialTheme.typography.titleSmall)
                                Text(stringResource(desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            2 -> {
                Text(stringResource(R.string.register_account_info), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                BssTextField(email, { email = it }, stringResource(R.string.field_email))
                Spacer(Modifier.height(8.dp))
                BssTextField(phone, { phone = it }, stringResource(R.string.field_phone))
                Spacer(Modifier.height(8.dp))
                BssTextField(password, { password = it }, stringResource(R.string.field_password), supportingText = stringResource(R.string.password_hint))
                Spacer(Modifier.height(8.dp))
                BssTextField(confirm, { confirm = it }, stringResource(R.string.field_password_confirm))
            }

            3 -> {
                when (role) {
                    UserRole.CITIZEN -> {
                        Text(stringResource(R.string.register_citizen_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        BssTextField(lastName, { lastName = it }, stringResource(R.string.field_last_name))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(firstName, { firstName = it }, stringResource(R.string.field_first_name))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(birthDate, { birthDate = it }, stringResource(R.string.field_birth_date))
                        Spacer(Modifier.height(8.dp))
                        BssPicker(stringResource(R.string.field_province), provinceOptions, provinceId) { id ->
                            provinceId = id; communeId = null; zoneId = null; collineId = null
                            references.loadCommunes(id)
                        }
                        Spacer(Modifier.height(8.dp))
                        BssPicker(stringResource(R.string.field_commune), communeOptions, communeId) { id ->
                            communeId = id; zoneId = null; collineId = null
                            references.loadZones(id)
                        }
                        Spacer(Modifier.height(8.dp))
                        BssPicker(stringResource(R.string.field_zone), zoneOptions, zoneId) { id ->
                            zoneId = id; collineId = null
                            references.loadCollines(id)
                        }
                        Spacer(Modifier.height(8.dp))
                        BssPicker(stringResource(R.string.field_zone) + " / Colline", collineOptions, collineId) { collineId = it }
                    }

                    UserRole.BUSINESS -> {
                        Text(stringResource(R.string.register_business_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        BssTextField(orgName, { orgName = it }, stringResource(R.string.field_official_name))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(commercialName, { commercialName = it }, stringResource(R.string.field_commercial_name))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(registrationNumber, { registrationNumber = it }, stringResource(R.string.field_rccm))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(taxId, { taxId = it }, stringResource(R.string.field_tax_id))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(address, { address = it }, stringResource(R.string.field_address), singleLine = false)
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.info_business_verification), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.info_registration_gap), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    UserRole.PUBLIC_ADMIN -> {
                        Text(stringResource(R.string.register_public_admin_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.pa_block_agent), style = MaterialTheme.typography.titleSmall)
                        BssTextField(lastName, { lastName = it }, stringResource(R.string.field_last_name))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(firstName, { firstName = it }, stringResource(R.string.field_first_name))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(professionalEmail, { professionalEmail = it }, stringResource(R.string.field_professional_email))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(professionalPhone, { professionalPhone = it }, stringResource(R.string.field_professional_phone))
                        Spacer(Modifier.height(12.dp))
                        Text(stringResource(R.string.pa_block_institution), style = MaterialTheme.typography.titleSmall)
                        BssPicker(stringResource(R.string.field_institution), institutionOptions, institutionId) { institutionId = it }
                        Spacer(Modifier.height(4.dp))
                        refState.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.field_ministry), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(R.string.info_registration_gap), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Text(stringResource(R.string.pa_block_function), style = MaterialTheme.typography.titleSmall)
                        BssTextField(jobTitle, { jobTitle = it }, stringResource(R.string.field_job_title))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(department, { department = it }, stringResource(R.string.field_department))
                        Spacer(Modifier.height(8.dp))
                        BssTextField(responsibilities, { responsibilities = it }, stringResource(R.string.field_responsibilities), singleLine = false)
                        Spacer(Modifier.height(12.dp))
                        Text(stringResource(R.string.pa_block_documents), style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(R.string.info_public_admin_documents), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    UserRole.SUPER_ADMIN -> { /* strictement exclu de l'inscription publique */ }
                }
            }

            4 -> {
                Text(stringResource(R.string.register_review_title), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("${stringResource(R.string.register_choose_profile)}: ${role.name}")
                Text("${stringResource(R.string.field_email)}: $email")
                Text("${stringResource(R.string.field_phone)}: $phone")
                institutionId?.let { Text("${stringResource(R.string.field_institution)}: ${institutionOptions.firstOrNull { o -> o.first == it }?.second}") }
                provinceId?.let { Text("${stringResource(R.string.field_province)}: ${provinceOptions.firstOrNull { o -> o.first == it }?.second}") }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = consent, onCheckedChange = { consent = it })
                    Text(stringResource(R.string.register_consent), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        submissionError?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(20.dp))
        BssPrimaryButton(
            text = stringResource(if (step < 4) R.string.action_continue else R.string.action_submit),
            loading = isLoading,
            onClick = {
                error = null
                when (step) {
                    1 -> step = 2
                    2 -> {
                        if (email.isBlank() || phone.isBlank() || password.length < 8) error = required
                        else if (password != confirm) error = passMismatch
                        else step = 3
                    }

                    3 -> {
                        val ok = when (role) {
                            UserRole.CITIZEN -> lastName.isNotBlank() && firstName.isNotBlank()
                            UserRole.BUSINESS -> orgName.isNotBlank()
                            UserRole.PUBLIC_ADMIN -> lastName.isNotBlank() && firstName.isNotBlank() && institutionId != null
                            UserRole.SUPER_ADMIN -> false
                        }
                        if (!ok) error = required else step = 4
                    }

                    4 -> {
                        if (!consent) error = consentRequired
                        else onSubmit(
                            RegisterRequest(
                                role = role,
                                email = email.trim(),
                                phone = phone.trim(),
                                password = password,
                                language = language,
                                firstName = firstName.takeIf { it.isNotBlank() },
                                lastName = lastName.takeIf { it.isNotBlank() },
                                birthDate = birthDate.takeIf { it.isNotBlank() },
                                provinceId = provinceId,
                                communeId = communeId,
                                zoneId = zoneId,
                                collineId = collineId,
                                organizationName = orgName.takeIf { it.isNotBlank() },
                                commercialName = commercialName.takeIf { it.isNotBlank() },
                                registrationNumber = registrationNumber.takeIf { it.isNotBlank() },
                                taxId = taxId.takeIf { it.isNotBlank() },
                                address = address.takeIf { it.isNotBlank() },
                                institutionId = institutionId,
                                jobTitle = jobTitle.takeIf { it.isNotBlank() },
                                department = department.takeIf { it.isNotBlank() },
                                professionalEmail = professionalEmail.takeIf { it.isNotBlank() },
                                professionalPhone = professionalPhone.takeIf { it.isNotBlank() },
                                responsibilities = responsibilities.takeIf { it.isNotBlank() }
                            )
                        )
                    }
                }
            }
        )
        Spacer(Modifier.height(8.dp))
        BssSecondaryButton(text = stringResource(R.string.action_back), onClick = { if (step > 1) step-- else onBack() })
    }
}
