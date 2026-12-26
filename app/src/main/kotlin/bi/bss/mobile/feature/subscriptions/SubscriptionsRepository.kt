package bi.bss.mobile.feature.subscriptions

import bi.bss.mobile.core.common.AppError
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.FormuleAbonnement
import bi.bss.mobile.core.network.model.InitierPaiementRequest
import bi.bss.mobile.core.network.model.PaymentInitiateRequest
import bi.bss.mobile.core.network.safeApiCall

data class SubscriptionPlan(
    val id: Long,
    val code: String?,
    val name: String,
    val price: Double?,
    val currency: String?,
    val priceLabel: String,
    val quotaLabel: String,
    val description: String?
)

data class PaymentFlow(
    val subscriptionId: Long?,
    val transactionId: Long?,
    val reference: String?,
    val provider: String?,
    val ussdCode: String?,
    val status: String?
)

interface SubscriptionsRepository {
    suspend fun plans(): AppResult<List<SubscriptionPlan>>
    /** Démarre la souscription ET l'initiation Mobile Money côté backend. Ne valide jamais localement. */
    suspend fun initiate(formule: SubscriptionPlan, phoneNumber: String?): AppResult<PaymentFlow>
    /** Interroge le statut du paiement auprès du backend. */
    suspend fun status(reference: String): AppResult<String?>
}

class RealSubscriptionsRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : SubscriptionsRepository {
    override suspend fun plans(): AppResult<List<SubscriptionPlan>> =
        safeApiCall(errors, { api.abonnements.formules() }) { list ->
            list.map { it.toItem() }
        }

    override suspend fun initiate(formule: SubscriptionPlan, phoneNumber: String?): AppResult<PaymentFlow> {
        val sub = when (val res = safeApiCall(errors, { api.abonnements.souscrire(formule.id) }) { it }) {
            is AppResult.Success -> res.data
            is AppResult.Error -> return res
            AppResult.Loading -> return AppResult.Error(AppError("UNKNOWN", "Erreur inconnue."))
        }
        val tx = when (val res = safeApiCall(errors, {
            api.paiementsAbonnements.initier(
                InitierPaiementRequest(
                    souscriptionId = sub.id ?: 0L,
                    canal = "MOBILE_MONEY",
                    montant = formule.price ?: 0.0,
                    devise = formule.currency ?: "BIF"
                )
            )
        }) { it }) {
            is AppResult.Success -> res.data
            is AppResult.Error -> return res
            AppResult.Loading -> return AppResult.Error(AppError("UNKNOWN", "Erreur inconnue."))
        }
        val mm = when (val res = safeApiCall(errors, {
            api.paiementsMobileMoneySimulation.initiate(
                PaymentInitiateRequest(
                    orderId = tx.id ?: 0L,
                    phoneNumber = phoneNumber,
                    amount = formule.price ?: 0.0
                )
            )
        }) { it }) {
            is AppResult.Success -> res.data
            is AppResult.Error -> return res
            AppResult.Loading -> return AppResult.Error(AppError("UNKNOWN", "Erreur inconnue."))
        }
        return AppResult.Success(
            PaymentFlow(
                subscriptionId = sub.id,
                transactionId = tx.id,
                reference = mm.reference,
                provider = mm.provider,
                ussdCode = mm.ussdCode,
                status = mm.status ?: tx.statut
            )
        )
    }

    override suspend fun status(reference: String): AppResult<String?> =
        safeApiCall(errors, { api.paiementsMobileMoneySimulation.status(reference) }) { it.status }
}

private fun FormuleAbonnement.toItem(): SubscriptionPlan {
    val price = prixMensuel
    val priceStr = price?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "-"
    val currency = devise ?: "BIF"
    val duration = dureeJours?.let { "$it jours" } ?: ""
    return SubscriptionPlan(
        id = id ?: 0L,
        code = code,
        name = libelle ?: code ?: "Formule",
        price = price,
        currency = currency,
        priceLabel = "$priceStr $currency${if (duration.isNotBlank()) " / $duration" else ""}",
        quotaLabel = quotaProduits?.let { "Quota: $it produits" } ?: "Quota: selon formule",
        description = description
    )
}
