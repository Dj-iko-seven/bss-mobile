package bi.bss.mobile.feature.superadmin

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
import androidx.compose.material3.OutlinedTextField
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
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.designsystem.StatusTone
import bi.bss.mobile.core.network.model.DecisionRequeteDecision
import bi.bss.mobile.core.network.model.VerificationRequeteResultat

@Composable
fun AdminValidationsScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val message by viewModel.actionMessage.collectAsState()
    var pendingDecision by remember { mutableStateOf<Pair<Long, DecisionRequeteDecision>?>(null) }
    var motif by remember { mutableStateOf("") }

    pendingDecision?.let { (id, decision) ->
        AlertDialog(
            onDismissRequest = { pendingDecision = null },
            title = { Text(stringResource(R.string.field_reason_motif)) },
            text = {
                OutlinedTextField(
                    value = motif,
                    onValueChange = { motif = it },
                    label = { Text(stringResource(R.string.field_reason_motif)) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.decide(id, decision, motif.takeIf { it.isNotBlank() })
                    pendingDecision = null
                    motif = ""
                }) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDecision = null }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.nav_validations), style = MaterialTheme.typography.headlineSmall)
        message?.let {
            Text(it, color = MaterialTheme.colorScheme.primary)
            TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) }
        }
        BssUiState(state = state, onRetry = viewModel::load) { requests ->
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(requests, key = { it.id }) { r ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${stringResource(R.string.reference_label)} ${r.reference} — ${r.applicantName}", style = MaterialTheme.typography.titleSmall)
                            Text(r.institution, style = MaterialTheme.typography.bodySmall)
                            Text("${r.type} · ${r.date.orEmpty()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            val tone = when (r.status) {
                                "APPROUVEE", "RESOLUE" -> StatusTone.SUCCESS
                                "REJETEE", "FERMEE" -> StatusTone.ERROR
                                "EN_ATTENTE", "NOUVELLE" -> StatusTone.WARNING
                                else -> StatusTone.INFO
                            }
                            BssStatusBadge(r.status, tone)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { viewModel.verify(r.id, VerificationRequeteResultat.CONFORME, null) }) {
                                    Text(stringResource(R.string.action_verify_conform))
                                }
                                TextButton(onClick = { viewModel.decide(r.id, DecisionRequeteDecision.APPROUVEE, null) }) {
                                    Text(stringResource(R.string.action_approve))
                                }
                                TextButton(onClick = { pendingDecision = r.id to DecisionRequeteDecision.INFORMATIONS_COMPLEMENTAIRES_REQUISES }) {
                                    Text(stringResource(R.string.action_request_info))
                                }
                                TextButton(onClick = { pendingDecision = r.id to DecisionRequeteDecision.REJETEE }) {
                                    Text(stringResource(R.string.action_reject))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
