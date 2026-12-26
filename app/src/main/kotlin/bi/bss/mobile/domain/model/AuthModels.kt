package bi.bss.mobile.domain.model

import bi.bss.mobile.core.common.AccountStatus
import bi.bss.mobile.core.common.UserRole

/** Identifiants envoyés à POST /api/auth/connexion. */
data class LoginRequest(val identifier: String, val password: String)

data class RegisterRequest(
    val role: UserRole,
    val email: String,
    val phone: String,
    val password: String,
    val language: String,
    // Citizen
    val firstName: String? = null,
    val lastName: String? = null,
    val birthDate: String? = null,
    val provinceId: Long? = null,
    val communeId: Long? = null,
    val zoneId: Long? = null,
    val collineId: Long? = null,
    // Business (OpenAPI: nomOfficiel, nomCommercial, numeroEnregistrement, identifiantFiscal, telephone, adresse, codeLangue)
    val organizationName: String? = null,
    val commercialName: String? = null,
    val registrationNumber: String? = null,
    val taxId: String? = null,
    val address: String? = null,
    // Public admin (OpenAPI: institutionId, fonction, serviceDepartement, telephoneProfessionnel, emailProfessionnel, responsabilites)
    val institutionId: Long? = null,
    val jobTitle: String? = null,
    val department: String? = null,
    val professionalEmail: String? = null,
    val professionalPhone: String? = null,
    val responsibilities: String? = null
)

/** Le contrat courant ne définit pas de jeton de rafraîchissement. */
data class AuthTokens(val accessToken: String, val refreshToken: String? = null)

data class AuthUser(
    val id: String,
    val displayName: String,
    val role: UserRole,
    val status: AccountStatus,
    val language: String
)

/** Le backend peut renvoyer le jeton sans inclure le profil utilisateur. */
data class AuthSession(val tokens: AuthTokens, val user: AuthUser?)

/** Résultat d'inscription : le demandeId est renvoyé pour PUBLIC_AGENT par /api/auth/inscription. */
data class RegisterOutcome(
    val user: AuthUser,
    val demandeId: Long? = null,
    val statutDemande: String? = null
)
