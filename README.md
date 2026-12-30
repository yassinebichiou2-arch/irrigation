# Irrigation par capteurs et seuils

Sujet 1. Application microservices Spring Boot / Spring Cloud et Angular.

**Filière : À COMPLÉTER. Contrat de personnalisation : À COMPLÉTER.**

## État d'avancement

- [x] Étape 1 : Config Server, Eureka, service Capteurs
- [x] Étape 2 : service Irrigation, OpenFeign, seuils avec hystérésis
- [x] Étape 3 : RabbitMQ (JSON versionné, idempotence, retry, DLQ)
- [x] Étape 4 : Resilience4j et scénario « Capteurs indisponible »
- [x] Étape 5 : Gateway et filtre personnalisé
- [x] Étape 6 : front-end Angular
- [ ] Étape 7 : Dockerfiles et docker-compose
- [ ] Étape 8 : Kubernetes, HPA et déploiement cloud

## Services

| Service | Port | Rôle |
|---|---|---|
| config-server | 8888 | Distribue la configuration (dépôt `irrigation-config-repo`) |
| eureka-server | 8761 | Annuaire des services |
| capteurs-service | 8081 | Capteurs et mesures (base `capteurs_db`) |
| irrigation-service | 8082 | Parcelles et arrosages (base `irrigation_db`) |
| gateway-service | 8080 | Point d'entrée unique |

## Lancer en local

Prérequis : JDK 17 ou plus, MySQL et RabbitMQ démarrés, par exemple avec Docker :

```powershell
docker run -d --name mysql-irrigation -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root -v mysql-irrigation-data:/var/lib/mysql mysql:8.4
docker run -d --name rabbitmq-irrigation -p 5672:5672 -p 15672:15672 rabbitmq:4-management
# les fois suivantes : docker start mysql-irrigation rabbitmq-irrigation
```

 Les dossiers `irrigation` et
`irrigation-config-repo` doivent être côte à côte.

Un terminal PowerShell par service, dans cet ordre, en attendant « Started ... » à chaque fois :

```powershell
# 1. config-server : le profil "native" lit le dossier local
cd config-server
$env:SPRING_PROFILES_ACTIVE="native"
.\mvnw.cmd spring-boot:run

# 2. eureka-server
cd eureka-server
.\mvnw.cmd spring-boot:run

# 3. capteurs-service
cd capteurs-service
$env:CAPTEURS_DB_PASSWORD="votre-mot-de-passe-mysql"
.\mvnw.cmd spring-boot:run

# 4. irrigation-service
cd irrigation-service
$env:IRRIGATION_DB_PASSWORD="votre-mot-de-passe-mysql"
.\mvnw.cmd spring-boot:run

# 5. gateway-service
cd gateway-service
.\mvnw.cmd spring-boot:run
```

Au démarrage de config-server, des erreurs de connexion à Eureka sont normales :
Eureka n'est pas encore lancé et l'enregistrement est réessayé.

Sans le profil `native`, config-server lit le dépôt GitHub indiqué dans son
`application.properties` (modifiable avec `CONFIG_REPO_URI`).

## Vérifier

- http://localhost:8888/capteurs-service/default : la configuration du service
- http://localhost:8761 : CONFIG-SERVER, CAPTEURS-SERVICE, IRRIGATION-SERVICE et GATEWAY-SERVICE sont « UP »
- `requetes.http` : exemples d'appels REST

Tests : `.\mvnw.cmd test` dans chaque service (ni MySQL ni Eureka nécessaires).

## Gateway

Le front-end n'appelle que la Gateway (http://localhost:8080). Les routes sont dans
`irrigation-config-repo/gateway-service.properties`.

| Chemin | Service |
|---|---|
| `/api/capteurs/**` | capteurs-service |
| `/api/parcelles/**`, `/api/resilience/**` | irrigation-service |

Filtre personnalisé `JournalisationFilter` : ajoute l'en-tête `X-Correlation-Id` à la requête et à
la réponse, et écrit dans les logs la méthode, le chemin, le statut et la durée.

## Front-end Angular

Dossier `front-end` (Angular 22). Il n'appelle que la Gateway : les URL commencent par `/api`,
et `proxy.conf.json` les envoie vers http://localhost:8080 en développement.

- Tableau de bord : dernières mesures (actualisées toutes les 5 s), arrosages, état du circuit breaker
- Capteurs : gestion, envoi et historique des mesures
- Parcelles : gestion, seuils et historique des arrosages

