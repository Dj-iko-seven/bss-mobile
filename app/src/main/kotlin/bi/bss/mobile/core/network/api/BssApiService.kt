package bi.bss.mobile.core.network.api

import bi.bss.mobile.core.network.ApiClient
import bi.bss.mobile.core.security.TokenStore

/**
 * Registre central des services Retrofit g?n?r?s depuis bss-openapi.json.
 * Point d'acc?s propre pour les repositories/features.
 */
class BssApiService(client: ApiClient) {
    val abonnements: AbonnementsApi = client.create()
    val agentsPublics: AgentsPublicsApi = client.create()
    val appelsDOffres: AppelsDOffresApi = client.create()
    val assistance: AssistanceApi = client.create()
    val audit: AuditApi = client.create()
    val authentification: AuthentificationApi = client.create()
    val authentificationEtSCurit: AuthentificationEtSCuritApi = client.create()
    val cms: CMSApi = client.create()
    val documents: DocumentsApi = client.create()
    val entreprises: EntreprisesApi = client.create()
    val geographie: GOgraphieApi = client.create()
    val geolocalisation: GOlocalisationApi = client.create()
    val institutions: InstitutionsApi = client.create()
    val langues: LanguesApi = client.create()
    val marchBSS: MarchBSSApi = client.create()
    val marchProduits: MarchProduitsApi = client.create()
    val notifications: NotificationsApi = client.create()
    val opportunits: OpportunitSApi = client.create()
    val paiementsAbonnements: PaiementsAbonnementsApi = client.create()
    val paiementsMobileMoneySimulation: PaiementsMobileMoneySimulationApi = client.create()
    val profils: ProfilsApi = client.create()
    val recommandations: RecommandationsApi = client.create()
    val servicesPublics: ServicesPublicsApi = client.create()
    val statistiques: StatistiquesApi = client.create()
    val vrificationEntreprises: VRificationEntreprisesApi = client.create()
    val webhooksPaiement: WebhooksPaiementApi = client.create()
    val openApiAdditional: OpenApiAdditionalApi = client.create()

    companion object {
        /** Fabrique simple (sans DI). */
        fun create(tokenStore: TokenStore): BssApiService = BssApiService(ApiClient(tokenStore))
    }
}
