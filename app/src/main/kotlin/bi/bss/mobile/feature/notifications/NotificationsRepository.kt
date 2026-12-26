package bi.bss.mobile.feature.notifications

import bi.bss.mobile.core.common.AppResult
import bi.bss.mobile.core.network.ApiErrorParser
import bi.bss.mobile.core.network.api.BssApiService
import bi.bss.mobile.core.network.model.NotificationReponse
import bi.bss.mobile.core.network.safeApiCall
import bi.bss.mobile.core.network.safeApiCallUnit

data class NotificationItem(
    val id: Long,
    val title: String,
    val message: String,
    val read: Boolean,
    val date: String?
)

interface NotificationsRepository {
    suspend fun list(): AppResult<List<NotificationItem>>
    suspend fun unreadCount(): AppResult<Long>
    suspend fun markRead(id: Long): AppResult<Unit>
}

class RealNotificationsRepository(
    private val api: BssApiService,
    private val errors: ApiErrorParser
) : NotificationsRepository {
    override suspend fun list(): AppResult<List<NotificationItem>> =
        safeApiCall(errors, { api.notifications.lister12() }) { list ->
            list.map { it.toItem() }.sortedByDescending { it.date }
        }

    override suspend fun unreadCount(): AppResult<Long> =
        safeApiCall(errors, { api.notifications.compterNonLues() }) { it.nonLues ?: 0L }

    override suspend fun markRead(id: Long): AppResult<Unit> =
        safeApiCallUnit(errors) { api.notifications.marquerCommeLue(id) }
}

private fun NotificationReponse.toItem() = NotificationItem(
    id = id ?: 0L,
    title = titre ?: type ?: "Notification",
    message = message ?: "",
    read = statut?.name == "LU" || dateLecture != null,
    date = dateCreation
)
