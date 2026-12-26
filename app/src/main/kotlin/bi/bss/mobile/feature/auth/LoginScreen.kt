package bi.bss.mobile.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import bi.bss.mobile.R
import bi.bss.mobile.core.designsystem.BssPrimaryButton
import bi.bss.mobile.feature.landing.LanguageSelector

@Composable
fun LoginScreen(
    state: LoginUiState,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLogin: () -> Unit,
    onRegisterClick: () -> Unit = {}
) {
    var passwordVisible by remember { mutableStateOf(false) }

    val errorText = when (state.errorCode) {
        "EMAIL_REQUIRED" -> stringResource(R.string.login_email_required)
        "EMAIL_INVALID" -> stringResource(R.string.login_email_invalid)
        "PASSWORD_REQUIRED" -> stringResource(R.string.login_password_required)
        "401" -> stringResource(R.string.login_error_invalid)
        "403", "FORBIDDEN" -> stringResource(R.string.error_forbidden)
        "TIMEOUT" -> stringResource(R.string.login_timeout)
        "NETWORK" -> stringResource(R.string.login_no_internet)
        else -> state.errorMessage
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            LanguageSelector(selected = selectedLanguage, onSelect = onLanguageSelected)
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChanged,
            label = { Text(stringResource(R.string.login_email)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = state.errorCode == "EMAIL_REQUIRED" || state.errorCode == "EMAIL_INVALID",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = state.motDePasse,
            onValueChange = onPasswordChanged,
            label = { Text(stringResource(R.string.login_password)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = state.errorCode == "PASSWORD_REQUIRED",
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = stringResource(
                            if (passwordVisible) R.string.login_hide_password else R.string.login_show_password
                        )
                    )
                }
            }
        )
        if (errorText != null) {
            Spacer(Modifier.height(12.dp))
            Text(errorText, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth())
        }
        if (state.isSlowNetworkWarning) {
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.login_slow_network),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(20.dp))
        BssPrimaryButton(
            text = stringResource(R.string.action_login),
            onClick = onLogin,
            enabled = !state.isLoading,
            loading = state.isLoading
        )
        Spacer(Modifier.height(8.dp))
        androidx.compose.material3.TextButton(onClick = onRegisterClick, enabled = !state.isLoading) {
            Text(stringResource(R.string.action_create_account))
        }
    }
}

