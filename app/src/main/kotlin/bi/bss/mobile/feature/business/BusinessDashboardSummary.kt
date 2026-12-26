package bi.bss.mobile.feature.business

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import bi.bss.mobile.core.common.UserSession
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.StatusTone

@Composable
fun BusinessDashboardSummary(session: UserSession?, modifier: Modifier = Modifier) {
    Card(modifier.padding(horizontal = 16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Espace entreprise", style = MaterialTheme.typography.titleMedium)
            Text("Compte: ${session?.displayName ?: "-"}")
            BssStatusBadge("Vérification: à confirmer (API)", StatusTone.WARNING)
            Text("Modules: profil pro, catalogue, abonnements/paiements (backend), opportunités, demandes clients, localisation.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
