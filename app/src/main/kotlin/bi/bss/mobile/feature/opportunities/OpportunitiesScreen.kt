package bi.bss.mobile.feature.opportunities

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
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import bi.bss.mobile.core.network.model.CompetenceRequeteNiveau

@Composable
fun OpportunitiesScreen(
    modifier: Modifier = Modifier,
    viewModel: OpportunitiesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    var applyId by remember { mutableStateOf<Long?>(null) }
    var applyMessage by remember { mutableStateOf("") }
    var skillLabel by remember { mutableStateOf("") }
    var skillLevel by remember { mutableStateOf(CompetenceRequeteNiveau.INTERMEDIAIRE) }

    applyId?.let { id ->
        AlertDialog(
            onDismissRequest = { applyId = null },
            title = { Text(stringResource(R.string.action_apply)) },
            text = {
                BssTextField(applyMessage, { applyMessage = it }, stringResource(R.string.field_description), singleLine = false)
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.apply(id, applyMessage.takeIf { it.isNotBlank() })
                    applyId = null; applyMessage = ""
                }) { Text(stringResource(R.string.action_submit)) }
            },
            dismissButton = { TextButton(onClick = { applyId = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    Column(modifier.fillMaxSize()) {
        Text(stringResource(R.string.nav_opportunities), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 16.dp)); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp)); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        val tabs = listOf(R.string.tab_all, R.string.tab_for_me, R.string.tab_skills, R.string.account_requests_section)
        PrimaryTabRow(selectedTabIndex = tab) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = tab == idx, onClick = { tab = idx }, text = { Text(stringResource(label)) })
            }
        }
        when (tab) {
            0 -> BssUiState(state = state.all, onRetry = viewModel::loadAll, modifier = Modifier.padding(16.dp)) { list ->
                OpportunityList(list, onApply = { applyId = it }, showScores = false)
            }
            1 -> {
                Text(stringResource(R.string.label_score_indicative), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                BssUiState(state = state.forMe, onRetry = viewModel::loadForMe, modifier = Modifier.padding(16.dp)) { list ->
                    OpportunityList(list, onApply = { applyId = it }, showScores = true)
                }
            }
            2 -> {
                Text(stringResource(R.string.skills_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.skills_add_title), style = MaterialTheme.typography.titleSmall)
                                BssTextField(skillLabel, { skillLabel = it }, stringResource(R.string.field_skill_label))
                                val levels = CompetenceRequeteNiveau.entries.map { (it.ordinal + 1L) to it.name }
                                BssPicker(stringResource(R.string.field_skill_level), levels, skillLevel.ordinal + 1L) {
                                    skillLevel = CompetenceRequeteNiveau.entries[(it - 1).toInt().coerceIn(0, 3)]
                                }
                                BssPrimaryButton(
                                    text = stringResource(R.string.action_submit),
                                    loading = state.busy,
                                    onClick = { viewModel.addSkill(skillLabel, skillLevel); skillLabel = "" }
                                )
                            }
                        }
                    }
                    items(state.skills, key = { it.id }) { s ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(s.label ?: "-", style = MaterialTheme.typography.bodyMedium)
                                    s.level?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                }
                                TextButton(onClick = { viewModel.deleteSkill(s.id) }) { Text(stringResource(R.string.action_delete)) }
                            }
                        }
                    }
                    if (state.specialties.isNotEmpty()) {
                        item { Text(stringResource(R.string.tab_specialties), style = MaterialTheme.typography.titleSmall) }
                        items(state.specialties, key = { "available-${it.id}" }) { sp ->
                            val added = state.mySpecialties.any { it.specialtyId == sp.id }
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(sp.label ?: "Spécialité #${sp.id}", style = MaterialTheme.typography.bodySmall)
                                    if (!added) TextButton(onClick = { viewModel.addSpecialty(sp.id) }) { Text(stringResource(R.string.action_add)) }
                                }
                            }
                        }
                        item { Text(stringResource(R.string.profile_title) + " · " + stringResource(R.string.tab_specialties), style = MaterialTheme.typography.titleSmall) }
                        items(state.mySpecialties, key = { "mine-${it.id}" }) { sp ->
                            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(sp.label.orEmpty(), style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = { viewModel.deleteSpecialty(sp.id) }) { Text(stringResource(R.string.action_delete)) }
                            }
                        }
                    }
                }
            }
            3 -> {
                LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.applications, key = { it.id }) { application ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(application.title ?: "-", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                BssStatusBadge(application.status ?: "INCONNU", StatusTone.INFO)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpportunityList(
    list: List<OpportunityItem>,
    onApply: (Long) -> Unit,
    showScores: Boolean
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(list, key = { "${showScores}-${it.id}" }) { o ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BssStatusBadge(stringResource(if (o.official) R.string.badge_official else R.string.badge_private), if (o.official) StatusTone.SUCCESS else StatusTone.NEUTRAL)
                        BssStatusBadge(o.status, StatusTone.INFO)
                    }
                    Text(o.title, style = MaterialTheme.typography.titleSmall)
                    o.organization?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    o.description?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 3) }
                    o.deadline?.let { Text("${stringResource(R.string.field_deadline)}: $it", style = MaterialTheme.typography.labelSmall) }
                    if (showScores) {
                        o.score?.let { Text("${stringResource(R.string.label_score_indicative)} ${(it * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary) }
                        o.reason?.let { Text(stringResource(R.string.label_recommended_reason) + " " + it, style = MaterialTheme.typography.bodySmall) }
                    }
                    TextButton(onClick = { onApply(o.id) }) { Text(stringResource(R.string.action_apply)) }
                }
            }
        }
    }
}
