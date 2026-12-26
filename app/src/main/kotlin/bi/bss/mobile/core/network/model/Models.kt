package bi.bss.mobile.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Mod?les g?n?r?s depuis bss-openapi.json (OpenAPI 3.1).
 * Ne pas ajouter de logique m?tier ici.
 */

@Serializable
enum class ServiceReponseStatut {
    @SerialName("BROUILLON")
    BROUILLON,
    @SerialName("PUBLIE")
    PUBLIE,
    @SerialName("ARCHIVE")
    ARCHIVE,
    @SerialName("SUSPENDU")
    SUSPENDU
}

@Serializable
enum class RoleReponseCode {
    @SerialName("SUPER_ADMINISTRATEUR")
    SUPER_ADMINISTRATEUR,
    @SerialName("PUBLIC_AGENT")
    PUBLIC_AGENT,
    @SerialName("ENTREPRISE")
    ENTREPRISE,
    @SerialName("CITOYEN")
    CITOYEN
}

@Serializable
enum class ProcedureReponseStatut {
    @SerialName("BROUILLON")
    BROUILLON,
    @SerialName("PUBLIE")
    PUBLIE,
    @SerialName("ARCHIVE")
    ARCHIVE
}

@Serializable
enum class PreferenceRequeteCanal {
    @SerialName("APPLICATION")
    APPLICATION,
    @SerialName("EMAIL")
    EMAIL,
    @SerialName("SMS")
    SMS,
    @SerialName("PUSH")
    PUSH
}

@Serializable
enum class PreferenceReponseCanal {
    @SerialName("APPLICATION")
    APPLICATION,
    @SerialName("EMAIL")
    EMAIL,
    @SerialName("SMS")
    SMS,
    @SerialName("PUSH")
    PUSH
}

@Serializable
enum class ProduitResponseStatut {
    @SerialName("BROUILLON")
    BROUILLON,
    @SerialName("PUBLIE")
    PUBLIE,
    @SerialName("MASQUE")
    MASQUE,
    @SerialName("SUPPRIME")
    SUPPRIME
}

@Serializable
enum class InstitutionRequeteStatut {
    @SerialName("ACTIF")
    ACTIF,
    @SerialName("INACTIF")
    INACTIF,
    @SerialName("SUSPENDU")
    SUSPENDU
}

@Serializable
enum class InstitutionReponseStatut {
    @SerialName("ACTIF")
    ACTIF,
    @SerialName("INACTIF")
    INACTIF,
    @SerialName("SUSPENDU")
    SUSPENDU
}

@Serializable
enum class InformationRequeteStatut {
    @SerialName("BROUILLON")
    BROUILLON,
    @SerialName("PUBLIE")
    PUBLIE,
    @SerialName("ARCHIVE")
    ARCHIVE
}

@Serializable
enum class InformationReponseStatut {
    @SerialName("BROUILLON")
    BROUILLON,
    @SerialName("PUBLIE")
    PUBLIE,
    @SerialName("ARCHIVE")
    ARCHIVE
}

@Serializable
enum class HoraireRequeteJour {
    @SerialName("LUNDI")
    LUNDI,
    @SerialName("MARDI")
    MARDI,
    @SerialName("MERCREDI")
    MERCREDI,
    @SerialName("JEUDI")
    JEUDI,
    @SerialName("VENDREDI")
    VENDREDI,
    @SerialName("SAMEDI")
    SAMEDI,
    @SerialName("DIMANCHE")
    DIMANCHE
}

@Serializable
enum class HoraireReponseJour {
    @SerialName("LUNDI")
    LUNDI,
    @SerialName("MARDI")
    MARDI,
    @SerialName("MERCREDI")
    MERCREDI,
    @SerialName("JEUDI")
    JEUDI,
    @SerialName("VENDREDI")
    VENDREDI,
    @SerialName("SAMEDI")
    SAMEDI,
    @SerialName("DIMANCHE")
    DIMANCHE
}

@Serializable
enum class ProfilEntrepriseReponseStatutVerification {
    @SerialName("EN_ATTENTE")
    EN_ATTENTE,
    @SerialName("EN_EXAMEN")
    EN_EXAMEN,
    @SerialName("VERIFIEE")
    VERIFIEE,
    @SerialName("REJETEE")
    REJETEE,
    @SerialName("SUSPENDUE")
    SUSPENDUE
}

@Serializable
enum class EntrepriseResponseStatutVerification {
    @SerialName("EN_ATTENTE")
    EN_ATTENTE,
    @SerialName("EN_EXAMEN")
    EN_EXAMEN,
    @SerialName("VERIFIEE")
    VERIFIEE,
    @SerialName("REJETEE")
    REJETEE,
    @SerialName("SUSPENDUE")
    SUSPENDUE
}

@Serializable
enum class ContactRequeteTypeContact {
    @SerialName("TELEPHONE")
    TELEPHONE,
    @SerialName("EMAIL")
    EMAIL,
    @SerialName("ADRESSE")
    ADRESSE,
    @SerialName("AUTRE")
    AUTRE
}

@Serializable
enum class ContactReponseTypeContact {
    @SerialName("TELEPHONE")
    TELEPHONE,
    @SerialName("EMAIL")
    EMAIL,
    @SerialName("ADRESSE")
    ADRESSE,
    @SerialName("AUTRE")
    AUTRE
}

@Serializable
enum class PageReponseStatut {
    @SerialName("BROUILLON")
    BROUILLON,
    @SerialName("PUBLIE")
    PUBLIE,
    @SerialName("ARCHIVE")
    ARCHIVE
}

@Serializable
enum class CompetenceRequeteNiveau {
    @SerialName("DEBUTANT")
    DEBUTANT,
    @SerialName("INTERMEDIAIRE")
    INTERMEDIAIRE,
    @SerialName("AVANCE")
    AVANCE,
    @SerialName("EXPERT")
    EXPERT
}

@Serializable
enum class CompetenceReponseNiveau {
    @SerialName("DEBUTANT")
    DEBUTANT,
    @SerialName("INTERMEDIAIRE")
    INTERMEDIAIRE,
    @SerialName("AVANCE")
    AVANCE,
    @SerialName("EXPERT")
    EXPERT
}

@Serializable
enum class UtilisateurReponseStatutCompte {
    @SerialName("ACTIF")
    ACTIF,
    @SerialName("SUSPENDU")
    SUSPENDU,
    @SerialName("DESACTIVE")
    DESACTIVE,
    @SerialName("SUPPRIME")
    SUPPRIME
}

@Serializable
enum class ProfilReponseStatutProfessionnel {
    @SerialName("ACTIF")
    ACTIF,
    @SerialName("SUSPENDU")
    SUSPENDU
}

@Serializable
enum class DemandeVerificationResponseStatut {
    @SerialName("PENDING")
    PENDING,
    @SerialName("UNDER_REVIEW")
    UNDER_REVIEW,
    @SerialName("ADDITIONAL_INFORMATION_REQUIRED")
    ADDITIONAL_INFORMATION_REQUIRED,
    @SerialName("VERIFIED")
    VERIFIED,
    @SerialName("REJECTED")
    REJECTED,
    @SerialName("SUSPENDED")
    SUSPENDED
}

@Serializable
enum class DeciderDemandeVerificationRequestDecision {
    @SerialName("APPROUVEE")
    APPROUVEE,
    @SerialName("REJETEE")
    REJETEE,
    @SerialName("SUSPENDUE")
    SUSPENDUE,
    @SerialName("DEMANDE_COMPLEMENTS")
    DEMANDE_COMPLEMENTS
}

@Serializable
enum class RegleAccesRequeteAction {
    @SerialName("CONSULTER")
    CONSULTER,
    @SerialName("MODIFIER")
    MODIFIER,
    @SerialName("SUPPRIMER")
    SUPPRIMER,
    @SerialName("TELECHARGER")
    TELECHARGER
}

@Serializable
enum class RegleAccesReponseRoleCode {
    @SerialName("SUPER_ADMINISTRATEUR")
    SUPER_ADMINISTRATEUR,
    @SerialName("PUBLIC_AGENT")
    PUBLIC_AGENT,
    @SerialName("ENTREPRISE")
    ENTREPRISE,
    @SerialName("CITOYEN")
    CITOYEN
}

