package bi.bss.mobile.feature.citizen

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

@Composable
fun CitizenProfileSummary(session: UserSession?, modifier: Modifier = Modifier) {
    Card(modifier.padding(horizontal = 16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Espace citoyen", style = MaterialTheme.typography.titleMedium)
            Text("Nom: ${session?.displayName ?: "-"}")
            Text("Langue: ${session?.language ?: "fr"}")
            Text("Fonctions: services publics, opportunités, marché, carte, support, notifications (à brancher Swagger/API).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
