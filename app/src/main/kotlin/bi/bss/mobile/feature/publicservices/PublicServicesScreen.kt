package bi.bss.mobile.feature.publicservices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import bi.bss.mobile.R
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.designsystem.StatusTone

@Composable
fun PublicServicesScreen(
    modifier: Modifier = Modifier,
    viewModel: PublicServicesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }

    Column(modifier.fillMaxSize()) {
        Text(stringResource(R.string.nav_services), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it; viewModel.load(it) },
            label = { Text(stringResource(R.string.action_search)) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            singleLine = true
        )
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.nav_services)) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.tab_informations)) })
        }
        if (tab == 0) {
            state.selectedService?.let { service ->
                Card(Modifier.fillMaxWidth().padding(16.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(service.name, style = MaterialTheme.typography.titleMedium)
                        Text(service.institution, style = MaterialTheme.typography.bodySmall)
                        service.description?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 4) }
                        service.conditions?.let { Text("${stringResource(R.string.field_conditions)}: $it", style = MaterialTheme.typography.bodySmall) }
                        service.cost?.let { Text("${stringResource(R.string.field_price)}: $it", style = MaterialTheme.typography.bodySmall) }
                        service.officialLink?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
                        Text(stringResource(R.string.tab_procedures), style = MaterialTheme.typography.titleSmall)
                        BssUiState(state = state.procedures, onRetry = { viewModel.openService(service) }) { procedures ->
                            procedures.forEach { p ->
                                Column(Modifier.padding(vertical = 4.dp)) {
                                    Text(p.title, style = MaterialTheme.typography.bodyMedium)
                                    p.description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                                    p.delay?.let { Text("$it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                }
                            }
                        }
                        TextButton(onClick = viewModel::closeService) { Text(stringResource(R.string.action_close)) }
                    }
                }
            }
            BssUiState(state = state.services, onRetry = { viewModel.load(query) }, modifier = Modifier.padding(16.dp)) { items ->
                LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(items, key = { it.id }) { s ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(s.name, style = MaterialTheme.typography.titleSmall)
                                Text(s.institution, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                s.category?.let { Text(it, style = MaterialTheme.typography.labelSmall) }
                                s.description?.takeIf { it.isNotBlank() }?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                }
                                val tone = when (s.status) {
                                    "PUBLIE" -> StatusTone.SUCCESS
                                    "BROUILLON" -> StatusTone.WARNING
                                    "SUSPENDU" -> StatusTone.ERROR
                                    else -> StatusTone.NEUTRAL
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    BssStatusBadge(s.status, tone)
                                    TextButton(onClick = { viewModel.openService(s) }) { Text(stringResource(R.string.action_details)) }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.informations, key = { it.id }) { info ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(info.title ?: "-", style = MaterialTheme.typography.titleSmall)
                            info.content?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 5) }
                            info.date?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                }
            }
        }
    }
}