@Serializable
enum class RegleAccesReponseAction {
    @SerialName("CONSULTER")
    CONSULTER,
    @SerialName("MODIFIER")
    MODIFIER,
    @SerialName("SUPPRIMER")
    SUPPRIMER,
    @SerialName("TELECHARGER")
    TELECHARGER
}

@Serializable
enum class UtilisateurStatutCompte {
    @SerialName("ACTIF")
    ACTIF,
    @SerialName("SUSPENDU")
    SUSPENDU,
    @SerialName("DESACTIVE")
    DESACTIVE,
    @SerialName("SUPPRIME")
    SUPPRIME
}

@Serializable
enum class ProduitStatut {
    @SerialName("BROUILLON")
    BROUILLON,
    @SerialName("PUBLIE")
    PUBLIE,
    @SerialName("MASQUE")
    MASQUE,
    @SerialName("SUPPRIME")
    SUPPRIME
}

@Serializable
enum class VerificationEntrepriseRequeteResultat {
    @SerialName("CONFORME")
    CONFORME,
    @SerialName("NON_CONFORME")
    NON_CONFORME,
    @SerialName("COMPLEMENT_REQUIS")
    COMPLEMENT_REQUIS
}

@Serializable
enum class DecisionEntrepriseRequeteDecision {
    @SerialName("APPROUVEE")
    APPROUVEE,
    @SerialName("REJETEE")
    REJETEE,
    @SerialName("SUSPENDUE")
    SUSPENDUE
}

@Serializable
enum class DocumentReponseStatut {
    @SerialName("DISPONIBLE")
    DISPONIBLE,
    @SerialName("EN_COURS_ANALYSE")
    EN_COURS_ANALYSE,
    @SerialName("REJETE")
    REJETE,
    @SerialName("ARCHIVE")
    ARCHIVE
}

@Serializable
enum class DocumentReponseStatutAntivirus {
    @SerialName("NON_VERIFIE")
    NON_VERIFIE,
    @SerialName("SAIN")
    SAIN,
    @SerialName("INFECTE")
    INFECTE,
    @SerialName("INDISPONIBLE")
    INDISPONIBLE
}

@Serializable
enum class InscriptionUnifieeRequeteTypeCompte {
    @SerialName("CITOYEN")
    CITOYEN,
    @SerialName("ENTREPRISE")
    ENTREPRISE,
    @SerialName("PUBLIC_AGENT")
    PUBLIC_AGENT
}

@Serializable
enum class DemandeRequeteTypeDemande {
    @SerialName("QUESTION")
    QUESTION,
    @SerialName("RECLAMATION")
    RECLAMATION,
    @SerialName("SIGNALEMENT")
    SIGNALEMENT
}

@Serializable
enum class DemandeReponseTypeDemande {
    @SerialName("QUESTION")
    QUESTION,
    @SerialName("RECLAMATION")
    RECLAMATION,
    @SerialName("SIGNALEMENT")
    SIGNALEMENT
}

@Serializable
enum class DemandeReponseStatut {
    @SerialName("NOUVELLE")
    NOUVELLE,
    @SerialName("EN_ATTENTE")
    EN_ATTENTE,
    @SerialName("EN_COURS")
    EN_COURS,
    @SerialName("RESOLUE")
    RESOLUE,
    @SerialName("FERMEE")
    FERMEE
}

@Serializable
enum class VerificationRequeteResultat {
    @SerialName("CONFORME")
    CONFORME,
    @SerialName("NON_CONFORME")
    NON_CONFORME,
    @SerialName("COMPLEMENT_REQUIS")
    COMPLEMENT_REQUIS
}

@Serializable
enum class DecisionRequeteDecision {
    @SerialName("APPROUVEE")
    APPROUVEE,
    @SerialName("REJETEE")
    REJETEE,
    @SerialName("INFORMATIONS_COMPLEMENTAIRES_REQUISES")
    INFORMATIONS_COMPLEMENTAIRES_REQUISES
}

@Serializable
enum class StatutCompteRequeteStatut {
    @SerialName("ACTIF")
    ACTIF,
    @SerialName("SUSPENDU")
    SUSPENDU,
    @SerialName("DESACTIVE")
    DESACTIVE,
    @SerialName("SUPPRIME")
    SUPPRIME
}

@Serializable
enum class NotificationReponseCanal {
    @SerialName("APPLICATION")
    APPLICATION,
    @SerialName("EMAIL")
    EMAIL,
    @SerialName("SMS")
    SMS,
    @SerialName("PUSH")
    PUSH
}

@Serializable
enum class NotificationReponseStatut {
    @SerialName("EN_ATTENTE")
    EN_ATTENTE,
    @SerialName("ENVOYE")
    ENVOYE,
    @SerialName("ECHOUEE")
    ECHOUEE,
    @SerialName("LU")
    LU
}

@Serializable
enum class ChangementStatutRequeteStatut {
    @SerialName("NOUVELLE")
    NOUVELLE,
    @SerialName("EN_ATTENTE")
    EN_ATTENTE,
    @SerialName("EN_COURS")
    EN_COURS,
    @SerialName("RESOLUE")
    RESOLUE,
    @SerialName("FERMEE")
    FERMEE
}

@Serializable
enum class HistoriqueDecisionResponseDecision {
    @SerialName("APPROUVEE")
    APPROUVEE,
    @SerialName("REJETEE")
    REJETEE,
    @SerialName("SUSPENDUE")
    SUSPENDUE,
    @SerialName("DEMANDE_COMPLEMENTS")
    DEMANDE_COMPLEMENTS
}

@Serializable
enum class VersionReponseStatut {
    @SerialName("BROUILLON")
    BROUILLON,
    @SerialName("PUBLIE")
    PUBLIE,
    @SerialName("ARCHIVE")
    ARCHIVE
}

@Serializable
enum class OptionInscriptionType {
    @SerialName("CITOYEN")
    CITOYEN,
    @SerialName("ENTREPRISE")
    ENTREPRISE,
    @SerialName("PUBLIC_AGENT")
    PUBLIC_AGENT
}

@Serializable
enum class EvenementSecuriteReponseNiveauGravite {
    @SerialName("FAIBLE")
    FAIBLE,
    @SerialName("MOYEN")
    MOYEN,
    @SerialName("ELEVE")
    ELEVE,
    @SerialName("CRITIQUE")
    CRITIQUE
}

@Serializable
enum class JournalReponseRoleCode {
    @SerialName("SUPER_ADMINISTRATEUR")
    SUPER_ADMINISTRATEUR,
    @SerialName("PUBLIC_AGENT")
    PUBLIC_AGENT,
    @SerialName("ENTREPRISE")
    ENTREPRISE,
    @SerialName("CITOYEN")
    CITOYEN
}

@Serializable
enum class JournalReponseResultat {
    @SerialName("SUCCES")
    SUCCES,
    @SerialName("ECHEC")
    ECHEC,
    @SerialName("REFUSE")
    REFUSE
}

@Serializable
enum class HistoriqueReponseStatutNouveau {
    @SerialName("NOUVELLE")
    NOUVELLE,
    @SerialName("EN_ATTENTE")
    EN_ATTENTE,
    @SerialName("EN_COURS")
    EN_COURS,
    @SerialName("RESOLUE")
    RESOLUE,
    @SerialName("FERMEE")
    FERMEE
}

@Serializable
data class ServiceRequete(
    @SerialName("institutionId")
    val institutionId: Long,
    @SerialName("categorieId")
    val categorieId: Long? = null,
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("conditionsAcces")
    val conditionsAcces: String? = null,
    @SerialName("cout")
    val cout: Double? = null,
    @SerialName("devise")
    val devise: String? = null,
    @SerialName("localisationId")
    val localisationId: Long? = null,
    @SerialName("lienOfficiel")
    val lienOfficiel: String? = null
)

