package bi.bss.mobile.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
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
import bi.bss.mobile.core.designsystem.BssSecondaryButton

@Composable
fun HomeScreen(
    session: UserSession?,
    onChangeLanguage: (String) -> Unit,
    onLogout: () -> Unit
) {
    val langs = listOf("fr" to R.string.lang_fr, "rn" to R.string.lang_rn, "en" to R.string.lang_en, "sw" to R.string.lang_sw)
    val roleLabel = when (session?.role) {
        UserRole.CITIZEN -> stringResource(R.string.role_citizen)
        UserRole.BUSINESS -> stringResource(R.string.role_business)
        UserRole.PUBLIC_ADMIN -> stringResource(R.string.role_public_admin)
        UserRole.SUPER_ADMIN -> "Super Admin"
        null -> "-"
    }

    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())) {
        Text(stringResource(R.string.home_welcome), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(session?.displayName ?: "-", style = MaterialTheme.typography.titleMedium)
        Text(roleLabel, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.titleMedium)
                Text("${stringResource(R.string.status_label)}: ${session?.status?.name ?: AccountStatus.UNKNOWN.name}")
                Text("ID: ${session?.userId ?: "-"}")
            }
        }

        Spacer(Modifier.height(16.dp))
        if (session?.role == UserRole.PUBLIC_ADMIN && session.status != AccountStatus.ACTIVE) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.register_pending_title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.register_pending_message), style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        Text(stringResource(R.string.profile_language), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            langs.take(2).forEach { (tag, label) ->
                FilterChip(selected = session?.language == tag, onClick = { onChangeLanguage(tag) }, label = { Text(stringResource(label)) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            langs.drop(2).forEach { (tag, label) ->
                FilterChip(selected = session?.language == tag, onClick = { onChangeLanguage(tag) }, label = { Text(stringResource(label)) })
            }
        }

        Spacer(Modifier.height(20.dp))
        BssSecondaryButton(text = stringResource(R.string.action_logout), onClick = onLogout)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.coming_not_enabled), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
