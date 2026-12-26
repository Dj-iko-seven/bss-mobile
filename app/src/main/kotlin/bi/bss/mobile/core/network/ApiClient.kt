package bi.bss.mobile.core.network

import bi.bss.mobile.BuildConfig
import bi.bss.mobile.core.security.TokenStore
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Client HTTP unique BSS. Les DTO Retrofit utilisent kotlinx.serialization.
 * La durée d'expiration du JWT est décidée par le backend.
 */
class ApiClient(
    tokenStore: TokenStore,
    baseUrl: String = BuildConfig.BASE_URL,
    onUnauthorized: () -> Unit = {}
) {
    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = true
        encodeDefaults = true
        isLenient = true
    }

    val errorParser: ApiErrorParser = ApiErrorParser(json)

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
        redactHeader("Authorization")
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(ApiContracts.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(ApiContracts.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(ApiContracts.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(LanguageInterceptor())
        .addInterceptor(SlowNetworkInterceptor())
        .addInterceptor(AuthInterceptor(tokenStore, onUnauthorized))
        .addInterceptor(loggingInterceptor)
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    inline fun <reified T> create(): T = retrofit.create(T::class.java)

    fun <T> create(service: Class<T>): T = retrofit.create(service)
}