@Serializable
data class ServiceReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("institutionId")
    val institutionId: Long? = null,
    @SerialName("institutionNom")
    val institutionNom: String? = null,
    @SerialName("categorieId")
    val categorieId: Long? = null,
    @SerialName("categorieLibelle")
    val categorieLibelle: String? = null,
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("conditionsAcces")
    val conditionsAcces: String? = null,
    @SerialName("cout")
    val cout: Double? = null,
    @SerialName("devise")
    val devise: String? = null,
    @SerialName("localisationId")
    val localisationId: Long? = null,
    @SerialName("lienOfficiel")
    val lienOfficiel: String? = null,
    @SerialName("statut")
    val statut: ServiceReponseStatut? = null,
    @SerialName("datePublication")
    val datePublication: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class AssignationPermissionsRequete(
    @SerialName("permissions")
    val permissions: List<String>
)

@Serializable
data class RoleReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: RoleReponseCode? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("permissions")
    val permissions: List<String>? = null
)

@Serializable
data class ProcedureRequete(
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("delaiTraitement")
    val delaiTraitement: String? = null,
    @SerialName("cout")
    val cout: Double? = null,
    @SerialName("devise")
    val devise: String? = null
)

@Serializable
data class ProcedureReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("serviceId")
    val serviceId: Long? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("delaiTraitement")
    val delaiTraitement: String? = null,
    @SerialName("cout")
    val cout: Double? = null,
    @SerialName("devise")
    val devise: String? = null,
    @SerialName("statut")
    val statut: ProcedureReponseStatut? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class PreferenceRequete(
    @SerialName("typeNotification")
    val typeNotification: String? = null,
    @SerialName("canal")
    val canal: PreferenceRequeteCanal,
    @SerialName("estActif")
    val estActif: Boolean
)

@Serializable
data class PreferenceReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("typeNotification")
    val typeNotification: String? = null,
    @SerialName("canal")
    val canal: PreferenceReponseCanal? = null,
    @SerialName("estActif")
    val estActif: Boolean? = null
)

@Serializable
data class MettreAJourProduitRequest(
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("prix")
    val prix: Double,
    @SerialName("devise")
    val devise: String? = null,
    @SerialName("quantiteDisponible")
    val quantiteDisponible: Int? = null,
    @SerialName("localisationTextuelle")
    val localisationTextuelle: String? = null,
    @SerialName("categorieId")
    val categorieId: Long? = null
)

@Serializable
data class ProduitResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("referencePublique")
    val referencePublique: String? = null,
    @SerialName("vendeurUtilisateurId")
    val vendeurUtilisateurId: Long? = null,
    @SerialName("categorieId")
    val categorieId: Long? = null,
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("prix")
    val prix: Double? = null,
    @SerialName("devise")
    val devise: String? = null,
    @SerialName("quantiteDisponible")
    val quantiteDisponible: Int? = null,
    @SerialName("localisationTextuelle")
    val localisationTextuelle: String? = null,
    @SerialName("statut")
    val statut: ProduitResponseStatut? = null,
    @SerialName("datePublication")
    val datePublication: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class PreferenceLangueRequete(
    @SerialName("codeLangue")
    val codeLangue: String? = null
)

@Serializable
data class PreferenceLangueReponse(
    @SerialName("langueCode")
    val langueCode: String? = null,
    @SerialName("libelle")
    val libelle: String? = null
)

@Serializable
data class InstitutionRequete(
    @SerialName("nomOfficiel")
    val nomOfficiel: String? = null,
    @SerialName("typeInstitution")
    val typeInstitution: String? = null,
    @SerialName("ministereRattachement")
    val ministereRattachement: String? = null,
    @SerialName("adresse")
    val adresse: String? = null,
    @SerialName("provinceId")
    val provinceId: Long? = null,
    @SerialName("communeId")
    val communeId: Long? = null,
    @SerialName("localisationId")
    val localisationId: Long? = null,
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("adresseEmail")
    val adresseEmail: String? = null,
    @SerialName("statut")
    val statut: InstitutionRequeteStatut? = null
)

@Serializable
data class InstitutionReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("nomOfficiel")
    val nomOfficiel: String? = null,
    @SerialName("typeInstitution")
    val typeInstitution: String? = null,
    @SerialName("ministereRattachement")
    val ministereRattachement: String? = null,
    @SerialName("adresse")
    val adresse: String? = null,
    @SerialName("provinceId")
    val provinceId: Long? = null,
    @SerialName("communeId")
    val communeId: Long? = null,
    @SerialName("localisationId")
    val localisationId: Long? = null,
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("adresseEmail")
    val adresseEmail: String? = null,
    @SerialName("statut")
    val statut: InstitutionReponseStatut? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class InformationRequete(
    @SerialName("institutionId")
    val institutionId: Long,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("contenu")
    val contenu: String? = null,
    @SerialName("typeInformation")
    val typeInformation: String? = null,
    @SerialName("statut")
    val statut: InformationRequeteStatut? = null
)

@Serializable
data class InformationReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("institutionId")
    val institutionId: Long? = null,
    @SerialName("institutionNom")
    val institutionNom: String? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("contenu")
    val contenu: String? = null,
    @SerialName("typeInformation")
    val typeInformation: String? = null,
    @SerialName("datePublication")
    val datePublication: String? = null,
    @SerialName("statut")
    val statut: InformationReponseStatut? = null,
    @SerialName("auteurUtilisateurId")
    val auteurUtilisateurId: Long? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class HoraireRequete(
    @SerialName("jour")
    val jour: HoraireRequeteJour,
    @SerialName("heureOuverture")
    val heureOuverture: String? = null,
    @SerialName("heureFermeture")
    val heureFermeture: String? = null,
    @SerialName("estFerme")
    val estFerme: Boolean? = null
)

@Serializable
data class HoraireReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("serviceId")
    val serviceId: Long? = null,
    @SerialName("jour")
    val jour: HoraireReponseJour? = null,
    @SerialName("heureOuverture")
    val heureOuverture: String? = null,
    @SerialName("heureFermeture")
    val heureFermeture: String? = null,
    @SerialName("estFerme")
    val estFerme: Boolean? = null
)

@Serializable
data class ExigenceRequete(
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("estObligatoire")
    val estObligatoire: Boolean? = null
)

@Serializable
data class ExigenceReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("procedureId")
    val procedureId: Long? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("estObligatoire")
    val estObligatoire: Boolean? = null
)

@Serializable
data class EtapeRequete(
    @SerialName("ordreAffichage")
    val ordreAffichage: Int,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null
)

@Serializable
data class EtapeReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("procedureId")
    val procedureId: Long? = null,
    @SerialName("ordreAffichage")
    val ordreAffichage: Int? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null
)

@Serializable
data class ProfilEntrepriseRequete(
    @SerialName("nomOfficiel")
    val nomOfficiel: String? = null,
    @SerialName("nomCommercial")
    val nomCommercial: String? = null,
    @SerialName("numeroEnregistrement")
    val numeroEnregistrement: String? = null,
    @SerialName("identifiantFiscal")
    val identifiantFiscal: String? = null,
    @SerialName("descriptionActivite")
    val descriptionActivite: String? = null,
    @SerialName("telephoneEntreprise")
    val telephoneEntreprise: String? = null,
    @SerialName("emailEntreprise")
    val emailEntreprise: String? = null,
    @SerialName("adresse")
    val adresse: String? = null,
    @SerialName("localisationId")
    val localisationId: Long? = null,
    @SerialName("documentLogoId")
    val documentLogoId: Long? = null
)

@Serializable
data class ProfilEntrepriseReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("utilisateurId")
    val utilisateurId: Long? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("nomOfficiel")
    val nomOfficiel: String? = null,
    @SerialName("nomCommercial")
    val nomCommercial: String? = null,
    @SerialName("numeroEnregistrement")
    val numeroEnregistrement: String? = null,
    @SerialName("identifiantFiscal")
    val identifiantFiscal: String? = null,
    @SerialName("descriptionActivite")
    val descriptionActivite: String? = null,
    @SerialName("telephoneEntreprise")
    val telephoneEntreprise: String? = null,
    @SerialName("emailEntreprise")
    val emailEntreprise: String? = null,
    @SerialName("adresse")
    val adresse: String? = null,
    @SerialName("localisationId")
    val localisationId: Long? = null,
    @SerialName("statutVerification")
    val statutVerification: ProfilEntrepriseReponseStatutVerification? = null,
    @SerialName("documentLogoId")
    val documentLogoId: Long? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class CreerOuMettreAJourEntrepriseRequest(
    @SerialName("nomOfficiel")
    val nomOfficiel: String? = null,
    @SerialName("nomCommercial")
    val nomCommercial: String? = null,
    @SerialName("numeroEnregistrement")
    val numeroEnregistrement: String? = null,
    @SerialName("identifiantFiscal")
    val identifiantFiscal: String? = null,
    @SerialName("descriptionActivite")
    val descriptionActivite: String? = null,
    @SerialName("telephoneEntreprise")
    val telephoneEntreprise: String? = null,
    @SerialName("emailEntreprise")
    val emailEntreprise: String? = null,
    @SerialName("adresse")
    val adresse: String? = null,
    @SerialName("localisationId")
    val localisationId: Long? = null
)

