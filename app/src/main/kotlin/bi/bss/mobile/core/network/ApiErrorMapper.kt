package bi.bss.mobile.core.network

import bi.bss.mobile.core.common.AppError

/** Mappe les erreurs HTTP/API vers AppError stable UI. TODO: aligner sur schéma d'erreur Swagger. */
object ApiErrorMapper {
    fun fromHttp(code: Int, message: String? = null, fieldErrors: Map<String, String> = emptyMap()): AppError {
        val stable = when (code) {
            400, 422 -> "VALIDATION_ERROR"
            401 -> "UNAUTHORIZED"
            403 -> "FORBIDDEN"
            404 -> "NOT_FOUND"
            409 -> "CONFLICT"
            429 -> "RATE_LIMIT"
            in 500..599 -> "SERVER_ERROR"
            else -> "UNKNOWN_ERROR"
        }
        return AppError(code = stable, message = message, fieldErrors = fieldErrors, httpStatus = code)
    }

    fun network(cause: Throwable? = null) = AppError(code = "NETWORK_ERROR", message = cause?.message, cause = cause)
}