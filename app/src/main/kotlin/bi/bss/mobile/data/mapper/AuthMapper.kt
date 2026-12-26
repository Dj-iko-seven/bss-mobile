package bi.bss.mobile.data.mapper

import bi.bss.mobile.core.common.AccountStatus
import bi.bss.mobile.core.common.UserRole
import bi.bss.mobile.core.network.model.UtilisateurReponse
import bi.bss.mobile.domain.model.AuthUser

/** Mappage DTO OpenAPI -> modèle métier. Les codes backend restent l'autorité. */
object AuthMapper {
    fun toDomain(dto: UtilisateurReponse?): AuthUser? {
        if (dto == null) return null
        return AuthUser(
            id = dto.id?.toString() ?: dto.referencePublique.orEmpty(),
            displayName = dto.email ?: dto.referencePublique ?: dto.id?.toString().orEmpty(),
            role = toUserRole(dto.roles),
            status = toAccountStatus(dto.statutCompte?.name),
            language = dto.codeLangue?.takeIf { it.isNotBlank() } ?: "fr"
        )
    }

    private fun toUserRole(codes: List<String>?): UserRole {
        val normalized = codes.orEmpty().map { it.trim().uppercase() }
        return when {
            "SUPER_ADMINISTRATEUR" in normalized || "SUPER_ADMIN" in normalized -> UserRole.SUPER_ADMIN
            "PUBLIC_AGENT" in normalized || "PUBLIC_ADMIN" in normalized -> UserRole.PUBLIC_ADMIN
            "ENTREPRISE" in normalized || "BUSINESS" in normalized -> UserRole.BUSINESS
            else -> UserRole.CITIZEN
        }
    }

    private fun toAccountStatus(code: String?): AccountStatus = when (code?.uppercase()) {
        "ACTIF", "ACTIVE" -> AccountStatus.ACTIVE
        "SUSPENDU", "SUSPENDED" -> AccountStatus.SUSPENDED
        "DESACTIVE", "DEACTIVATED" -> AccountStatus.DEACTIVATED
        "SUPPRIME", "DELETED" -> AccountStatus.DELETED
        else -> AccountStatus.UNKNOWN
    }
}
