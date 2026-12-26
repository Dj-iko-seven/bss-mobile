package bi.bss.mobile.feature.map

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.safeApiCall

data class MapPlace(
    val id: Long,
    val name: String,
    val type: String = "Localisation",
    val provinceId: Long? = null,
    val communeId: Long? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class MapOption(val id: Long, val name: String)

interface MapRepository {
    suspend fun localisations(communeId: Long? = null): AppResult<List<MapPlace>>
    suspend fun provinces(): AppResult<List<MapOption>>
    suspend fun communes(provinceId: Long? = null): AppResult<List<MapOption>>
}

class RealMapRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : MapRepository {
    override suspend fun localisations(communeId: Long?): AppResult<List<MapPlace>> =
        safeApiCall(errors, { api.geographie.localisations(communeId) }) { list ->
            list.mapNotNull { loc ->
                val id = loc.id ?: return@mapNotNull null
                MapPlace(
                    id = id,
                    name = loc.adresse ?: "Localisation #$id",
                    provinceId = loc.provinceId,
                    communeId = loc.communeId,
                    address = listOfNotNull(loc.adresse, loc.complementAdresse).joinToString(" ").ifBlank { null },
                    latitude = loc.latitude,
                    longitude = loc.longitude
                )
            }
        }

    override suspend fun provinces(): AppResult<List<MapOption>> =
        safeApiCall(errors, { api.geolocalisation.listerProvinces() }) { list ->
            list.mapNotNull { it.id?.let { id -> MapOption(id, it.nom ?: it.code ?: "Province #$id") } }
        }

    override suspend fun communes(provinceId: Long?): AppResult<List<MapOption>> =
        safeApiCall(errors, { api.geolocalisation.listerCommunes(provinceId) }) { list ->
            list.mapNotNull { it.id?.let { id -> MapOption(id, it.nom ?: it.code ?: "Commune #$id") } }
        }
}
