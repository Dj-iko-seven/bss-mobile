package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/** Endpoints tag: Webhooks Paiement (depuis bss-openapi.json). */
interface WebhooksPaiementApi {
    @POST("api/webhooks/payment")
    suspend fun webhook(
        @Body body: WebhookPayload
    ): Response<Unit>

    @POST("api/paiements/webhook")
    suspend fun webhook1(
        @Header("X-Webhook-Secret") xWebhookSecret: String? = null,
        @Header("X-Signature") xSignature: String? = null,
        @Body body: WebhookPaiementRequest
    ): Response<TransactionPaiement>

}