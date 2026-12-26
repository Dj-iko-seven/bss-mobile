package bi.bss.mobile.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import bi.bss.mobile.R
import bi.bss.mobile.core.common.UiState

@Composable
fun <T> BssUiState(
    state: UiState<T>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    emptyMessage: String = stringResource(R.string.empty_generic),
    success: @Composable (T) -> Unit
) {
    when (state) {
        UiState.Loading -> {
            Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.loading))
            }
        }
        is UiState.Error -> {
            BssErrorState(
                message = state.message ?: stringResource(R.string.error_generic),
                retryLabel = stringResource(R.string.action_retry),
                onRetry = onRetry,
                modifier = modifier
            )
        }
        UiState.Empty -> {
            Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emptyMessage, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                BssSecondaryButton(text = stringResource(R.string.action_retry), onClick = onRetry)
            }
        }
        is UiState.Success -> success(state.data)
    }
}
