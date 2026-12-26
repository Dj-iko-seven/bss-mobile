package bi.bss.mobile.core.network

import bi.bss.mobile.core.common.AppError
import bi.bss.mobile.core.network.model.MessageResponse
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import retrofit2.Response

/** Convertit les réponses d'erreur HTTP en erreurs partagées par l'application. */
class ApiErrorParser(private val json: Json) {
    fun parse(response: Response<*>): AppError {
        val status = response.code()
        val backendMessage = runCatching {
            response.errorBody()?.string()?.let { body ->
                json.decodeFromString<MessageResponse>(body).message
            }
        }.getOrNull()?.takeIf { it.isNotBlank() }

        return AppError(
            code = status.toString(),
            httpStatus = status,
            message = backendMessage ?: defaultMessage(status)
        )
    }

    fun timeoutError(throwable: Throwable): AppError = AppError(
        code = "TIMEOUT",
        message = "Le serveur met du temps à répondre.",
        cause = throwable
    )

    fun networkError(throwable: Throwable): AppError = AppError(
        code = "NETWORK",
        message = "Connexion indisponible. Vérifiez votre connexion internet.",
        cause = throwable
    )

    fun unexpectedError(throwable: Throwable): AppError = AppError(
        code = "UNEXPECTED",
        message = "Une erreur est survenue. Veuillez réessayer.",
        cause = throwable
    )

    private fun defaultMessage(status: Int): String = when (status) {
        400 -> "Veuillez vérifier les informations saisies."
        401 -> "Session expirée. Veuillez vous reconnecter."
        403 -> "Accès non autorisé."
        404 -> "Ressource introuvable."
        409 -> "Cette opération est en conflit avec l'état actuel."
        in 500..599 -> "Service temporairement indisponible. Veuillez réessayer."
        else -> "Une erreur est survenue. Veuillez réessayer."
    }
}
