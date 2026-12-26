package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Audit (depuis bss-openapi.json). */
interface AuditApi {
    @GET("api/audit/securite")
    suspend fun listerEvenementsSecurite(
        @Query("limite") limite: Int? = null
    ): Response<List<EvenementSecuriteReponse>>

    @GET("api/audit/journaux")
    suspend fun listerJournaux(
        @Query("limite") limite: Int? = null
    ): Response<List<JournalReponse>>

    @GET("api/audit/journaux/utilisateur/{id}")
    suspend fun listerJournauxUtilisateur(
        @Path("id") id: Long,
        @Query("limite") limite: Int? = null
    ): Response<List<JournalReponse>>

    @GET("api/audit/evenements")
    suspend fun listerEvenements(
        @Query("limite") limite: Int? = null
    ): Response<List<EvenementAuditReponse>>

}