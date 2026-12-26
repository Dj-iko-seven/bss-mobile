package bi.bss.mobile.data.repository

import bi.bss.mobile.core.common.AppError
import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.common.UserRole
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.ConnexionRequete
import bi.bss.mobile.core.network.model.InscriptionAgentPublicRequete
import bi.bss.mobile.core.network.model.InscriptionCitoyenRequete
import bi.bss.mobile.core.network.model.InscriptionEntrepriseRequete
import bi.bss.mobile.core.network.model.InscriptionReponse
import bi.bss.mobile.core.network.model.InscriptionUnifieeRequete
import bi.bss.mobile.core.network.model.InscriptionUnifieeRequeteTypeCompte
import bi.bss.mobile.core.network.model.UtilisateurReponse
import bi.bss.mobile.core.security.TokenStore
import bi.bss.mobile.data.mapper.AuthMapper
import bi.bss.mobile.domain.model.AuthSession
import bi.bss.mobile.domain.model.AuthTokens
import bi.bss.mobile.domain.model.AuthUser
import bi.bss.mobile.domain.model.LoginRequest
import bi.bss.mobile.domain.model.RegisterOutcome
import bi.bss.mobile.domain.model.RegisterRequest
import bi.bss.mobile.domain.repository.AuthRepository
import retrofit2.Response
import java.io.IOException

/** Implémentation réseau de [AuthRepository], basée sur bss-openapi.json. */
class AuthRepositoryImpl(
    private val api: BssApiService,
    private val tokenStore: TokenStore,
    private val errors: ApiErrorParser
) : AuthRepository {

    override suspend fun login(request: LoginRequest): AppResult<AuthSession> =
        execute(
            block = {
                api.authentification.connecter(
                    ConnexionRequete(
                        email = request.identifier.trim(),
                        motDePasse = request.password
                    )
                )
            }
        ) { body ->
            val token = body.jeton?.takeIf { it.isNotBlank() }
                ?: return@execute AppResult.Error(
                    AppError(code = "INVALID_TOKEN", message = "Réponse d'authentification invalide.")
                )
            val user = AuthMapper.toDomain(body.utilisateur)

            tokenStore.saveTokens(accessToken = token, refreshToken = null)
            AppResult.Success(AuthSession(AuthTokens(accessToken = token), user))
        }

    override suspend fun register(request: RegisterRequest): AppResult<RegisterOutcome> {
        if (request.role == UserRole.SUPER_ADMIN) {
            return AppResult.Error(
                AppError(
                    code = "FORBIDDEN",
                    httpStatus = 403,
                    message = "Ce profil ne peut pas être créé depuis l'application."
                )
            )
        }

        return when (request.role) {
            UserRole.CITIZEN -> execute(
                block = {
                    api.authentification.inscrireCitoyen(
                        InscriptionCitoyenRequete(
                            email = request.email.trim(),
                            motDePasse = request.password,
                            prenom = request.firstName,
                            nom = request.lastName,
                            telephone = request.phone,
                            dateNaissance = request.birthDate,
                            provinceId = request.provinceId,
                            communeId = request.communeId,
                            zoneId = request.zoneId,
                            collineId = request.collineId,
                            codeLangue = request.language
                        )
                    )
                }
            ) { body -> mapUser(body) }

            UserRole.BUSINESS -> execute(
                block = {
                    api.authentification.inscrireEntreprise(
                        InscriptionEntrepriseRequete(
                            email = request.email.trim(),
                            motDePasse = request.password,
                            nomOfficiel = request.organizationName,
                            nomCommercial = request.commercialName,
                            numeroEnregistrement = request.registrationNumber,
                            identifiantFiscal = request.taxId,
                            telephone = request.phone,
                            adresse = request.address,
                            codeLangue = request.language
                        )
                    )
                }
            ) { body -> mapUser(body) }

            UserRole.PUBLIC_ADMIN -> {
                val institutionId = request.institutionId
                    ?: return AppResult.Error(
                        AppError(
                            code = "VALIDATION",
                            httpStatus = 400,
                            message = "Sélectionnez une institution enregistrée."
                        )
                    )
                execute(
                    block = {
                        api.authentification.inscrire(
                            InscriptionUnifieeRequete(
                                typeCompte = InscriptionUnifieeRequeteTypeCompte.PUBLIC_AGENT,
                                agentPublic = InscriptionAgentPublicRequete(
                                    email = request.email.trim(),
                                    motDePasse = request.password,
                                    prenom = request.firstName,
                                    nom = request.lastName,
                                    telephone = request.phone,
                                    institutionId = institutionId,
                                    fonction = request.jobTitle,
                                    serviceDepartement = request.department,
                                    telephoneProfessionnel = request.professionalPhone,
                                    emailProfessionnel = request.professionalEmail,
                                    responsabilites = request.responsibilities,
                                    codeLangue = request.language
                                )
                            )
                        )
                    }
                ) { body -> mapUser(body.utilisateur) }
            }

            UserRole.SUPER_ADMIN -> error("SUPER_ADMIN exclu avant ce branchement")
        }
    }

    override suspend fun refresh(refreshToken: String): AppResult<AuthTokens> =
        AppResult.Error(
            AppError(
                code = "NOT_IN_SPEC",
                message = "La spécification OpenAPI ne définit pas d'endpoint de rafraîchissement de jeton."
            )
        )

    override suspend fun logout() {
        runCatching { api.authentification.deconnecter() }
        tokenStore.clear()
    }

    private suspend fun <T, R> execute(
        block: suspend () -> Response<T>,
        handle: (T) -> AppResult<R>
    ): AppResult<R> = when (val result = safeCall(block)) {
        is AppResult.Error -> result
        is AppResult.Success -> {
            val response = result.data
            if (!response.isSuccessful) {
                AppResult.Error(errors.parse(response))
            } else {
                val body = response.body()
                    ?: return AppResult.Error(
                        AppError(code = "EMPTY_RESPONSE", message = "Le serveur a renvoyé une réponse vide.")
                    )
                handle(body)
            }
        }

        is AppResult.Loading -> AppResult.Error(AppError(code = "UNKNOWN", message = "Erreur inconnue."))
    }

    private suspend fun <T> safeCall(block: suspend () -> Response<T>): AppResult<Response<T>> = try {
        AppResult.Success(block())
    } catch (e: java.net.SocketTimeoutException) {
        AppResult.Error(errors.timeoutError(e))
    } catch (e: IOException) {
        AppResult.Error(errors.networkError(e))
    } catch (e: Exception) {
        AppResult.Error(errors.unexpectedError(e))
    }

    private fun mapUser(
        dto: UtilisateurReponse?,
        demandeId: Long? = null,
        statutDemande: String? = null
    ): AppResult<RegisterOutcome> {
        val user = AuthMapper.toDomain(dto)
            ?: return AppResult.Error(
                AppError(code = "INVALID_USER", message = "Profil utilisateur introuvable dans la réponse.")
            )
        return AppResult.Success(RegisterOutcome(user, demandeId, statutDemande))
    }

    private fun mapUser(response: InscriptionReponse): AppResult<RegisterOutcome> =
        mapUser(response.utilisateur, response.demandeId, response.statutDemande)
}