@Serializable
data class EntrepriseResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("utilisateurId")
    val utilisateurId: Long? = null,
    @SerialName("nomOfficiel")
    val nomOfficiel: String? = null,
    @SerialName("nomCommercial")
    val nomCommercial: String? = null,
    @SerialName("numeroEnregistrement")
    val numeroEnregistrement: String? = null,
    @SerialName("identifiantFiscal")
    val identifiantFiscal: String? = null,
    @SerialName("descriptionActivite")
    val descriptionActivite: String? = null,
    @SerialName("telephoneEntreprise")
    val telephoneEntreprise: String? = null,
    @SerialName("emailEntreprise")
    val emailEntreprise: String? = null,
    @SerialName("adresse")
    val adresse: String? = null,
    @SerialName("localisationId")
    val localisationId: Long? = null,
    @SerialName("statutVerification")
    val statutVerification: EntrepriseResponseStatutVerification? = null,
    @SerialName("documentLogoId")
    val documentLogoId: Long? = null,
    @SerialName("estSupprime")
    val estSupprime: Boolean? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class ContactRequete(
    @SerialName("typeContact")
    val typeContact: ContactRequeteTypeContact,
    @SerialName("valeur")
    val valeur: String? = null
)

@Serializable
data class ContactReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("serviceId")
    val serviceId: Long? = null,
    @SerialName("typeContact")
    val typeContact: ContactReponseTypeContact? = null,
    @SerialName("valeur")
    val valeur: String? = null
)

@Serializable
data class SectionRequete(
    @SerialName("code")
    val code: String? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("contenu")
    val contenu: String? = null,
    @SerialName("ordreAffichage")
    val ordreAffichage: Int? = null,
    @SerialName("estVisible")
    val estVisible: Boolean? = null
)

@Serializable
data class SectionReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("pageId")
    val pageId: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("contenu")
    val contenu: String? = null,
    @SerialName("ordreAffichage")
    val ordreAffichage: Int? = null,
    @SerialName("estVisible")
    val estVisible: Boolean? = null
)

@Serializable
data class PageRequete(
    @SerialName("code")
    val code: String? = null,
    @SerialName("titre")
    val titre: String? = null
)

@Serializable
data class PageReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("statut")
    val statut: PageReponseStatut? = null,
    @SerialName("datePublication")
    val datePublication: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class CarteRequete(
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("lien")
    val lien: String? = null,
    @SerialName("ordreAffichage")
    val ordreAffichage: Int? = null
)

@Serializable
data class CarteReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("sectionId")
    val sectionId: Long? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("lien")
    val lien: String? = null,
    @SerialName("ordreAffichage")
    val ordreAffichage: Int? = null
)

@Serializable
data class ProfilCitoyenRequete(
    @SerialName("prenom")
    val prenom: String? = null,
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("dateNaissance")
    val dateNaissance: String? = null,
    @SerialName("provinceId")
    val provinceId: Long? = null,
    @SerialName("communeId")
    val communeId: Long? = null,
    @SerialName("zoneId")
    val zoneId: Long? = null,
    @SerialName("collineId")
    val collineId: Long? = null,
    @SerialName("documentPhotoProfilId")
    val documentPhotoProfilId: Long? = null
)

@Serializable
data class ProfilCitoyenReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("utilisateurId")
    val utilisateurId: Long? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("prenom")
    val prenom: String? = null,
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("dateNaissance")
    val dateNaissance: String? = null,
    @SerialName("provinceId")
    val provinceId: Long? = null,
    @SerialName("communeId")
    val communeId: Long? = null,
    @SerialName("zoneId")
    val zoneId: Long? = null,
    @SerialName("collineId")
    val collineId: Long? = null,
    @SerialName("documentPhotoProfilId")
    val documentPhotoProfilId: Long? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class LocalisationCitoyenRequete(
    @SerialName("provinceId")
    val provinceId: Long? = null,
    @SerialName("communeId")
    val communeId: Long? = null,
    @SerialName("zoneId")
    val zoneId: Long? = null,
    @SerialName("collineId")
    val collineId: Long? = null
)

@Serializable
data class CompetenceRequete(
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("niveau")
    val niveau: CompetenceRequeteNiveau? = null
)

@Serializable
data class CompetenceReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("niveau")
    val niveau: CompetenceReponseNiveau? = null
)

@Serializable
data class ChangementMotDePasseRequete(
    @SerialName("ancienMotDePasse")
    val ancienMotDePasse: String? = null,
    @SerialName("nouveauMotDePasse")
    val nouveauMotDePasse: String? = null
)

@Serializable
data class MessageResponse(
    @SerialName("message")
    val message: String? = null
)

@Serializable
data class MiseAJourProfilRequete(
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("codeLangue")
    val codeLangue: String? = null
)

@Serializable
data class UtilisateurReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("referencePublique")
    val referencePublique: String? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("statutCompte")
    val statutCompte: UtilisateurReponseStatutCompte? = null,
    @SerialName("roles")
    val roles: List<String>? = null,
    @SerialName("emailVerifie")
    val emailVerifie: Boolean? = null,
    @SerialName("telephoneVerifie")
    val telephoneVerifie: Boolean? = null,
    @SerialName("codeLangue")
    val codeLangue: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class ProfilRequete(
    @SerialName("fonction")
    val fonction: String? = null,
    @SerialName("serviceDepartement")
    val serviceDepartement: String? = null,
    @SerialName("telephoneProfessionnel")
    val telephoneProfessionnel: String? = null,
    @SerialName("emailProfessionnel")
    val emailProfessionnel: String? = null
)

@Serializable
data class ProfilReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("utilisateurId")
    val utilisateurId: Long? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("institutionId")
    val institutionId: Long? = null,
    @SerialName("institutionNom")
    val institutionNom: String? = null,
    @SerialName("fonction")
    val fonction: String? = null,
    @SerialName("serviceDepartement")
    val serviceDepartement: String? = null,
    @SerialName("telephoneProfessionnel")
    val telephoneProfessionnel: String? = null,
    @SerialName("emailProfessionnel")
    val emailProfessionnel: String? = null,
    @SerialName("statutProfessionnel")
    val statutProfessionnel: ProfilReponseStatutProfessionnel? = null,
    @SerialName("dateRattachement")
    val dateRattachement: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class WebhookPayload(
    @SerialName("reference")
    val reference: String? = null,
    @SerialName("status")
    val status: String? = null
)

@Serializable
data class CreerDemandeVerificationRequest(
    @SerialName("note")
    val note: String? = null
)

@Serializable
data class DemandeVerificationResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("profilEntrepriseId")
    val profilEntrepriseId: Long? = null,
    @SerialName("statut")
    val statut: DemandeVerificationResponseStatut? = null,
    @SerialName("motifRejet")
    val motifRejet: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null,
    @SerialName("documentIds")
    val documentIds: List<Long>? = null
)

@Serializable
data class AttacherDocumentDemandeRequest(
    @SerialName("documentId")
    val documentId: Long,
    @SerialName("typePiece")
    val typePiece: String? = null
)

@Serializable
data class DeciderDemandeVerificationRequest(
    @SerialName("decision")
    val decision: DeciderDemandeVerificationRequestDecision,
    @SerialName("motif")
    val motif: String? = null
)

@Serializable
data class TypeDocumentRequete(
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null
)

@Serializable
data class TypeDocumentReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null
)

