package bi.bss.mobile.feature.market

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import bi.bss.mobile.R
import bi.bss.mobile.core.common.UserRole
import bi.bss.mobile.core.common.UserSession
import bi.bss.mobile.core.designsystem.BssPicker
import bi.bss.mobile.core.designsystem.BssPrimaryButton
import bi.bss.mobile.core.designsystem.BssSecondaryButton
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.BssTextField
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.designsystem.StatusTone

@Composable
fun MarketScreen(
    session: UserSession? = null,
    modifier: Modifier = Modifier,
    viewModel: MarketViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    var reportProductId by remember { mutableStateOf<Long?>(null) }
    var motif by remember { mutableStateOf("") }
    var reportDesc by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("BIF") }
    var categoryId by remember { mutableStateOf<Long?>(null) }
    var location by remember { mutableStateOf("") }

    val isBusiness = session?.role == UserRole.BUSINESS
    val categoryOptions = state.categories.map { it.id to it.name }

    reportProductId?.let { pid ->
        AlertDialog(
            onDismissRequest = { reportProductId = null },
            title = { Text(stringResource(R.string.action_report)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BssTextField(motif, { motif = it }, stringResource(R.string.field_motif))
                    BssTextField(reportDesc, { reportDesc = it }, stringResource(R.string.field_description), singleLine = false)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.reportProduct(pid, motif, reportDesc.takeIf { it.isNotBlank() })
                    reportProductId = null; motif = ""; reportDesc = ""
                }) { Text(stringResource(R.string.action_submit)) }
            },
            dismissButton = { TextButton(onClick = { reportProductId = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text(stringResource(R.string.action_new_product)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BssTextField(name, { name = it }, stringResource(R.string.field_official_name))
                    BssTextField(description, { description = it }, stringResource(R.string.field_description), singleLine = false)
                    BssTextField(price, { price = it }, stringResource(R.string.field_price))
                    BssTextField(currency, { currency = it }, stringResource(R.string.field_currency))
                    BssTextField(quantity, { quantity = it }, stringResource(R.string.field_quantity))
                    if (categoryOptions.isNotEmpty()) {
                        BssPicker(stringResource(R.string.field_category), categoryOptions, categoryId) { categoryId = it }
                    }
                    BssTextField(location, { location = it }, stringResource(R.string.field_address))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    price.toDoubleOrNull()?.let { p ->
                        viewModel.createProduct(
                            name, description.takeIf { it.isNotBlank() }, p,
                            currency.takeIf { it.isNotBlank() }, quantity.toIntOrNull(),
                            categoryId, location.takeIf { it.isNotBlank() }
                        )
                        showCreate = false; name = ""; description = ""; price = ""; quantity = ""; location = ""
                    }
                }) { Text(stringResource(R.string.action_submit)) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    Column(modifier.fillMaxSize()) {
        Text(stringResource(R.string.nav_market), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
        Text(stringResource(R.string.market_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp))
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 16.dp)); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp)); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        val tabs = if (isBusiness) listOf(R.string.tab_explore, R.string.tab_my_products) else listOf(R.string.tab_explore)
        PrimaryTabRow(selectedTabIndex = tab) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = tab == idx, onClick = { tab = idx }, text = { Text(stringResource(label)) })
            }
        }
        if (isBusiness && tab == 1) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                BssPrimaryButton(text = stringResource(R.string.action_new_product), onClick = { showCreate = true })
            }
        }
        val uiState = if (isBusiness && tab == 1) state.mine else state.published
        BssUiState(state = uiState, onRetry = { if (isBusiness && tab == 1) viewModel.loadMine() else viewModel.loadPublished() }, modifier = Modifier.padding(16.dp)) { items ->
            LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(p.name, style = MaterialTheme.typography.titleSmall)
                            Text(p.seller, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (p.priceLabel.isNotBlank()) Text(p.priceLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            p.description?.takeIf { it.isNotBlank() }?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                            }
                            val tone = when (p.status) {
                                "PUBLIE" -> StatusTone.SUCCESS
                                "BROUILLON" -> StatusTone.WARNING
                                "MASQUE", "SUPPRIME" -> StatusTone.ERROR
                                else -> StatusTone.NEUTRAL
                            }
                            BssStatusBadge(p.status, tone)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { viewModel.toggleFavorite(p.id) }) {
                                    Text(stringResource(if (state.favorites.contains(p.id)) R.string.market_remove_favorite else R.string.market_add_favorite))
                                }
                                TextButton(onClick = { reportProductId = p.id }) { Text(stringResource(R.string.action_report)) }
                                if (isBusiness && tab == 1) {
                                    if (p.status == "BROUILLON") {
                                        TextButton(onClick = { viewModel.publishProduct(p.id) }) { Text(stringResource(R.string.action_publish)) }
                                    }
                                    TextButton(onClick = { viewModel.deleteProduct(p.id) }) { Text(stringResource(R.string.action_delete)) }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (isBusiness && tab == 1) {
            BssSecondaryButton(text = stringResource(R.string.action_retry), onClick = viewModel::loadMine, modifier = Modifier.padding(16.dp))
        }
    }
}
