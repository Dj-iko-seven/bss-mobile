package bi.bss.mobile.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import bi.bss.mobile.R
import bi.bss.mobile.core.common.AccountStatus
import bi.bss.mobile.core.common.UserRole
import bi.bss.mobile.core.common.UserSession
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.StatusTone

data class DashboardAction(val titleRes: Int, val subtitle: String, val routeKey: String)

fun dashboardActionsFor(role: UserRole?): List<DashboardAction> = when (role) {
    UserRole.CITIZEN -> listOf(
        DashboardAction(R.string.nav_services, "Consulter les services publics", "services"),
        DashboardAction(R.string.nav_opportunities, "Toutes / Pour moi", "opportunities"),
        DashboardAction(R.string.nav_market, "Consulter le marché", "market"),
        DashboardAction(R.string.landing_map, "Carte et repli liste", "map"),
        DashboardAction(R.string.support_title, "Questions / réclamations / signalements", "support"),
        DashboardAction(R.string.nav_notifications, "Alertes et messages", "notifications"),
    )
    UserRole.BUSINESS -> listOf(
        DashboardAction(R.string.nav_catalog, "Produits et services", "market"),
        DashboardAction(R.string.nav_subscriptions, "Plans, paiements, statut backend", "subscriptions"),
        DashboardAction(R.string.nav_opportunities, "Opportunités et appels d'offres", "opportunities"),
        DashboardAction(R.string.nav_requests, "Demandes clients / support", "support"),
        DashboardAction(R.string.landing_map, "Localisation", "map"),
        DashboardAction(R.string.nav_notifications, "Notifications", "notifications"),
    )
    UserRole.PUBLIC_ADMIN -> listOf(
        DashboardAction(R.string.nav_services, "Services de l'institution", "services"),
        DashboardAction(R.string.nav_opportunities, "Appels d'offres publics", "tenders"),
        DashboardAction(R.string.nav_notifications, "Notifications", "notifications"),
        DashboardAction(R.string.support_title, "Assistance citoyens", "support"),
    )
    UserRole.SUPER_ADMIN -> listOf(
        DashboardAction(R.string.nav_validations, "Demandes PUBLIC_ADMIN", "validations"),
        DashboardAction(R.string.nav_users, "Utilisateurs (à brancher API)", "users"),
        DashboardAction(R.string.nav_notifications, "Notifications", "notifications"),
        DashboardAction(R.string.nav_subscriptions, "Paiements / abonnements (vue)", "subscriptions"),
    )
    null -> emptyList()
}

@Composable
fun DashboardScreen(
    session: UserSession?,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val role = session?.role
    val roleLabel = when (role) {
        UserRole.CITIZEN -> stringResource(R.string.role_citizen)
        UserRole.BUSINESS -> stringResource(R.string.role_business)
        UserRole.PUBLIC_ADMIN -> stringResource(R.string.role_public_admin)
        UserRole.SUPER_ADMIN -> "Super Admin"
        null -> "-"
    }
    val actions = dashboardActionsFor(role)
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(stringResource(R.string.home_welcome), style = MaterialTheme.typography.headlineSmall)
            Text("${session?.displayName ?: "-"} — $roleLabel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (role == UserRole.PUBLIC_ADMIN && session?.status != AccountStatus.ACTIVE) {
                Text("Accès limité: compte PUBLIC_ADMIN en attente d'approbation.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Text("Données de démonstration. Les appels réels seront branchés au Swagger/OpenAPI.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(actions) { action ->
            Card(Modifier.fillMaxWidth().clickable { onOpen(action.routeKey) }) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(action.titleRes), style = MaterialTheme.typography.titleMedium)
                    Text(action.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    BssStatusBadge(stringResource(R.string.status_active), StatusTone.SUCCESS)
                }
            }
        }
    }
}
