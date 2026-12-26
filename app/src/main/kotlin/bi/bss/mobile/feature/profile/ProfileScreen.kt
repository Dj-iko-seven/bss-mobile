package bi.bss.mobile.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import bi.bss.mobile.core.common.UserSession
import bi.bss.mobile.core.designsystem.BssSecondaryButton
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.StatusTone

@Composable
fun ProfileScreen(
    session: UserSession?,
    onChangeLanguage: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val langs = listOf("fr" to R.string.lang_fr, "rn" to R.string.lang_rn, "en" to R.string.lang_en, "sw" to R.string.lang_sw)
    Column(modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.headlineSmall)
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(session?.displayName ?: "-", style = MaterialTheme.typography.titleMedium)
                Text("Rôle: ${session?.role?.name ?: "-"}")
                BssStatusBadge(session?.status?.name ?: "UNKNOWN", StatusTone.INFO)
                Text("ID: ${session?.userId ?: "-"}", style = MaterialTheme.typography.bodySmall)
            }
        }
        Text(stringResource(R.string.profile_language), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            langs.take(2).forEach { (tag, label) -> FilterChip(selected = session?.language == tag, onClick = { onChangeLanguage(tag) }, label = { Text(stringResource(label)) }) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            langs.drop(2).forEach { (tag, label) -> FilterChip(selected = session?.language == tag, onClick = { onChangeLanguage(tag) }, label = { Text(stringResource(label)) }) }
        }
        Spacer(Modifier.height(8.dp))
        BssSecondaryButton(text = stringResource(R.string.action_logout), onClick = onLogout)
        Text("Changement de mot de passe / désactivation / préférences notifications : à brancher sur Swagger/API.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}