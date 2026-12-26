package bi.bss.mobile.core.network.api

import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.*

/**
 * Couverture des routes du contrat OpenAPI qui ne sont pas encore utilisées
 * par les services Retrofit spécialisés. Les payloads restent JSON génériques
 * afin de permettre une migration progressive sans casser les écrans existants.
 */
interface OpenApiAdditionalApi {
    @PUT("/api/profils-professionnels/moi/formations/{id}")
    suspend fun modifierFormation(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @DELETE("/api/profils-professionnels/moi/formations/{id}")
    suspend fun supprimerFormation(
        @Path("id") id: Long
    ): Response<Unit>

    @PUT("/api/profils-professionnels/moi/experiences/{id}")
    suspend fun modifierExperience(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @DELETE("/api/profils-professionnels/moi/experiences/{id}")
    suspend fun supprimerExperience(
        @Path("id") id: Long
    ): Response<Unit>

    @GET("/api/opportunites/{id}")
    suspend fun obtenir(
        @Path("id") id: Long
    ): Response<JsonElement>

    @PUT("/api/opportunites/{id}")
    suspend fun modifier2(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @DELETE("/api/opportunites/{id}")
    suspend fun supprimer2(
        @Path("id") id: Long
    ): Response<Unit>

    @GET("/api/opportunites/rappels")
    suspend fun mesRappels(): Response<JsonElement>

    @PUT("/api/opportunites/rappels")
    suspend fun mettreAJour(
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/opportunites/rappels")
    suspend fun creer(
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/marche/produits/{id}")
    suspend fun obtenirParId(
        @Path("id") id: Long
    ): Response<JsonElement>

    @PUT("/api/institution/chatbot/connaissances/{id}")
    suspend fun modifier4(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @PUT("/api/entreprises/me/zones-intervention/{id}")
    suspend fun mettreAJourZoneIntervention(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/appels-offres/{id}")
    suspend fun obtenir1(
        @Path("id") id: Long
    ): Response<JsonElement>

    @PUT("/api/appels-offres/{id}")
    suspend fun modifier6(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @DELETE("/api/appels-offres/{id}")
    suspend fun supprimer6(
        @Path("id") id: Long
    ): Response<Unit>

    @POST("/api/remboursements")
    suspend fun demander(
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/remboursements/demandes")
    suspend fun demanderAlias(
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/profils-professionnels/moi/formations")
    suspend fun listerFormations(): Response<JsonElement>

    @POST("/api/profils-professionnels/moi/formations")
    suspend fun creerFormation(
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/profils-professionnels/moi/experiences")
    suspend fun listerExperiences(): Response<JsonElement>

    @POST("/api/profils-professionnels/moi/experiences")
    suspend fun creerExperience(
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/procedures")
    suspend fun lister3(): Response<JsonElement>

    @POST("/api/procedures")
    suspend fun creer6(
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/paiements/webhooks/stripe")
    suspend fun webhook1(
        @Query("Stripe-Signature") stripeSignature: String? = null,
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/paiements/stripe-test/checkout")
    suspend fun initier(
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/paiements/simulation")
    suspend fun simuler(
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/messagerie/conversations")
    suspend fun lister5(): Response<JsonElement>

    @POST("/api/messagerie/conversations")
    suspend fun ouvrir(
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/messagerie/conversations/{id}/messages")
    suspend fun messages(
        @Path("id") id: Long
    ): Response<JsonElement>

    @POST("/api/messagerie/conversations/{id}/messages")
    suspend fun envoyer(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/marche/moderation/produits/{id}/decider")
    suspend fun deciderProduit(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/institution/chatbot/connaissances")
    suspend fun lister10(): Response<JsonElement>

    @POST("/api/institution/chatbot/connaissances")
    suspend fun creer12(
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/institution/chatbot/connaissances/{id}/valider")
    suspend fun valider(
        @Path("id") id: Long
    ): Response<JsonElement>

    @POST("/api/institution/chatbot/connaissances/{id}/soumettre")
    suspend fun soumettre(
        @Path("id") id: Long
    ): Response<JsonElement>

    @POST("/api/institution/chatbot/connaissances/{id}/rejeter")
    suspend fun rejeter(
        @Path("id") id: Long,
        @Query("commentaire") commentaire: String
    ): Response<JsonElement>

    @POST("/api/institution/chatbot/connaissances/{id}/demander-correction")
    suspend fun corriger(
        @Path("id") id: Long,
        @Query("commentaire") commentaire: String
    ): Response<JsonElement>

    @GET("/api/entreprises/me/justificatifs")
    suspend fun listerJustificatifs(): Response<JsonElement>

    @POST("/api/entreprises/me/justificatifs")
    suspend fun ajouterJustificatif(
        @Query("documentId") documentId: Long,
        @Query("typeJustificatif") typeJustificatif: String? = null
    ): Response<JsonElement>

    @POST("/api/demandes-clients/entreprises/{entrepriseId}")
    suspend fun creer14(
        @Path("entrepriseId") entrepriseId: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/demandes-administratives")
    suspend fun lister12(
        @Query("statut") statut: String? = null,
        @Query("institutionId") institutionId: Long? = null
    ): Response<JsonElement>

    @POST("/api/demandes-administratives")
    suspend fun creer15(
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/cms/pages/{id}/versions/{versionId}/restaurer")
    suspend fun restaurerVersion(
        @Path("id") id: Long,
        @Path("versionId") versionId: Long
    ): Response<JsonElement>

    @POST("/api/chatbot/messages")
    suspend fun demander1(
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/appels-offres/{id}/documents")
    suspend fun listerDocuments1(
        @Path("id") id: Long
    ): Response<JsonElement>

    @POST("/api/appels-offres/{id}/documents")
    suspend fun ajouterDocument1(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/appels-offres/{id}/archiver")
    suspend fun archiver(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("/api/appels-offres/{appelId}/soumissions")
    suspend fun recus(
        @Path("appelId") appelId: Long
    ): Response<JsonElement>

    @POST("/api/appels-offres/{appelId}/soumissions")
    suspend fun deposer1(
        @Path("appelId") appelId: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/admin/remboursements/{id}/rejeter")
    suspend fun rejeter1(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/admin/remboursements/{id}/executer")
    suspend fun executer(
        @Path("id") id: Long
    ): Response<JsonElement>

    @POST("/api/admin/remboursements/{id}/examiner")
    suspend fun examiner(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/admin/remboursements/{id}/demander-complement")
    suspend fun completer(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/admin/remboursements/{id}/confirmer-manuellement")
    suspend fun confirmerManuellement(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @POST("/api/admin/remboursements/{id}/approuver")
    suspend fun approuver(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @PATCH("/api/opportunites/candidatures/{id}/statut")
    suspend fun changerStatut3(
        @Path("id") id: Long,
        @Query("statut") statut: String
    ): Response<JsonElement>

    @PATCH("/api/marche/produits/{id}/disponibilite")
    suspend fun modifierDisponibilite(
        @Path("id") id: Long,
        @Query("disponible") disponible: Boolean
    ): Response<JsonElement>

    @PATCH("/api/demandes-clients/entreprise/moi/{id}")
    suspend fun repondre(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @PATCH("/api/demandes-administratives/{id}/statut")
    suspend fun changerStatut5(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @PATCH("/api/appels-offres/soumissions/{id}/statut")
    suspend fun traiter(
        @Path("id") id: Long,
        @Query("statut") statut: String
    ): Response<JsonElement>

    @PATCH("/api/abonnements/admin/souscriptions/{id}/statut")
    suspend fun changerStatut7(
        @Path("id") id: Long,
        @Body body: JsonElement
    ): Response<JsonElement>

    @GET("/api/statistiques/tableau-de-bord/institution")
    suspend fun tableauDeBordInstitution(): Response<JsonElement>

    @GET("/api/remboursements/{id}")
    suspend fun obtenir2(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("/api/remboursements/{id}/historique")
    suspend fun historique1(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("/api/remboursements/paiements-eligibles")
    suspend fun eligibles(): Response<JsonElement>

    @GET("/api/remboursements/mes-demandes")
    suspend fun mesDemandes1(): Response<JsonElement>

    @GET("/api/public/procedures")
    suspend fun listerPubliques(): Response<JsonElement>

    @GET("/api/payments/me")
    suspend fun myPayments(
        @Query("orderId") orderId: Long? = null
    ): Response<JsonElement>

    @GET("/api/payments/history")
    suspend fun history(
        @Query("orderId") orderId: Long? = null
    ): Response<JsonElement>

    @GET("/api/paiements/{transactionId}")
    suspend fun obtenir3(
        @Path("transactionId") transactionId: Long
    ): Response<JsonElement>

    @GET("/api/paiements/{transactionId}/recu")
    suspend fun recu(
        @Path("transactionId") transactionId: Long
    ): Response<JsonElement>

    @GET("/api/paiements/mes-paiements")
    suspend fun mesPaiementsAlias(): Response<JsonElement>

    @GET("/api/paiements/me")
    suspend fun mesPaiements(): Response<JsonElement>

    @GET("/api/paiements/historique")
    suspend fun historique2(): Response<JsonElement>

    @GET("/api/paiements/admin")
    suspend fun listerAdmin(): Response<JsonElement>

    @GET("/api/paiements/admin/export")
    suspend fun exporter(): Response<JsonElement>

    @GET("/api/opportunites/me")
    suspend fun mesOpportunites(
        @Query("pageable") pageable: String
    ): Response<JsonElement>

    @GET("/api/opportunites/candidatures/recues")
    suspend fun candidaturesRecues(): Response<JsonElement>

    @GET("/api/marche/moderation/produits/en-attente")
    suspend fun listerProduitsEnAttente(
        @Query("pageable") pageable: String
    ): Response<JsonElement>

    @GET("/api/institution/chatbot/validations")
    suspend fun validations(): Response<JsonElement>

    @GET("/api/geolocalisation/services")
    suspend fun services(
        @Query("categorieId") categorieId: Long? = null,
        @Query("provinceId") provinceId: Long? = null,
        @Query("communeId") communeId: Long? = null
    ): Response<JsonElement>

    @GET("/api/geolocalisation/proches")
    suspend fun proches(
        @Query("latitude") latitude: String,
        @Query("longitude") longitude: String,
        @Query("rayonKm") rayonKm: String? = null,
        @Query("provinceId") provinceId: Long? = null,
        @Query("communeId") communeId: Long? = null
    ): Response<JsonElement>

    @GET("/api/geolocalisation/etablissements")
    suspend fun etablissements(): Response<JsonElement>

    @GET("/api/geolocalisation/etablissements/{id}")
    suspend fun etablissement(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("/api/geolocalisation/entreprises")
    suspend fun entreprises(): Response<JsonElement>

    @GET("/api/geolocalisation/administrations")
    suspend fun administrations(): Response<JsonElement>

    @GET("/api/entreprises/me/tableau-de-bord")
    suspend fun tableauDeBord1(): Response<JsonElement>

    @GET("/api/entreprises/me/recommandations")
    suspend fun recommandations(): Response<JsonElement>

    @GET("/api/demandes-clients/moi")
    suspend fun mesDemandes2(): Response<JsonElement>

    @GET("/api/demandes-clients/entreprise/moi")
    suspend fun demandesEntreprise(): Response<JsonElement>

    @GET("/api/demandes-administratives/{id}")
    suspend fun detail1(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("/api/chatbot/conversations")
    suspend fun conversations(): Response<JsonElement>

    @GET("/api/chatbot/conversations/{id}")
    suspend fun conversation(
        @Path("id") id: Long
    ): Response<JsonElement>

    @DELETE("/api/chatbot/conversations/{id}")
    suspend fun supprimer9(
        @Path("id") id: Long
    ): Response<Unit>

    @GET("/api/chatbot/conversations/{id}/messages")
    suspend fun messages1(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("/api/appels-offres/soumissions/moi")
    suspend fun mesSoumissions(): Response<JsonElement>

    @GET("/api/admin/remboursements")
    suspend fun lister20(): Response<JsonElement>

    @GET("/api/admin/remboursements/{id}")
    suspend fun obtenir5(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("/api/admin/remboursements/{id}/historique")
    suspend fun historique3(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("/api/admin-public/demandes/moi/{id}")
    suspend fun consulterMoi(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("/api/abonnements/mon-abonnement")
    suspend fun monAbonnement(): Response<JsonElement>

    @GET("/api/abonnements/historique")
    suspend fun historique4(): Response<JsonElement>

    @GET("/api/abonnements/alertes-expiration")
    suspend fun alertesExpiration(
        @Query("dansLesJours") dansLesJours: Long? = null
    ): Response<JsonElement>

    @GET("/api/abonnements/admin/souscriptions")
    suspend fun listerAdmin1(
        @Query("statut") statut: String? = null
    ): Response<JsonElement>

    @DELETE("/api/opportunites/rappels/{opportuniteId}")
    suspend fun supprimer11(
        @Path("opportuniteId") opportuniteId: Long
    ): Response<Unit>

    @DELETE("/api/entreprises/me/justificatifs/{id}")
    suspend fun supprimerJustificatif(
        @Path("id") id: Long
    ): Response<Unit>

}
