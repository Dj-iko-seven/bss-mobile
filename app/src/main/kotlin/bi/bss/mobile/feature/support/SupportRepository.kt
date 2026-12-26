package bi.bss.mobile.feature.support

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.ChangementStatutRequete
import bi.bss.mobile.core.network.model.ChangementStatutRequeteStatut
import bi.bss.mobile.core.network.model.DemandeReponse
import bi.bss.mobile.core.network.model.DemandeRequete
import bi.bss.mobile.core.network.model.DemandeRequeteTypeDemande
import bi.bss.mobile.core.network.model.MessageRequete
import bi.bss.mobile.core.network.model.PieceJointeRequete
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.core.network.safeApiCallUnit

data class SupportTicket(
    val id: Long,
    val reference: String,
    val subject: String,
    val status: String,
    val date: String?,
    val type: String? = null,
    val description: String? = null
)

data class SupportMessage(val id: Long, val author: String?, val content: String?, val date: String?)

interface SupportRepository {
    suspend fun myTickets(): AppResult<List<SupportTicket>>
    suspend fun create(subject: String, description: String, type: DemandeRequeteTypeDemande = DemandeRequeteTypeDemande.QUESTION): AppResult<SupportTicket>
    suspend fun detail(id: Long): AppResult<Triple<SupportTicket, List<SupportMessage>, List<Long>>>
    suspend fun sendMessage(id: Long, contenu: String): AppResult<Unit>
    suspend fun addAttachment(id: Long, documentId: Long, messageId: Long? = null): AppResult<Unit>
    suspend fun deleteTicket(id: Long): AppResult<Unit>
    suspend fun adminTickets(): AppResult<List<SupportTicket>>
    suspend fun adminChangeStatus(id: Long, statut: ChangementStatutRequeteStatut): AppResult<Unit>
    suspend fun adminMessages(id: Long): AppResult<List<SupportMessage>>
    suspend fun adminSendMessage(id: Long, contenu: String): AppResult<Unit>
    suspend fun adminHistory(id: Long): AppResult<List<String>>
}

class RealSupportRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : SupportRepository {
    override suspend fun myTickets(): AppResult<List<SupportTicket>> =
        safeApiCall(errors, { api.assistance.listerMesDemandes() }) { list ->
            list.map { it.toItem() }.sortedByDescending { it.date }
        }

    override suspend fun create(subject: String, description: String, type: DemandeRequeteTypeDemande): AppResult<SupportTicket> =
        safeApiCall(errors, {
            api.assistance.creer11(DemandeRequete(typeDemande = type, titre = subject, description = description))
        }) { it.toItem() }

    override suspend fun detail(id: Long): AppResult<Triple<SupportTicket, List<SupportMessage>, List<Long>>> =
        safeApiCall(errors, { api.assistance.detailMoi(id) }) { detail ->
            Triple(
                detail.demande?.toItem() ?: SupportTicket(id, "-", "-", "INCONNU", null),
                detail.messages.orEmpty().map { SupportMessage(it.id ?: 0L, it.auteurEmail, it.contenu, it.dateCreation) },
                detail.piecesJointes.orEmpty().mapNotNull { it.documentId }
            )
        }

    override suspend fun sendMessage(id: Long, contenu: String): AppResult<Unit> =
        safeApiCallUnit(errors) { api.assistance.ajouterMonMessage(id, MessageRequete(contenu = contenu)) }

    override suspend fun addAttachment(id: Long, documentId: Long, messageId: Long?): AppResult<Unit> =
        safeApiCallUnit(errors) { api.assistance.ajouterMaPieceJointe(id, PieceJointeRequete(documentId = documentId, messageId = messageId)) }

    override suspend fun deleteTicket(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.assistance.supprimerMoi(id) }

    override suspend fun adminTickets(): AppResult<List<SupportTicket>> =
        safeApiCall(errors, { api.assistance.listerDemandes() }) { list ->
            list.map { it.toItem() }.sortedByDescending { it.date }
        }

    override suspend fun adminChangeStatus(id: Long, statut: ChangementStatutRequeteStatut): AppResult<Unit> =
        safeApiCallUnit(errors) { api.assistance.changerStatut4(id, ChangementStatutRequete(statut = statut)) }

    override suspend fun adminMessages(id: Long): AppResult<List<SupportMessage>> =
        safeApiCall(errors, { api.assistance.listerMessagesAdmin(id) }) { list ->
            list.map { SupportMessage(it.id ?: 0L, it.auteurEmail, it.contenu, it.dateCreation) }
        }

    override suspend fun adminSendMessage(id: Long, contenu: String): AppResult<Unit> =
        safeApiCallUnit(errors) { api.assistance.ajouterMessageAdmin(id, MessageRequete(contenu = contenu)) }

    override suspend fun adminHistory(id: Long): AppResult<List<String>> =
        safeApiCall(errors, { api.assistance.listerHistorique(id) }) { list ->
            list.map { it.statutNouveau?.name ?: "-" }
        }
}

private fun DemandeReponse.toItem() = SupportTicket(
    id = id ?: 0L,
    reference = reference ?: "-",
    subject = titre ?: "(Sans titre)",
    status = statut?.name ?: "NOUVELLE",
    date = dateCreation,
    type = typeDemande?.name,
    description = description
)
