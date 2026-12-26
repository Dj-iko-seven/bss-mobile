package bi.bss.mobile.feature.publicadmin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import bi.bss.mobile.R
import bi.bss.mobile.core.common.UserSession
import bi.bss.mobile.core.designsystem.BssPicker
import bi.bss.mobile.core.designsystem.BssPrimaryButton
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.BssTextField
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.designsystem.StatusTone
import bi.bss.mobile.core.network.model.ChangementStatutRequeteStatut
import bi.bss.mobile.core.network.model.DemandeRequeteTypeDemande

@Composable
fun PublicAdminDashboardScreen(
    session: UserSession?,
    modifier: Modifier = Modifier,
    viewModel: PublicAdminViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var type by remember { mutableStateOf(DemandeRequeteTypeDemande.QUESTION) }
    var titre by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var serviceName by remember { mutableStateOf("") }
    var serviceDescription by remember { mutableStateOf("") }
    var serviceConditions by remember { mutableStateOf("") }
    var serviceCost by remember { mutableStateOf("") }
    var informationTitle by remember { mutableStateOf("") }
    var informationContent by remember { mutableStateOf("") }
    var informationType by remember { mutableStateOf("") }
    var replyText by remember { mutableStateOf("") }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { if (!state.busy) showForm = false },
            title = { Text(stringResource(R.string.action_new_request)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val types = DemandeRequeteTypeDemande.entries.map { (it.ordinal + 1L) to it.name }
                    BssPicker(stringResource(R.string.support_request_type), types, type.ordinal + 1L) {
                        type = DemandeRequeteTypeDemande.entries[(it - 1).toInt().coerceIn(0, 2)]
                    }
                    BssTextField(titre, { titre = it }, stringResource(R.string.field_subject))
                    BssTextField(description, { description = it }, stringResource(R.string.field_description), singleLine = false)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.submitRequest(type, titre.trim(), description.trim())
                    titre = ""; description = ""; showForm = false
                }, enabled = !state.busy && titre.isNotBlank()) { Text(stringResource(R.string.action_submit)) }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PublicAdminStatusCard(session)
        Text(stringResource(R.string.public_admin_dashboard_title), style = MaterialTheme.typography.headlineSmall)
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        BssPrimaryButton(text = stringResource(R.string.action_new_request), onClick = { showForm = true })
        BssUiState(state = state.dashboard, onRetry = viewModel::load) { data ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(data.institutionName ?: stringResource(R.string.field_institution), style = MaterialTheme.typography.titleMedium)
                    data.profile?.fonction?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    data.profile?.statutProfessionnel?.let { BssStatusBadge(it.name, StatusTone.INFO) }
                    Text("Demandes citoyennes : ${data.scopedTickets.size}")
                    Text("Services publiés : ${data.scopedServices.size}")
                    Text("Informations publiées : ${data.scopedInformation.count { it.statut?.name == "PUBLIE" }}")
                }
            }
            Text(stringResource(R.string.account_requests_section), style = MaterialTheme.typography.titleMedium)
            data.myRequests.forEach { r ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${r.reference ?: r.id} · ${r.titre ?: "-"}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    BssStatusBadge(r.statut?.name ?: "PENDING", StatusTone.WARNING)
                }
            }
            Text("Gestion des services de l'institution", style = MaterialTheme.typography.titleMedium)
            BssTextField(serviceName, { serviceName = it }, "Nom du service")
            BssTextField(serviceDescription, { serviceDescription = it }, stringResource(R.string.field_description), singleLine = false)
            BssTextField(serviceConditions, { serviceConditions = it }, stringResource(R.string.field_conditions), singleLine = false)
            BssTextField(serviceCost, { serviceCost = it }, "Coût éventuel")
            BssPrimaryButton(
                text = "Ajouter le service",
                enabled = serviceName.isNotBlank() && data.institutionId != null,
                loading = state.busy,
                onClick = {
                    viewModel.createService(serviceName.trim(), serviceDescription.trim(), serviceConditions.trim(), serviceCost.toDoubleOrNull())
                    serviceName = ""; serviceDescription = ""; serviceConditions = ""; serviceCost = ""
                }
            )
            data.scopedServices.forEach { s ->
                Text("${s.name} (${s.status})", style = MaterialTheme.typography.bodySmall)
            }

            Text("Informations publiques", style = MaterialTheme.typography.titleMedium)
            BssTextField(informationTitle, { informationTitle = it }, stringResource(R.string.field_subject))
            BssTextField(informationContent, { informationContent = it }, stringResource(R.string.field_description), singleLine = false)
            BssTextField(informationType, { informationType = it }, "Type d'information")
            BssPrimaryButton(
                text = "Enregistrer en brouillon",
                enabled = informationTitle.isNotBlank() && informationContent.isNotBlank() && informationType.isNotBlank() && data.institutionId != null,
                loading = state.busy,
                onClick = {
                    viewModel.createInformation(informationTitle.trim(), informationContent.trim(), informationType.trim())
                    informationTitle = ""; informationContent = ""; informationType = ""
                }
            )
            data.scopedInformation.forEach { info ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(info.titre.orEmpty(), style = MaterialTheme.typography.titleSmall)
                        Text(info.statut?.name.orEmpty(), style = MaterialTheme.typography.bodySmall)
                    }
                    if (info.id != null && info.statut?.name != "PUBLIE") {
                        TextButton(onClick = { viewModel.publishInformation(info.id) }) { Text("Publier") }
                    }
                }
            }

            Text(stringResource(R.string.public_admin_scoped_tickets), style = MaterialTheme.typography.titleMedium)
            data.scopedTickets.forEach { ticket ->
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${ticket.reference ?: ticket.id} · ${ticket.titre ?: "-"}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        BssStatusBadge(ticket.statut?.name ?: "NOUVELLE", StatusTone.INFO)
                    }
                    ticket.id?.let { id ->
                        BssPicker(
                            "Statut",
                            ChangementStatutRequeteStatut.entries.map { it.ordinal.toLong() to it.name },
                            ticket.statut?.let { status -> ChangementStatutRequeteStatut.entries.firstOrNull { it.name == status.name }?.ordinal?.toLong() }
                        ) { selected ->
                            ChangementStatutRequeteStatut.entries.getOrNull(selected.toInt())?.let { viewModel.updateTicketStatus(id, it) }
                        }
                        BssTextField(replyText, { replyText = it }, "Réponse au citoyen", singleLine = false)
                        TextButton(
                            enabled = replyText.isNotBlank() && !state.busy,
                            onClick = { viewModel.replyToTicket(id, replyText.trim()); replyText = "" }
                        ) { Text("Envoyer la réponse") }
                    }
                }
            }
        }
    }
}