@Serializable
data class TraductionRequete(
    @SerialName("cle")
    val cle: String? = null,
    @SerialName("langueCode")
    val langueCode: String? = null,
    @SerialName("texte")
    val texte: String? = null,
    @SerialName("contexte")
    val contexte: String? = null
)

@Serializable
data class TraductionReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("cle")
    val cle: String? = null,
    @SerialName("langueCode")
    val langueCode: String? = null,
    @SerialName("texte")
    val texte: String? = null,
    @SerialName("contexte")
    val contexte: String? = null
)

@Serializable
data class SpecialiteProfessionnelleRequete(
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null
)

@Serializable
data class SpecialiteProfessionnelleReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null
)

@Serializable
data class RegleAccesRequete(
    @SerialName("typeDocumentId")
    val typeDocumentId: Long,
    @SerialName("roleId")
    val roleId: Long,
    @SerialName("institutionId")
    val institutionId: Long? = null,
    @SerialName("action")
    val action: RegleAccesRequeteAction,
    @SerialName("estAutorise")
    val estAutorise: Boolean? = null
)

@Serializable
data class RegleAccesReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("typeDocumentId")
    val typeDocumentId: Long? = null,
    @SerialName("roleId")
    val roleId: Long? = null,
    @SerialName("roleCode")
    val roleCode: RegleAccesReponseRoleCode? = null,
    @SerialName("institutionId")
    val institutionId: Long? = null,
    @SerialName("action")
    val action: RegleAccesReponseAction? = null,
    @SerialName("estAutorise")
    val estAutorise: Boolean? = null
)

@Serializable
data class DocumentServiceRequete(
    @SerialName("documentId")
    val documentId: Long,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("estObligatoire")
    val estObligatoire: Boolean? = null
)

@Serializable
data class DocumentServiceReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("procedureId")
    val procedureId: Long? = null,
    @SerialName("documentId")
    val documentId: Long? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("estObligatoire")
    val estObligatoire: Boolean? = null
)

@Serializable
data class PaymentInitiateRequest(
    @SerialName("orderId")
    val orderId: Long,
    @SerialName("phoneNumber")
    val phoneNumber: String? = null,
    @SerialName("amount")
    val amount: Double
)

@Serializable
data class PaymentInitiateResponse(
    @SerialName("reference")
    val reference: String? = null,
    @SerialName("provider")
    val provider: String? = null,
    @SerialName("ussdCode")
    val ussdCode: String? = null,
    @SerialName("status")
    val status: String? = null
)

@Serializable
data class FormuleAbonnement(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("prixMensuel")
    val prixMensuel: Double? = null,
    @SerialName("devise")
    val devise: String? = null,
    @SerialName("dureeJours")
    val dureeJours: Int? = null,
    @SerialName("quotaProduits")
    val quotaProduits: Int? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("actif")
    val actif: Boolean? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class Souscription(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("utilisateur")
    val utilisateur: Utilisateur? = null,
    @SerialName("formule")
    val formule: FormuleAbonnement? = null,
    @SerialName("statut")
    val statut: String? = null,
    @SerialName("dateDebut")
    val dateDebut: String? = null,
    @SerialName("dateFin")
    val dateFin: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class TransactionPaiement(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("referenceInterne")
    val referenceInterne: String? = null,
    @SerialName("referenceExterne")
    val referenceExterne: String? = null,
    @SerialName("utilisateur")
    val utilisateur: Utilisateur? = null,
    @SerialName("souscription")
    val souscription: Souscription? = null,
    @SerialName("montant")
    val montant: Double? = null,
    @SerialName("devise")
    val devise: String? = null,
    @SerialName("prestataire")
    val prestataire: String? = null,
    @SerialName("statut")
    val statut: String? = null,
    @SerialName("payloadWebhook")
    val payloadWebhook: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class Utilisateur(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("referencePublique")
    val referencePublique: String? = null,
    @SerialName("adresseEmail")
    val adresseEmail: String? = null,
    @SerialName("motDePasse")
    val motDePasse: String? = null,
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("statutCompte")
    val statutCompte: UtilisateurStatutCompte? = null,
    @SerialName("estSupprime")
    val estSupprime: Boolean? = null,
    @SerialName("dateSuppression")
    val dateSuppression: String? = null,
    @SerialName("supprimePar")
    val supprimePar: Long? = null,
    @SerialName("creePar")
    val creePar: Long? = null,
    @SerialName("modifiePar")
    val modifiePar: Long? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class WebhookPaiementRequest(
    @SerialName("referenceInterne")
    val referenceInterne: String? = null,
    @SerialName("referenceExterne")
    val referenceExterne: String? = null,
    @SerialName("statut")
    val statut: String? = null,
    @SerialName("message")
    val message: String? = null
)

@Serializable
data class InitierPaiementRequest(
    @SerialName("souscriptionId")
    val souscriptionId: Long,
    @SerialName("canal")
    val canal: String? = null,
    @SerialName("montant")
    val montant: Double,
    @SerialName("devise")
    val devise: String? = null,
    @SerialName("referenceExterne")
    val referenceExterne: String? = null
)

@Serializable
data class CreerOpportuniteRequest(
    @SerialName("typeOpportunite")
    val typeOpportunite: String? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("organisationNom")
    val organisationNom: String? = null,
    @SerialName("localisationTextuelle")
    val localisationTextuelle: String? = null,
    @SerialName("categorieId")
    val categorieId: Long? = null,
    @SerialName("dateLimite")
    val dateLimite: String? = null
)

@Serializable
data class OpportuniteResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("referencePublique")
    val referencePublique: String? = null,
    @SerialName("typeOpportunite")
    val typeOpportunite: String? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("organisationNom")
    val organisationNom: String? = null,
    @SerialName("localisationTextuelle")
    val localisationTextuelle: String? = null,
    @SerialName("categorieId")
    val categorieId: Long? = null,
    @SerialName("statut")
    val statut: String? = null,
    @SerialName("datePublication")
    val datePublication: String? = null,
    @SerialName("dateLimite")
    val dateLimite: String? = null
)

@Serializable
data class CreerCandidatureRequest(
    @SerialName("opportuniteId")
    val opportuniteId: Long,
    @SerialName("message")
    val message: String? = null
)

@Serializable
data class CandidatureOpportunite(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("opportunite")
    val opportunite: Opportunite? = null,
    @SerialName("candidat")
    val candidat: Utilisateur? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("statut")
    val statut: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class CategorieOpportunite(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("actif")
    val actif: Boolean? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class Opportunite(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("referencePublique")
    val referencePublique: String? = null,
    @SerialName("categorie")
    val categorie: CategorieOpportunite? = null,
    @SerialName("publiePar")
    val publiePar: Utilisateur? = null,
    @SerialName("typeOpportunite")
    val typeOpportunite: String? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("organisationNom")
    val organisationNom: String? = null,
    @SerialName("localisationTextuelle")
    val localisationTextuelle: String? = null,
    @SerialName("datePublication")
    val datePublication: String? = null,
    @SerialName("dateLimite")
    val dateLimite: String? = null,
    @SerialName("statut")
    val statut: String? = null,
    @SerialName("estSupprimeLogique")
    val estSupprimeLogique: Boolean? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class CreerProduitRequest(
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("prix")
    val prix: Double,
    @SerialName("devise")
    val devise: String? = null,
    @SerialName("quantiteDisponible")
    val quantiteDisponible: Int? = null,
    @SerialName("localisationTextuelle")
    val localisationTextuelle: String? = null,
    @SerialName("categorieId")
    val categorieId: Long? = null
)

@Serializable
data class CreerSignalementRequest(
    @SerialName("motif")
    val motif: String? = null,
    @SerialName("description")
    val description: String? = null
)

@Serializable
data class CategorieProduit(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("parent")
    val parent: CategorieProduit? = null,
    @SerialName("actif")
    val actif: Boolean? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class Produit(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("referencePublique")
    val referencePublique: String? = null,
    @SerialName("vendeurUtilisateur")
    val vendeurUtilisateur: Utilisateur? = null,
    @SerialName("categorie")
    val categorie: CategorieProduit? = null,
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("prix")
    val prix: Double? = null,
    @SerialName("devise")
    val devise: String? = null,
    @SerialName("quantiteDisponible")
    val quantiteDisponible: Int? = null,
    @SerialName("localisationTextuelle")
    val localisationTextuelle: String? = null,
    @SerialName("statut")
    val statut: ProduitStatut? = null,
    @SerialName("estSupprimeLogique")
    val estSupprimeLogique: Boolean? = null,
    @SerialName("datePublication")
    val datePublication: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null,
    @SerialName("creePar")
    val creePar: Long? = null,
    @SerialName("modifiePar")
    val modifiePar: Long? = null
)

@Serializable
data class SignalementProduit(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("produit")
    val produit: Produit? = null,
    @SerialName("signalePar")
    val signalePar: Utilisateur? = null,
    @SerialName("motif")
    val motif: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("statut")
    val statut: String? = null,
    @SerialName("traitePar")
    val traitePar: Utilisateur? = null,
    @SerialName("dateTraitement")
    val dateTraitement: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class AjouterImageProduitRequest(
    @SerialName("documentId")
    val documentId: Long,
    @SerialName("ordre")
    val ordre: Int? = null,
    @SerialName("principale")
    val principale: Boolean? = null
)

@Serializable
data class ImageProduitResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("documentId")
    val documentId: Long? = null,
    @SerialName("ordre")
    val ordre: Int? = null,
    @SerialName("principale")
    val principale: Boolean? = null
)

@Serializable
data class DeciderModerationRequest(
    @SerialName("action")
    val action: String? = null,
    @SerialName("commentaire")
    val commentaire: String? = null
)

@Serializable
data class DecisionModerationProduit(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("produit")
    val produit: Produit? = null,
    @SerialName("moderateur")
    val moderateur: Utilisateur? = null,
    @SerialName("decision")
    val decision: String? = null,
    @SerialName("motif")
    val motif: String? = null,
    @SerialName("dateDecision")
    val dateDecision: String? = null
)

@Serializable
data class AjouterFavoriRequest(
    @SerialName("produitId")
    val produitId: Long
)

@Serializable
data class CreerCategorieProduitRequest(
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("parentId")
    val parentId: Long? = null
)

@Serializable
data class CategorieProduitResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("parentId")
    val parentId: Long? = null,
    @SerialName("actif")
    val actif: Boolean? = null
)

@Serializable
data class LangueRequete(
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("estDefaut")
    val estDefaut: Boolean? = null
)

@Serializable
data class LangueReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("estDefaut")
    val estDefaut: Boolean? = null
)

@Serializable
data class ZoneRequete(
    @SerialName("communeId")
    val communeId: Long,
    @SerialName("code")
    val code: String? = null,
    @SerialName("nom")
    val nom: String? = null
)

@Serializable
data class ZoneReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("communeId")
    val communeId: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("nom")
    val nom: String? = null
)

@Serializable
data class ProvinceRequete(
    @SerialName("code")
    val code: String? = null,
    @SerialName("nom")
    val nom: String? = null
)

@Serializable
data class ProvinceReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("nom")
    val nom: String? = null
)

@Serializable
data class LocalisationRequete(
    @SerialName("provinceId")
    val provinceId: Long,
    @SerialName("communeId")
    val communeId: Long,
    @SerialName("zoneId")
    val zoneId: Long? = null,
    @SerialName("collineId")
    val collineId: Long? = null,
    @SerialName("adresse")
    val adresse: String? = null,
    @SerialName("complementAdresse")
    val complementAdresse: String? = null,
    @SerialName("latitude")
    val latitude: Double? = null,
    @SerialName("longitude")
    val longitude: Double? = null
)

@Serializable
data class LocalisationReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("provinceId")
    val provinceId: Long? = null,
    @SerialName("communeId")
    val communeId: Long? = null,
    @SerialName("zoneId")
    val zoneId: Long? = null,
    @SerialName("collineId")
    val collineId: Long? = null,
    @SerialName("adresse")
    val adresse: String? = null,
    @SerialName("complementAdresse")
    val complementAdresse: String? = null,
    @SerialName("latitude")
    val latitude: Double? = null,
    @SerialName("longitude")
    val longitude: Double? = null
)

@Serializable
data class CommuneRequete(
    @SerialName("provinceId")
    val provinceId: Long,
    @SerialName("code")
    val code: String? = null,
    @SerialName("nom")
    val nom: String? = null
)

@Serializable
data class CommuneReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("provinceId")
    val provinceId: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("nom")
    val nom: String? = null
)

@Serializable
data class CollineRequete(
    @SerialName("zoneId")
    val zoneId: Long,
    @SerialName("code")
    val code: String? = null,
    @SerialName("nom")
    val nom: String? = null
)

@Serializable
data class CollineReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("zoneId")
    val zoneId: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("nom")
    val nom: String? = null
)

