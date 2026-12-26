package bi.bss.mobile.core.network

/**
 * Constantes r?seau align?es sur bss-openapi.json.
 * Base URL: backend BSS d?ploy? (Render). Les chemins des endpoints incluent d?j? /api/...
 */
object ApiContracts {
    const val BASE_URL: String = "https://bss-backend-7nns.onrender.com/"
    const val CONNECT_TIMEOUT_SECONDS: Long = 60L
    const val READ_TIMEOUT_SECONDS: Long = 60L
    const val WRITE_TIMEOUT_SECONDS: Long = 60L
}
