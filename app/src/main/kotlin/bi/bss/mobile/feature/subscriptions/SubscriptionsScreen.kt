package bi.bss.mobile.feature.subscriptions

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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import bi.bss.mobile.R
import bi.bss.mobile.core.designsystem.BssPrimaryButton
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.BssTextField
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.designsystem.StatusTone

@Composable
fun SubscriptionsScreen(
    modifier: Modifier = Modifier,
    viewModel: SubscriptionsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var phone by remember { mutableStateOf("") }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.nav_subscriptions), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.subscriptions_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = viewModel::clearError) { Text(stringResource(R.string.action_confirm)) }
        }
        BssTextField(phone, { phone = it }, stringResource(R.string.subscription_phone))
        state.payment?.let { payment ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.subscription_payment_title), style = MaterialTheme.typography.titleSmall)
                    payment.reference?.let { Text("${stringResource(R.string.reference_label)}: $it") }
                    payment.provider?.let { Text("${stringResource(R.string.subscription_provider)}: $it") }
                    payment.ussdCode?.let { Text("USSD: $it") }
                    BssStatusBadge(state.status ?: "PENDING", statusTone(state.status))
                }
            }
        }
        BssUiState(state = state.plans, onRetry = viewModel::load) { plans ->
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(plans, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(p.name, style = MaterialTheme.typography.titleMedium)
                            Text(p.priceLabel, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                            Text(p.quotaLabel, style = MaterialTheme.typography.bodySmall)
                            p.description?.takeIf { it.isNotBlank() }?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            BssPrimaryButton(
                                text = stringResource(R.string.action_choose_plan),
                                loading = state.busy,
                                onClick = { viewModel.startPayment(p, phone.takeIf { it.isNotBlank() }) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun statusTone(status: String?): StatusTone = when (status?.uppercase()) {
    "SUCCESS" -> StatusTone.SUCCESS
    "FAILED", "REFUNDED", "CANCELLED", "ANNULE" -> StatusTone.ERROR
    else -> StatusTone.WARNING
}