@Serializable
data class VerificationEntrepriseRequete(
    @SerialName("resultat")
    val resultat: VerificationEntrepriseRequeteResultat,
    @SerialName("observations")
    val observations: String? = null
)

@Serializable
data class DecisionEntrepriseRequete(
    @SerialName("decision")
    val decision: DecisionEntrepriseRequeteDecision,
    @SerialName("motif")
    val motif: String? = null
)

@Serializable
data class AjouterZoneInterventionRequest(
    @SerialName("provinceId")
    val provinceId: Long? = null,
    @SerialName("communeId")
    val communeId: Long? = null,
    @SerialName("libelleZone")
    val libelleZone: String? = null
)

@Serializable
data class ZoneInterventionResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("provinceId")
    val provinceId: Long? = null,
    @SerialName("communeId")
    val communeId: Long? = null,
    @SerialName("libelleZone")
    val libelleZone: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class AjouterSpecialiteEntrepriseRequest(
    @SerialName("libelle")
    val libelle: String? = null
)

@Serializable
data class SpecialiteEntrepriseResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class AjouterActiviteEntrepriseRequest(
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("secteurActiviteId")
    val secteurActiviteId: Long? = null
)

@Serializable
data class ActiviteEntrepriseResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("secteurActiviteId")
    val secteurActiviteId: Long? = null,
    @SerialName("secteurActiviteLibelle")
    val secteurActiviteLibelle: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class DocumentReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("proprietaireUtilisateurId")
    val proprietaireUtilisateurId: Long? = null,
    @SerialName("typeDocumentId")
    val typeDocumentId: Long? = null,
    @SerialName("typeDocumentCode")
    val typeDocumentCode: String? = null,
    @SerialName("nomOriginal")
    val nomOriginal: String? = null,
    @SerialName("typeMime")
    val typeMime: String? = null,
    @SerialName("taille")
    val taille: Long? = null,
    @SerialName("empreinteSha256")
    val empreinteSha256: String? = null,
    @SerialName("statut")
    val statut: DocumentReponseStatut? = null,
    @SerialName("statutAntivirus")
    val statutAntivirus: DocumentReponseStatutAntivirus? = null,
    @SerialName("dateDepot")
    val dateDepot: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class MediaRequete(
    @SerialName("documentId")
    val documentId: Long,
    @SerialName("legende")
    val legende: String? = null,
    @SerialName("ordreAffichage")
    val ordreAffichage: Int? = null
)

@Serializable
data class MediaReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("documentId")
    val documentId: Long? = null,
    @SerialName("legende")
    val legende: String? = null,
    @SerialName("ordreAffichage")
    val ordreAffichage: Int? = null
)

@Serializable
data class SpecialiteRequete(
    @SerialName("specialiteId")
    val specialiteId: Long
)

@Serializable
data class SpecialiteReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("specialiteId")
    val specialiteId: Long? = null,
    @SerialName("libelle")
    val libelle: String? = null
)

@Serializable
data class CategorieRequete(
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null
)

@Serializable
data class CategorieReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("description")
    val description: String? = null
)

@Serializable
data class VerifierCodeRequete(
    @SerialName("code")
    val code: String? = null
)

@Serializable
data class ReinitialisationMotDePasseRequete(
    @SerialName("jeton")
    val jeton: String? = null,
    @SerialName("nouveauMotDePasse")
    val nouveauMotDePasse: String? = null
)

@Serializable
data class MotDePasseOublieRequete(
    @SerialName("email")
    val email: String? = null
)

