package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Paiements Mobile Money (Simulation) (depuis bss-openapi.json). */
interface PaiementsMobileMoneySimulationApi {
    @POST("api/payments/initiate")
    suspend fun initiate(
        @Body body: PaymentInitiateRequest
    ): Response<PaymentInitiateResponse>

    @GET("api/payments/{reference}/status")
    suspend fun status(
        @Path("reference") reference: String
    ): Response<PaymentStatusResponse>

}