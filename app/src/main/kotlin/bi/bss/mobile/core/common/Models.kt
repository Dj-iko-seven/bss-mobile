package bi.bss.mobile.core.common

enum class UserRole {
    SUPER_ADMIN,
    PUBLIC_ADMIN,
    BUSINESS,
    CITIZEN
}

enum class AccountStatus {
    ACTIVE,
    SUSPENDED,
    DEACTIVATED,
    DELETED,
    PENDING,
    UNDER_REVIEW,
    ADDITIONAL_INFORMATION_REQUIRED,
    APPROVED,
    REJECTED,
    UNKNOWN
}

data class UserSession(
    val userId: String,
    val displayName: String,
    val role: UserRole,
    val status: AccountStatus = AccountStatus.ACTIVE,
    val language: String = "fr",
    val token: String = "" // placeholder; real token stored via secure storage in D.1+ hardening
)
