package bi.bss.mobile.core.common

sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val error: AppError) : AppResult<Nothing>()
    data object Loading : AppResult<Nothing>()
}

data class AppError(
    val code: String? = null,
    val message: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val httpStatus: Int? = null,
    val cause: Throwable? = null
)
