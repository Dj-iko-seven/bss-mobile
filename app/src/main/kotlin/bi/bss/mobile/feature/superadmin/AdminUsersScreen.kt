package bi.bss.mobile.feature.superadmin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.R
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.StatutCompteRequete
import bi.bss.mobile.core.network.model.StatutCompteRequeteStatut
import bi.bss.mobile.core.network.safeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUsersState(
    val users: List<bi.bss.mobile.core.network.model.UtilisateurReponse> = emptyList(),
    val error: String? = null,
    val loading: Boolean = true
)

@HiltViewModel
class AdminUsersViewModel @Inject constructor(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : ViewModel() {
    private val mutableState = MutableStateFlow(AdminUsersState())
    val state = mutableState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(loading = true, error = null)
            when (val result = safeApiCall(errors, { api.authentificationEtSCurit.lister10() }) { it }) {
                is AppResult.Success -> mutableState.value = AdminUsersState(result.data, loading = false)
                is AppResult.Error -> mutableState.value = AdminUsersState(error = result.error.message, loading = false)
                AppResult.Loading -> Unit
            }
        }
    }

    fun setStatus(id: Long, status: StatutCompteRequeteStatut) {
        viewModelScope.launch {
            when (val result = safeApiCall(errors, {
                api.authentificationEtSCurit.changerStatut(id, StatutCompteRequete(status))
            }) { it }) {
                is AppResult.Success -> refresh()
                is AppResult.Error -> mutableState.value = mutableState.value.copy(error = result.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            when (val result = safeApiCall(errors, { api.authentificationEtSCurit.supprimer5(id) }) { it }) {
                is AppResult.Success -> refresh()
                is AppResult.Error -> mutableState.value = mutableState.value.copy(error = result.error.message)
                AppResult.Loading -> Unit
            }
        }
    }
}

@Composable
fun AdminUsersScreen(modifier: Modifier = Modifier, viewModel: AdminUsersViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.nav_users), style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = viewModel::refresh) { Text(stringResource(R.string.action_retry)) }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.loading) Text(stringResource(R.string.loading))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.users, key = { it.id ?: it.email.orEmpty() }) { user ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(user.email ?: user.telephone ?: stringResource(R.string.nav_users), style = MaterialTheme.typography.titleSmall)
                        Text(user.roles.orEmpty().joinToString() + " · " + (user.statutCompte?.name ?: ""), style = MaterialTheme.typography.bodySmall)
                        val id = user.id
                        if (id != null) {
                            val suspended = user.statutCompte?.name == "SUSPENDU"
                            Row {
                                TextButton(onClick = {
                                    viewModel.setStatus(id, if (suspended) StatutCompteRequeteStatut.ACTIF else StatutCompteRequeteStatut.SUSPENDU)
                                }) { Text(if (suspended) "Réactiver" else "Suspendre") }
                                TextButton(onClick = { viewModel.delete(id) }) { Text(stringResource(R.string.action_delete)) }
                            }
                        }
                    }
                }
            }
        }
    }
}
