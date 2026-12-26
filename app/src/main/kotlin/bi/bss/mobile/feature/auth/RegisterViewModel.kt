package bi.bss.mobile.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.CollineReponse
import bi.bss.mobile.core.network.model.CommuneReponse
import bi.bss.mobile.core.network.model.InstitutionReponse
import bi.bss.mobile.core.network.model.ProvinceReponse
import bi.bss.mobile.core.network.model.DocumentDemandeRequete
import bi.bss.mobile.core.network.model.TypeDocumentReponse
import bi.bss.mobile.core.network.model.ZoneReponse
import bi.bss.mobile.core.network.safeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

data class RegisterReferenceState(
    val institutions: List<InstitutionReponse> = emptyList(),
    val provinces: List<ProvinceReponse> = emptyList(),
    val communes: List<CommuneReponse> = emptyList(),
    val zones: List<ZoneReponse> = emptyList(),
    val collines: List<CollineReponse> = emptyList(),
    val documentTypes: List<TypeDocumentReponse> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val documentMessage: String? = null
)

/** Référentiels publics nécessaires aux formulaires d'inscription (bss-openapi.json). */
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : ViewModel() {
    private val _ref = MutableStateFlow(RegisterReferenceState())
    val ref: StateFlow<RegisterReferenceState> = _ref.asStateFlow()

    init {
        loadInstitutions()
        loadProvinces()
        loadDocumentTypes()
    }

    fun loadInstitutions() {
        viewModelScope.launch {
            _ref.value = _ref.value.copy(loading = true)
            when (val res = safeApiCall(errors, { api.institutions.listerPubliques() }) { it }) {
                is AppResult.Success -> _ref.value = _ref.value.copy(institutions = res.data, loading = false, error = null)
                is AppResult.Error -> _ref.value = _ref.value.copy(loading = false, error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadProvinces() {
        viewModelScope.launch {
            when (val res = safeApiCall(errors, { api.geographie.provinces() }) { it }) {
                is AppResult.Success -> _ref.value = _ref.value.copy(provinces = res.data, error = null)
                is AppResult.Error -> _ref.value = _ref.value.copy(error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadCommunes(provinceId: Long) {
        viewModelScope.launch {
            _ref.value = _ref.value.copy(communes = emptyList(), zones = emptyList(), collines = emptyList())
            when (val res = safeApiCall(errors, { api.geographie.communes(provinceId) }) { it }) {
                is AppResult.Success -> _ref.value = _ref.value.copy(communes = res.data, error = null)
                is AppResult.Error -> _ref.value = _ref.value.copy(error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadZones(communeId: Long) {
        viewModelScope.launch {
            _ref.value = _ref.value.copy(zones = emptyList(), collines = emptyList())
            when (val res = safeApiCall(errors, { api.geographie.zones(communeId) }) { it }) {
                is AppResult.Success -> _ref.value = _ref.value.copy(zones = res.data, error = null)
                is AppResult.Error -> _ref.value = _ref.value.copy(error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadCollines(zoneId: Long) {
        viewModelScope.launch {
            _ref.value = _ref.value.copy(collines = emptyList())
            when (val res = safeApiCall(errors, { api.geographie.collines(zoneId) }) { it }) {
                is AppResult.Success -> _ref.value = _ref.value.copy(collines = res.data, error = null)
                is AppResult.Error -> _ref.value = _ref.value.copy(error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun attachPublicAdminDocument(demandeId: Long, typeDocumentId: Long, fileName: String, mimeType: String, bytes: ByteArray, typeJustificatif: String) {
        viewModelScope.launch {
            if (bytes.isEmpty() || bytes.size > 15 * 1024 * 1024) {
                _ref.value = _ref.value.copy(documentMessage = "Le fichier est vide ou dépasse la limite locale de 15 Mo.")
                return@launch
            }
            if (mimeType !in setOf("application/pdf", "image/jpeg", "image/png")) {
                _ref.value = _ref.value.copy(documentMessage = "Format accepté : PDF, JPEG ou PNG.")
                return@launch
            }
            val uploaded = safeApiCall(errors, {
                val part = MultipartBody.Part.createFormData(
                    "fichier", fileName, bytes.toRequestBody(mimeType.toMediaType())
                )
                api.documents.deposer(typeDocumentId, fileName, part)
            }) { it }
            if (uploaded !is AppResult.Success) {
                _ref.value = _ref.value.copy(documentMessage = (uploaded as? AppResult.Error)?.error?.message ?: "Échec du dépôt.")
                return@launch
            }
            val documentId = uploaded.data.id
            if (documentId == null) {
                _ref.value = _ref.value.copy(documentMessage = "Le serveur n'a pas renvoyé l'identifiant du document.")
                return@launch
            }
            when (val attached = safeApiCall(errors, {
                api.agentsPublics.ajouterDocument1(demandeId, DocumentDemandeRequete(documentId, typeJustificatif))
            }) { it }) {
                is AppResult.Success -> _ref.value = _ref.value.copy(documentMessage = "Justificatif transmis de manière privée.")
                is AppResult.Error -> _ref.value = _ref.value.copy(documentMessage = attached.error.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearDocumentMessage() { _ref.value = _ref.value.copy(documentMessage = null) }

    fun loadDocumentTypes() {
        viewModelScope.launch {
            when (val res = safeApiCall(errors, { api.documents.listerTypes() }) { it }) {
                is AppResult.Success -> _ref.value = _ref.value.copy(documentTypes = res.data, error = null)
                is AppResult.Error -> _ref.value = _ref.value.copy(error = res.error.message)
                AppResult.Loading -> Unit
            }
        }
    }
}
