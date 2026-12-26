package bi.bss.mobile.feature.tenders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import bi.bss.mobile.R
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.designsystem.StatusTone

@Composable
fun TendersScreen(
    modifier: Modifier = Modifier,
    viewModel: TendersViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Appels d'offres publics", style = MaterialTheme.typography.headlineSmall)
        BssUiState(state = state, onRetry = viewModel::load) { items ->
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items, key = { it.id }) { t ->
                    Card {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BssStatusBadge("OFFICIEL", StatusTone.SUCCESS)
                            Text(t.title, style = MaterialTheme.typography.titleSmall)
                            Text(t.institution, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            val tone = when (t.status) {
                                "PUBLIE", "PUBLISHED" -> StatusTone.INFO
                                "BROUILLON", "DRAFT" -> StatusTone.WARNING
                                "EXPIRE", "EXPIRED", "ARCHIVE", "ARCHIVED" -> StatusTone.NEUTRAL
                                else -> StatusTone.NEUTRAL
                            }
                            BssStatusBadge(t.status, tone)
                            t.deadline?.let { Text("Date limite: $it", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }
        }
    }
}
