package bi.bss.mobile.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import bi.bss.mobile.core.common.DemoData
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.StatusTone

@Composable
fun SimpleListScreen(
    title: String,
    items: List<String>,
    statusLabel: String? = null,
    statusTone: StatusTone = StatusTone.INFO,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.coming_not_enabled), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
        }
        items(items) { item ->
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item, style = MaterialTheme.typography.titleSmall)
                    if (statusLabel != null) BssStatusBadge(statusLabel, statusTone)
                }
            }
        }
    }
}

@Composable
fun RoleHomeContent(roleLabel: String) {
    SimpleListScreen(title = roleLabel, items = DemoData.notifications, statusLabel = stringResource(R.string.status_active), statusTone = StatusTone.SUCCESS)
}
