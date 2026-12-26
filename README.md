# BSS Mobile

Application Android native Kotlin + Jetpack Compose / Material 3 pour l'API backend BSS.

La source de vérité des contrats réseau est `bss-openapi.json` à la racine.

## Structure

```text
app/src/main/kotlin/bi/bss/mobile/
├── core/                  # primitives partagées, réseau, sécurité, design system, i18n
│   ├── common/            # AppResult/AppError, rôles et statuts
│   ├── di/                # modules Hilt
│   ├── network/           # ApiClient, intercepteur, DTO et interfaces Retrofit
│   └── security/          # TokenStore et SessionManager
├── data/                  # mappers DTO -> domaine et implémentations de repositories
├── domain/                # modèles, contrats repositories et use cases
├── feature/               # interfaces Compose par fonctionnalité
├── navigation/            # routes Compose
└── ui/theme/              # thème Material 3
```

Règles d'architecture :

- `domain` ne dépend ni d'Android ni de Retrofit.
- `data` dépend de `core/network` et implémente les repositories de `domain`.
- L'UI appelle les use cases via les ViewModels ; elle ne parle pas directement à Retrofit.
- Les rôles et statuts affichés proviennent du backend. `SUPER_ADMIN` n'est jamais proposé à l'inscription.
- Aucun accès direct à PostgreSQL et aucune URL d'API ajoutée hors contrat.

## Réseau et session

- Base URL configurée via `BuildConfig.BASE_URL`.
- Retrofit + OkHttp, avec kotlinx.serialization comme convertisseur JSON.
- Hilt fournit le client API, les dépôts et le ViewModel d'authentification.
- L'intercepteur joint le jeton d'accès aux requêtes protégées.
- Le jeton d'accès est conservé en mémoire ; le jeton de renouvellement, s'il est fourni par le backend, est chiffré avec Android Keystore.
- Le contrat OpenAPI actuel ne définit pas de renouvellement de jeton. L'application ne crée donc ni endpoint ni flux de renouvellement local.
- Les erreurs HTTP sont converties en `AppError`.
- Le journal HTTP est actif uniquement en debug et masque l'en-tête `Authorization`.

## Langues

Langues prises en charge par les ressources Android : français (`fr`), kirundi (`rn`), anglais (`en`) et kiswahili (`sw`). Le choix est proposé avant la première entrée et peut être modifié depuis l'accueil ou le profil. Après connexion, le code langue renvoyé par le backend est utilisé.

Les ressources existantes doivent être relues et validées comme traductions officielles avant publication.

## Dépendances principales

Versions centralisées dans `gradle/libs.versions.toml` : Kotlin, AGP, Compose, Navigation Compose, Hilt, Retrofit, kotlinx.serialization, OkHttp et Coroutines.

## Build local

```powershell
.\gradlew.bat :app:assembleDebug
```

APK : `app/build/outputs/apk/debug/app-debug.apk`.

Le workflow GitHub Actions exécute lint, tests unitaires, build debug, CodeQL, revue des dépendances sur pull request et scan Gitleaks. L'APK debug est conservé comme artefact CI.
