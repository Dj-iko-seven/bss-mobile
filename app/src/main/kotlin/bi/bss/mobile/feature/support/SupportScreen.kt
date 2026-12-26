package bi.bss.mobile.feature.support

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import bi.bss.mobile.core.designsystem.BssPicker
import bi.bss.mobile.core.designsystem.BssPrimaryButton
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.BssTextField
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.designsystem.StatusTone
import bi.bss.mobile.core.network.model.DemandeRequeteTypeDemande

@Composable
fun SupportScreen(
    modifier: Modifier = Modifier,
    viewModel: SupportViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(DemandeRequeteTypeDemande.QUESTION) }
    var reply by remember { mutableStateOf("") }

    state.selectedDetail?.let { (ticket, messages, attachments) ->
        AlertDialog(
            onDismissRequest = viewModel::closeTicket,
            title = { Text("${ticket.reference} — ${ticket.subject}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BssStatusBadge(ticket.status, StatusTone.INFO)
                    ticket.description?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 4) }
                    if (attachments.isNotEmpty()) Text("${stringResource(R.string.field_documents)}: ${attachments.size}", style = MaterialTheme.typography.labelSmall)
                    messages.forEach { m ->
                        Column {
                            Text("${m.author ?: "-"} · ${m.date ?: ""}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(m.content ?: "", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    BssTextField(reply, { reply = it }, stringResource(R.string.support_reply))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (reply.isNotBlank()) {
                        viewModel.sendMessage(ticket.id, reply) { reply = "" }
                    }
                }) { Text(stringResource(R.string.action_submit)) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { viewModel.deleteTicket(ticket.id) }) { Text(stringResource(R.string.action_delete)) }
                    TextButton(onClick = viewModel::closeTicket) { Text(stringResource(R.string.action_close)) }
                }
            }
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { if (!state.creating) showDialog = false },
            title = { Text(stringResource(R.string.action_new_request)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val types = DemandeRequeteTypeDemande.entries.map { (it.ordinal + 1L) to it.name }
                    BssPicker(stringResource(R.string.support_request_type), types, type.ordinal + 1L) {
                        type = DemandeRequeteTypeDemande.entries[(it - 1).toInt().coerceIn(0, 2)]
                    }
                    BssTextField(subject, { subject = it }, stringResource(R.string.field_subject))
                    BssTextField(description, { description = it }, stringResource(R.string.field_description), singleLine = false)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (subject.isNotBlank()) {
                            viewModel.create(subject.trim(), description.trim(), type) {
                                subject = ""; description = ""; showDialog = false
                            }
                        }
                    },
                    enabled = !state.creating && subject.isNotBlank()
                ) { Text(stringResource(R.string.action_submit)) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }, enabled = !state.creating) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.support_title), style = MaterialTheme.typography.headlineSmall)
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        BssPrimaryButton(text = stringResource(R.string.action_new_request), onClick = { showDialog = true })
        BssUiState(state = state.tickets, onRetry = viewModel::load) { tickets ->
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(tickets, key = { it.id }) { t ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${t.reference} - ${t.subject}", style = MaterialTheme.typography.titleSmall)
                            val tone = when (t.status) {
                                "RESOLUE" -> StatusTone.SUCCESS
                                "EN_COURS" -> StatusTone.INFO
                                "EN_ATTENTE", "NOUVELLE" -> StatusTone.WARNING
                                "FERMEE" -> StatusTone.NEUTRAL
                                else -> StatusTone.NEUTRAL
                            }
                            BssStatusBadge(t.status, tone)
                            t.date?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            TextButton(onClick = { viewModel.openTicket(t.id) }) { Text(stringResource(R.string.action_details)) }
                        }
                    }
                }
            }
        }
    }
}
