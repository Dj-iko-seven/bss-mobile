package bi.bss.mobile.core.network

import bi.bss.mobile.core.common.AppResult
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

suspend fun <T, R> safeApiCall(
    errorParser: ApiErrorParser,
    call: suspend () -> Response<T>,
    map: (T) -> R
): AppResult<R> {
    return try {
        val response = call()
        if (!response.isSuccessful) {
            AppResult.Error(errorParser.parse(response))
        } else {
            val body = response.body()
            if (body != null) {
                AppResult.Success(map(body))
            } else {
                @Suppress("UNCHECKED_CAST")
                runCatching { AppResult.Success(Unit as R) }
                    .getOrElse { AppResult.Error(bi.bss.mobile.core.common.AppError(code = "EMPTY_RESPONSE", message = "Réponse vide du serveur.")) }
            }
        }
    } catch (e: SocketTimeoutException) {
        AppResult.Error(errorParser.timeoutError(e))
    } catch (e: IOException) {
        AppResult.Error(errorParser.networkError(e))
    } catch (e: Exception) {
        AppResult.Error(errorParser.unexpectedError(e))
    }
}

suspend fun <T> safeApiCallUnit(
    errorParser: ApiErrorParser,
    call: suspend () -> Response<T>
): AppResult<Unit> {
    return try {
        val response = call()
        if (!response.isSuccessful) {
            AppResult.Error(errorParser.parse(response))
        } else {
            AppResult.Success(Unit)
        }
    } catch (e: SocketTimeoutException) {
        AppResult.Error(errorParser.timeoutError(e))
    } catch (e: IOException) {
        AppResult.Error(errorParser.networkError(e))
    } catch (e: Exception) {
        AppResult.Error(errorParser.unexpectedError(e))
    }
}