@Serializable
data class InscriptionAgentPublicRequete(
    @SerialName("email")
    val email: String? = null,
    @SerialName("motDePasse")
    val motDePasse: String? = null,
    @SerialName("prenom")
    val prenom: String? = null,
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("institutionId")
    val institutionId: Long,
    @SerialName("fonction")
    val fonction: String? = null,
    @SerialName("serviceDepartement")
    val serviceDepartement: String? = null,
    @SerialName("telephoneProfessionnel")
    val telephoneProfessionnel: String? = null,
    @SerialName("emailProfessionnel")
    val emailProfessionnel: String? = null,
    @SerialName("responsabilites")
    val responsabilites: String? = null,
    @SerialName("codeLangue")
    val codeLangue: String? = null
)

@Serializable
data class InscriptionCitoyenRequete(
    @SerialName("email")
    val email: String? = null,
    @SerialName("motDePasse")
    val motDePasse: String? = null,
    @SerialName("prenom")
    val prenom: String? = null,
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("dateNaissance")
    val dateNaissance: String? = null,
    @SerialName("provinceId")
    val provinceId: Long? = null,
    @SerialName("communeId")
    val communeId: Long? = null,
    @SerialName("zoneId")
    val zoneId: Long? = null,
    @SerialName("collineId")
    val collineId: Long? = null,
    @SerialName("codeLangue")
    val codeLangue: String? = null
)

@Serializable
data class InscriptionEntrepriseRequete(
    @SerialName("email")
    val email: String? = null,
    @SerialName("motDePasse")
    val motDePasse: String? = null,
    @SerialName("nomOfficiel")
    val nomOfficiel: String? = null,
    @SerialName("nomCommercial")
    val nomCommercial: String? = null,
    @SerialName("numeroEnregistrement")
    val numeroEnregistrement: String? = null,
    @SerialName("identifiantFiscal")
    val identifiantFiscal: String? = null,
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("adresse")
    val adresse: String? = null,
    @SerialName("codeLangue")
    val codeLangue: String? = null
)

@Serializable
data class InscriptionUnifieeRequete(
    @SerialName("typeCompte")
    val typeCompte: InscriptionUnifieeRequeteTypeCompte,
    @SerialName("citoyen")
    val citoyen: InscriptionCitoyenRequete? = null,
    @SerialName("entreprise")
    val entreprise: InscriptionEntrepriseRequete? = null,
    @SerialName("agentPublic")
    val agentPublic: InscriptionAgentPublicRequete? = null
)

@Serializable
data class InscriptionReponse(
    @SerialName("utilisateur")
    val utilisateur: UtilisateurReponse? = null,
    @SerialName("demandeId")
    val demandeId: Long? = null,
    @SerialName("statutDemande")
    val statutDemande: String? = null
)

@Serializable
data class ConnexionRequete(
    @SerialName("email")
    val email: String? = null,
    @SerialName("motDePasse")
    val motDePasse: String? = null
)

@Serializable
data class JetonReponse(
    @SerialName("jeton")
    val jeton: String? = null,
    @SerialName("type")
    val type: String? = null,
    @SerialName("expiresDansSecondes")
    val expiresDansSecondes: Long? = null,
    @SerialName("utilisateur")
    val utilisateur: UtilisateurReponse? = null
)

@Serializable
data class DemandeRequete(
    @SerialName("typeDemande")
    val typeDemande: DemandeRequeteTypeDemande,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("institutionId")
    val institutionId: Long? = null
)

@Serializable
data class DemandeReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("reference")
    val reference: String? = null,
    @SerialName("utilisateurId")
    val utilisateurId: Long? = null,
    @SerialName("utilisateurEmail")
    val utilisateurEmail: String? = null,
    @SerialName("institutionId")
    val institutionId: Long? = null,
    @SerialName("institutionNom")
    val institutionNom: String? = null,
    @SerialName("typeDemande")
    val typeDemande: DemandeReponseTypeDemande? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("statut")
    val statut: DemandeReponseStatut? = null,
    @SerialName("dateCloture")
    val dateCloture: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class PieceJointeRequete(
    @SerialName("documentId")
    val documentId: Long,
    @SerialName("messageId")
    val messageId: Long? = null
)

@Serializable
data class PieceJointeReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("demandeId")
    val demandeId: Long? = null,
    @SerialName("messageId")
    val messageId: Long? = null,
    @SerialName("documentId")
    val documentId: Long? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class MessageRequete(
    @SerialName("contenu")
    val contenu: String? = null,
    @SerialName("estInterne")
    val estInterne: Boolean? = null
)

@Serializable
data class MessageReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("demandeId")
    val demandeId: Long? = null,
    @SerialName("auteurUtilisateurId")
    val auteurUtilisateurId: Long? = null,
    @SerialName("auteurEmail")
    val auteurEmail: String? = null,
    @SerialName("contenu")
    val contenu: String? = null,
    @SerialName("estInterne")
    val estInterne: Boolean? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class CreerAppelOffresRequest(
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("organismeNom")
    val organismeNom: String? = null,
    @SerialName("localisationTextuelle")
    val localisationTextuelle: String? = null,
    @SerialName("dateLimite")
    val dateLimite: String? = null
)

@Serializable
data class AppelOffresResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("referencePublique")
    val referencePublique: String? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("organismeNom")
    val organismeNom: String? = null,
    @SerialName("localisationTextuelle")
    val localisationTextuelle: String? = null,
    @SerialName("estOfficielPublic")
    val estOfficielPublic: Boolean? = null,
    @SerialName("statut")
    val statut: String? = null,
    @SerialName("datePublication")
    val datePublication: String? = null,
    @SerialName("dateLimite")
    val dateLimite: String? = null
)

@Serializable
data class VerificationRequete(
    @SerialName("resultat")
    val resultat: VerificationRequeteResultat,
    @SerialName("observations")
    val observations: String? = null
)

@Serializable
data class DecisionRequete(
    @SerialName("decision")
    val decision: DecisionRequeteDecision,
    @SerialName("motif")
    val motif: String? = null
)

@Serializable
data class DocumentDemandeRequete(
    @SerialName("documentId")
    val documentId: Long,
    @SerialName("typeJustificatif")
    val typeJustificatif: String? = null
)

@Serializable
data class DocumentDemandeReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("demandeId")
    val demandeId: Long? = null,
    @SerialName("documentId")
    val documentId: Long? = null,
    @SerialName("typeJustificatif")
    val typeJustificatif: String? = null
)

@Serializable
data class StatutCompteRequete(
    @SerialName("statut")
    val statut: StatutCompteRequeteStatut
)

@Serializable
data class NotificationReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("type")
    val type: String? = null,
    @SerialName("titre")
    val titre: String? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("canal")
    val canal: NotificationReponseCanal? = null,
    @SerialName("statut")
    val statut: NotificationReponseStatut? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateEnvoi")
    val dateEnvoi: String? = null,
    @SerialName("dateLecture")
    val dateLecture: String? = null
)

@Serializable
data class ChangementStatutRequete(
    @SerialName("statut")
    val statut: ChangementStatutRequeteStatut
)

@Serializable
data class HistoriqueDecisionResponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("demandeId")
    val demandeId: Long? = null,
    @SerialName("decideurUtilisateurId")
    val decideurUtilisateurId: Long? = null,
    @SerialName("decision")
    val decision: HistoriqueDecisionResponseDecision? = null,
    @SerialName("motif")
    val motif: String? = null,
    @SerialName("dateDecision")
    val dateDecision: String? = null
)

@Serializable
data class TableauDeBordResponse(
    @SerialName("totalProduitsPublies")
    val totalProduitsPublies: Long? = null,
    @SerialName("totalOpportunitesPubliees")
    val totalOpportunitesPubliees: Long? = null,
    @SerialName("totalAppelsOffresPublies")
    val totalAppelsOffresPublies: Long? = null
)

@Serializable
data class ProcedureDetailReponse(
    @SerialName("procedure")
    val procedure: ProcedureReponse? = null,
    @SerialName("etapes")
    val etapes: List<EtapeReponse>? = null,
    @SerialName("exigences")
    val exigences: List<ExigenceReponse>? = null,
    @SerialName("documents")
    val documents: List<DocumentServiceReponse>? = null
)

