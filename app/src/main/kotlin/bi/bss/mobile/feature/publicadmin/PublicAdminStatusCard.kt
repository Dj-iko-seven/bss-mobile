package bi.bss.mobile.feature.publicadmin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import bi.bss.mobile.core.common.AccountStatus
import bi.bss.mobile.core.common.UserSession
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.StatusTone

@Composable
fun PublicAdminStatusCard(session: UserSession?, modifier: Modifier = Modifier) {
    val status = session?.status ?: AccountStatus.PENDING
    val tone = when (status) {
        AccountStatus.ACTIVE, AccountStatus.APPROVED -> StatusTone.SUCCESS
        AccountStatus.REJECTED, AccountStatus.SUSPENDED, AccountStatus.DEACTIVATED, AccountStatus.DELETED -> StatusTone.ERROR
        AccountStatus.UNDER_REVIEW, AccountStatus.ADDITIONAL_INFORMATION_REQUIRED, AccountStatus.PENDING, AccountStatus.UNKNOWN -> StatusTone.WARNING
    }
    Card(modifier.padding(horizontal = 16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Espace agent institutionnel", style = MaterialTheme.typography.titleMedium)
            BssStatusBadge("Statut: ${status.name}", tone)
            Text("Accès limité au périmètre de l'institution et uniquement après approbation backend.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