Prérequis : Node.js 22.22.3 ou plus (22.x), ou 24.15 ou plus (24.x).

```powershell
cd front-end
npm install
npm start
```

Puis ouvrir http://localhost:4200. Tests : `npm test -- --watch=false`.

## API Capteurs

| Méthode | URL | Rôle |
|---|---|---|
| GET, POST | `/api/capteurs` | Lister, créer |
| GET, PUT, DELETE | `/api/capteurs/{id}` | Lire, modifier, supprimer |
| POST | `/api/capteurs/{id}/mesures` | Enregistrer une mesure |
| GET | `/api/capteurs/{id}/mesures` | 50 dernières mesures |
| GET | `/api/capteurs/{id}/mesures/derniere` | Dernière mesure |

## API Irrigation

| Méthode | URL | Rôle |
|---|---|---|
| GET, POST | `/api/parcelles` | Lister, créer |
| GET, PUT, DELETE | `/api/parcelles/{id}` | Lire, modifier, supprimer |
| GET | `/api/parcelles/{id}/mesure` | Dernière mesure, lue dans Capteurs |
| POST | `/api/parcelles/{id}/evaluer` | Lire la mesure et décider |
| GET | `/api/parcelles/{id}/actions` | Historique des arrosages |
| GET | `/api/resilience` | État du circuit breaker |

## Flux synchrone

`irrigation-service` appelle `capteurs-service` avec OpenFeign, par son nom Eureka :
`GET /api/capteurs/{id}/mesures/derniere`.

## Scénario de résilience : Capteurs indisponible

Protection de l'appel OpenFeign (réglages dans `irrigation-config-repo/irrigation-service.properties`) :

| Mécanisme | Réglage |
|---|---|
| Timeout (OpenFeign) | 2 s pour la connexion, 3 s pour la réponse |
| Retry | 3 essais au maximum, 500 ms entre deux |
| Circuit breaker | s'ouvre à 50 % d'échecs (3 appels au moins), pendant 20 s |
| Fallback | dernière mesure connue, si elle a moins de 10 minutes |

Démonstration :

1. Envoyer une mesure, puis `POST /api/parcelles/1/evaluer` : `source` vaut `CAPTEURS`.
2. Arrêter `capteurs-service`.
3. Évaluer de nouveau : `source` vaut `DERNIERE_CONNUE`.
4. `GET /api/resilience` : le circuit est `OPEN`, Irrigation n'appelle plus Capteurs.
5. Relancer `capteurs-service` : après un essai réussi (`HALF_OPEN`), le circuit repasse à `CLOSED`.

Si la dernière mesure est trop ancienne ou inconnue, l'API répond 503 et ne décide rien.
La durée de validité se change avec la variable d'environnement `VALIDITE_MESURE`.

## Flux asynchrone

Capteurs publie chaque mesure enregistrée ; Irrigation la consomme et décide automatiquement.

| Élément | Nom |
|---|---|
| Exchange (topic) | `irrigation.mesures.exchange` |
| Clé de routage | `mesure.enregistree.v1` |
| Queue | `irrigation.mesures.queue` |
| Exchange des échecs | `irrigation.mesures.dlx` |
| Dead-letter queue | `irrigation.mesures.dlq` |

Message JSON `MesureEnregistree`, version 1 :

```json
{
  "eventId": "b3c1...",
  "version": 1,
  "mesureId": 12,
  "capteurId": 1,
  "valeur": 27.5,
  "unite": "%",
  "dateMesure": "2026-12-29T21:36:47Z"
}
```

- **Idempotence** : `eventId` est enregistré dans la table `evenement_traite`, dans la même
  transaction que la décision. Un message reçu deux fois n'est traité qu'une fois.
- **Retry puis DLQ** : 3 tentatives au total, puis le message part dans la DLQ.
- **RabbitMQ arrêté** : la mesure est quand même enregistrée, mais son événement n'est pas envoyé.
  `POST /api/parcelles/{id}/evaluer` permet de rattraper la décision.

**Événement propre à la filière : À COMPLÉTER.**

## Décision par seuils avec hystérésis

| Humidité | Arrosage arrêté | Arrosage en cours |
|---|---|---|
| < min | démarrage | on continue |
| entre min et max | rien | on continue |
| >= max | rien | arrêt |

À l'arrêt : `duree` en secondes, `volumeEau` (litres) = débit x superficie x durée en minutes.
Le débit se règle dans `irrigation-config-repo/irrigation-service.properties`.