@Serializable
data class ServiceDetailReponse(
    @SerialName("service")
    val service: ServiceReponse? = null,
    @SerialName("procedures")
    val procedures: List<ProcedureDetailReponse>? = null,
    @SerialName("horaires")
    val horaires: List<HoraireReponse>? = null,
    @SerialName("contacts")
    val contacts: List<ContactReponse>? = null
)

@Serializable
data class Recommandation(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("utilisateur")
    val utilisateur: Utilisateur? = null,
    @SerialName("opportunite")
    val opportunite: Opportunite? = null,
    @SerialName("score")
    val score: Double? = null,
    @SerialName("explication")
    val explication: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class PageDetailReponse(
    @SerialName("page")
    val page: PageReponse? = null,
    @SerialName("sections")
    val sections: List<SectionDetailReponse>? = null
)

@Serializable
data class SectionDetailReponse(
    @SerialName("section")
    val section: SectionReponse? = null,
    @SerialName("cartes")
    val cartes: List<CarteReponse>? = null
)

@Serializable
data class PermissionReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("libelle")
    val libelle: String? = null,
    @SerialName("module")
    val module: String? = null
)

@Serializable
data class PaymentStatusResponse(
    @SerialName("reference")
    val reference: String? = null,
    @SerialName("status")
    val status: String? = null
)

@Serializable
data class Pageable(
    @SerialName("page")
    val page: Int? = null,
    @SerialName("size")
    val size: Int? = null,
    @SerialName("sort")
    val sort: List<String>? = null
)

@Serializable
data class PageOpportuniteResponse(
    @SerialName("totalPages")
    val totalPages: Int? = null,
    @SerialName("totalElements")
    val totalElements: Long? = null,
    @SerialName("pageable")
    val pageable: PageableObject? = null,
    @SerialName("numberOfElements")
    val numberOfElements: Int? = null,
    @SerialName("first")
    val first: Boolean? = null,
    @SerialName("last")
    val last: Boolean? = null,
    @SerialName("size")
    val size: Int? = null,
    @SerialName("content")
    val content: List<OpportuniteResponse>? = null,
    @SerialName("number")
    val number: Int? = null,
    @SerialName("sort")
    val sort: SortObject? = null,
    @SerialName("empty")
    val empty: Boolean? = null
)

@Serializable
data class PageableObject(
    @SerialName("unpaged")
    val unpaged: Boolean? = null,
    @SerialName("pageNumber")
    val pageNumber: Int? = null,
    @SerialName("paged")
    val paged: Boolean? = null,
    @SerialName("pageSize")
    val pageSize: Int? = null,
    @SerialName("offset")
    val offset: Long? = null,
    @SerialName("sort")
    val sort: SortObject? = null
)

@Serializable
data class SortObject(
    @SerialName("unsorted")
    val unsorted: Boolean? = null,
    @SerialName("sorted")
    val sorted: Boolean? = null,
    @SerialName("empty")
    val empty: Boolean? = null
)

@Serializable
data class CompteurReponse(
    @SerialName("nonLues")
    val nonLues: Long? = null
)

@Serializable
data class PageProduitResponse(
    @SerialName("totalPages")
    val totalPages: Int? = null,
    @SerialName("totalElements")
    val totalElements: Long? = null,
    @SerialName("pageable")
    val pageable: PageableObject? = null,
    @SerialName("numberOfElements")
    val numberOfElements: Int? = null,
    @SerialName("first")
    val first: Boolean? = null,
    @SerialName("last")
    val last: Boolean? = null,
    @SerialName("size")
    val size: Int? = null,
    @SerialName("content")
    val content: List<ProduitResponse>? = null,
    @SerialName("number")
    val number: Int? = null,
    @SerialName("sort")
    val sort: SortObject? = null,
    @SerialName("empty")
    val empty: Boolean? = null
)

@Serializable
data class FavoriProduit(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("utilisateur")
    val utilisateur: Utilisateur? = null,
    @SerialName("produit")
    val produit: Produit? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class Province(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class Commune(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("province")
    val province: Province? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("nom")
    val nom: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateModification")
    val dateModification: String? = null
)

@Serializable
data class VersionReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("pageId")
    val pageId: Long? = null,
    @SerialName("numero")
    val numero: Int? = null,
    @SerialName("statut")
    val statut: VersionReponseStatut? = null,
    @SerialName("estRestauree")
    val estRestauree: Boolean? = null,
    @SerialName("creePar")
    val creePar: Long? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null
)

@Serializable
data class SessionReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("adresseIp")
    val adresseIp: String? = null,
    @SerialName("appareil")
    val appareil: String? = null,
    @SerialName("dateCreation")
    val dateCreation: String? = null,
    @SerialName("dateExpiration")
    val dateExpiration: String? = null
)

@Serializable
data class OptionInscription(
    @SerialName("type")
    val type: OptionInscriptionType? = null,
    @SerialName("libelle")
    val libelle: String? = null
)

@Serializable
data class EvenementSecuriteReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("utilisateurId")
    val utilisateurId: Long? = null,
    @SerialName("typeEvenement")
    val typeEvenement: String? = null,
    @SerialName("niveauGravite")
    val niveauGravite: EvenementSecuriteReponseNiveauGravite? = null,
    @SerialName("adresseIp")
    val adresseIp: String? = null,
    @SerialName("appareil")
    val appareil: String? = null,
    @SerialName("detail")
    val detail: String? = null,
    @SerialName("dateEvenement")
    val dateEvenement: String? = null
)

@Serializable
data class JournalReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("utilisateurId")
    val utilisateurId: Long? = null,
    @SerialName("utilisateurEmail")
    val utilisateurEmail: String? = null,
    @SerialName("roleCode")
    val roleCode: JournalReponseRoleCode? = null,
    @SerialName("action")
    val action: String? = null,
    @SerialName("entite")
    val entite: String? = null,
    @SerialName("entiteId")
    val entiteId: Long? = null,
    @SerialName("adresseIp")
    val adresseIp: String? = null,
    @SerialName("appareil")
    val appareil: String? = null,
    @SerialName("resultat")
    val resultat: JournalReponseResultat? = null,
    @SerialName("dateAction")
    val dateAction: String? = null
)

@Serializable
data class EvenementAuditReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("utilisateurId")
    val utilisateurId: Long? = null,
    @SerialName("typeEvenement")
    val typeEvenement: String? = null,
    @SerialName("entite")
    val entite: String? = null,
    @SerialName("entiteId")
    val entiteId: Long? = null,
    @SerialName("dateEvenement")
    val dateEvenement: String? = null
)

@Serializable
data class DetailDemandeReponse(
    @SerialName("demande")
    val demande: DemandeReponse? = null,
    @SerialName("messages")
    val messages: List<MessageReponse>? = null,
    @SerialName("piecesJointes")
    val piecesJointes: List<PieceJointeReponse>? = null,
    @SerialName("historique")
    val historique: List<HistoriqueReponse>? = null
)

@Serializable
data class HistoriqueReponse(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("statutPrecedent")
    val statutPrecedent: String? = null,
    @SerialName("statutNouveau")
    val statutNouveau: HistoriqueReponseStatutNouveau? = null,
    @SerialName("utilisateurId")
    val utilisateurId: Long? = null,
    @SerialName("dateChangement")
    val dateChangement: String? = null
)

@Serializable
data class PageAppelOffresResponse(
    @SerialName("totalPages")
    val totalPages: Int? = null,
    @SerialName("totalElements")
    val totalElements: Long? = null,
    @SerialName("pageable")
    val pageable: PageableObject? = null,
    @SerialName("numberOfElements")
    val numberOfElements: Int? = null,
    @SerialName("first")
    val first: Boolean? = null,
    @SerialName("last")
    val last: Boolean? = null,
    @SerialName("size")
    val size: Int? = null,
    @SerialName("content")
    val content: List<AppelOffresResponse>? = null,
    @SerialName("number")
    val number: Int? = null,
    @SerialName("sort")
    val sort: SortObject? = null,
    @SerialName("empty")
    val empty: Boolean? = null
)