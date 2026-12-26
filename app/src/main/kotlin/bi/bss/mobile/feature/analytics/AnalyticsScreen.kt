package bi.bss.mobile.feature.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.StatusTone

private data class Kpi(val label: String, val value: String)

@Composable
fun AnalyticsScreen(modifier: Modifier = Modifier) {
    val kpis = listOf(
        Kpi("Utilisateurs", "—"),
        Kpi("Demandes PUBLIC_ADMIN en attente", "—"),
        Kpi("Entreprises vérifiées", "—"),
        Kpi("Abonnements actifs", "—")
    )
    LazyColumn(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Indicateurs (BI)", style = MaterialTheme.typography.headlineSmall)
            Text("Données de démonstration. Les indicateurs réels seront lus via Swagger/API (agrégats backend).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(kpis) { k ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(k.label, style = MaterialTheme.typography.bodyMedium)
                    Text(k.value, style = MaterialTheme.typography.headlineMedium)
                    BssStatusBadge("À connecter", StatusTone.INFO)
                }
            }
        }
    }
}
