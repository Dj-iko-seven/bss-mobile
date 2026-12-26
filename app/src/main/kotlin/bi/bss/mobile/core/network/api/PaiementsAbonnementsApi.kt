package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Paiements (Abonnements) (depuis bss-openapi.json). */
interface PaiementsAbonnementsApi {
    @POST("api/paiements/{transactionId}/confirmer-succes")
    suspend fun confirmerSucces(
        @Path("transactionId") transactionId: Long,
        @Query("referenceProvider") referenceProvider: String? = null
    ): Response<TransactionPaiement>

    @POST("api/paiements/initier")
    suspend fun initier(
        @Body body: InitierPaiementRequest
    ): Response<TransactionPaiement>

}