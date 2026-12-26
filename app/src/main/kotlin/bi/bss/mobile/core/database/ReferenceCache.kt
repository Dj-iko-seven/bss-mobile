package bi.bss.mobile.core.database

/**
 * Cache léger (lecture) — à implémenter avec Room/DataStore.
 * Aucune donnée sensible ne doit être mise en cache sans règle explicite.
 * TODO(D.1/D.2): ajouter Room entities/DAO pour référentiels (provinces, communes, institutions, secteurs) et CMS.
 */
interface ReferenceCache {
    suspend fun <T> get(key: String, type: Class<T>): T?
    suspend fun <T> put(key: String, value: T)
    suspend fun clear()
}

class NoOpReferenceCache : ReferenceCache {
    override suspend fun <T> get(key: String, type: Class<T>): T? = null
    override suspend fun <T> put(key: String, value: T) = Unit
    override suspend fun clear() = Unit
}
