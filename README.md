# Rebel Alliance Mission Planner

API REST qui planifie les missions de l'Alliance rebelle : choisir une planète, un vaisseau
et un équipage, en respectant les règles métier.
Projet du module M1 Développement Java (SupDeVinci).

**Binôme :** Romain LE MOIGNE · Clarence DUGAIN

## Technologies

- Java 25
- Spring Boot 4.2 (Web MVC, Validation, RestClient)
- Jackson 3
- springdoc-openapi (Swagger)
- Maven

## Lancer

Prérequis : un JDK 25.

```bash
git clone https://github.com/Rom1lm/sdv-rebel-alliance-mission-planner-starter.git
cd sdv-rebel-alliance-mission-planner-starter
```

| | Windows | macOS / Linux (Maven installé) |
|---|---|---|
| Lancer l'application | `mvnw.cmd spring-boot:run` | `mvn spring-boot:run` |
| Lancer les tests | `mvnw.cmd clean test` | `mvn clean test` |

Ou depuis IntelliJ IDEA : lancer la classe `RebelAllianceMissionPlannerApplication`.

L'API écoute sur http://localhost:8080.
Documentation interactive (Swagger) : http://localhost:8080/swagger-ui.html

Par défaut, les vaisseaux viennent de SWAPI : une connexion Internet est nécessaire.
Sans connexion, passer `catalogue.source` à `local` (voir [Configuration](#configuration)).

Les tests n'ont **pas besoin du réseau** : ils utilisent le profil `test`
(`src/test/resources/application-test.yml`), qui garde les missions en mémoire et les vaisseaux en dur.

## Architecture

| Couche | Package | Rôle |
|---|---|---|
| Contrôleurs | `controler` | Routes HTTP, validation des requêtes, traduction des erreurs (`GestionnaireExceptions`) |
| DTO | `dto` | Objets échangés avec le client (`from()` convertit depuis le modèle) |
| DTO SWAPI | `dto.swapi` | Lecture des réponses de SWAPI et conversion en `Vaisseau` |
| Services | `service` | Règles métier (`MissionService`) et lecture du catalogue (`CatalogueService`) |
| Repositories | `repository` | Accès aux données : une interface, plusieurs implémentations choisies par configuration |
| Modèle | `model` | `Mission`, `Vaisseau`, `Planete`, `Personnage`, `StatutMission` |
| Exceptions | `exception` | Exceptions métier, chacune associée à un code HTTP |

| Interface | Implémentations | Choisie par |
|---|---|---|
| `MissionRepository` | `MissionRepositoryInMemory`, `MissionRepositoryFichier` | `stockage.type` |
| `VaisseauRepository` | `VaisseauRepositoryInMemory`, `VaisseauRepositorySwapi` | `catalogue.source` |
| `PlaneteRepository` | `PlaneteRepositoryInMemory` | — |
| `PersonnageRepository` | `PersonnageRepositoryInMemory` | — |

## Configuration

Tous les paramètres sont dans `src/main/resources/application.yml`.

| Paramètre | Valeurs possibles | Valeur actuelle | Rôle |
|---|---|---|---|
| `stockage.type` | `fichier` ou `memoire` | `fichier` | Où sont conservées les missions (`memoire` si absent) |
| `stockage.chemin` | un chemin | `data/missions.json` | Fichier des missions (quand `stockage.type = fichier`) |
| `mission.max-missions-en-cours` | un entier | `4` | Nombre maximal de missions en cours en même temps (R6) |
| `catalogue.source` | `api` ou `local` | `api` | Origine des vaisseaux : SWAPI ou liste en dur (`local` si absent) |
| `catalogue.swapi.url` | une URL | `https://swapi.dev/api` | Adresse de SWAPI |
| `spring.http.clients.connect-timeout` | une durée | `2s` | Délai maximal pour se connecter à SWAPI |
| `spring.http.clients.read-timeout` | une durée | `5s` | Délai maximal pour recevoir la réponse de SWAPI |

Un paramètre peut être changé **sans recompiler**, au lancement :

```bash
mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--stockage.type=memoire --catalogue.source=local"
```

Si swapi.dev est indisponible, il suffit de changer `catalogue.swapi.url`
(par exemple vers un clone local de SWAPI), ou de passer `catalogue.source` à `local`.

## Format du fichier de missions

Avec `stockage.type: fichier`, les missions sont enregistrées dans `data/missions.json` :

```json
{
  "missions" : [ {
    "id" : "e74b6fcf-8e3d-43e5-a78f-adb777fb8c92",
    "nom" : "Reconnaissance",
    "planete" : { "id" : 3, "nom" : "Yavin IV" },
    "vaisseau" : { "id" : 12, "nom" : "X-wing", "capacitePassagers" : 0 },
    "personnages" : [ { "id" : 1, "nom" : "Luke Skywalker" } ],
    "statut" : "EN_COURS"
  } ]
}
```

| Champ | Contenu |
|---|---|
| `missions` | La liste de toutes les missions |
| `id` | Identifiant (UUID) généré par le serveur |
| `nom` | Nom de la mission |
| `planete`, `vaisseau`, `personnages` | Copie des éléments du catalogue au moment de la création |
| `statut` | `EN_COURS` ou `TERMINEE` |

- **Fichier absent** : l'application démarre avec une liste vide, puis crée le fichier et son dossier
  à la première mission.
- **Fichier illisible** : une erreur indiquant le chemin du fichier est écrite dans les logs,
  et le client reçoit un 500 sans ce détail.
- Le dossier `data/` n'est **pas versionné** (voir `.gitignore`).

## API

| Verbe | URL | Description | Succès |
|---|---|---|---|
| GET | `/catalogue/planetes` | Lister les planètes | 200 |
| GET | `/catalogue/vaisseaux` | Lister les vaisseaux (SWAPI ou en dur) | 200 |
| GET | `/catalogue/personnages` | Lister les personnages | 200 |
| POST | `/missions` | Créer une mission | 201 + `Location` |
| GET | `/missions` | Lister les missions | 200 |
| GET | `/missions/{id}` | Consulter une mission | 200 |
| POST | `/missions/{id}/terminer` | Terminer une mission | 200 |

### Règles métier

| Règle | Description | Code si refusée |
|---|---|---|
| R1 | La planète, le vaisseau et les personnages existent dans le catalogue | 404 |
| R2 | L'équipage tient dans le vaisseau (au plus `capacitePassagers` + 1 pilote) | 422 |
| R3 | Un vaisseau n'est engagé que sur une seule mission en cours | 409 |
| R5 | Une mission ne peut être terminée qu'une fois | 409 |
| R6 | Au plus 4 missions en cours en même temps (paramétrable) | 409 |

### Exemples

```bash
# Consulter le catalogue
curl http://localhost:8080/catalogue/planetes
curl http://localhost:8080/catalogue/vaisseaux
curl http://localhost:8080/catalogue/personnages

# Créer une mission
curl -i -X POST http://localhost:8080/missions \
  -H "Content-Type: application/json" \
  -d '{"nom":"Reconnaissance","planeteId":3,"vaisseauId":12,"equipageIds":[1]}'

# Han Solo et Chewbacca sur le Millennium Falcon
curl -i -X POST http://localhost:8080/missions \
  -H "Content-Type: application/json" \
  -d '{"nom":"Course de Kessel","planeteId":1,"vaisseauId":10,"equipageIds":[14,13]}'

# Lister les missions
curl http://localhost:8080/missions

# Consulter une mission (remplacer {id} par l'identifiant reçu)
curl http://localhost:8080/missions/{id}

# Terminer une mission (le vaisseau redevient disponible)
curl -i -X POST http://localhost:8080/missions/{id}/terminer
```

### Erreurs

Toutes les erreurs ont le même format (`ProblemDetail`) :

```json
{ "type": "about:blank", "title": "Conflict", "status": 409, "detail": "Le vaisseau X-wing est déjà engagé sur la mission Reconnaissance" }
```

| Situation | Code |
|---|---|
| Requête invalide (nom vide, équipage vide, JSON illisible) | 400 |
| Mission, vaisseau, planète ou personnage introuvable | 404 |
| Vaisseau déjà engagé (R3), mission déjà terminée (R5), trop de missions en cours (R6) | 409 |
| Équipage trop nombreux (R2) | 422 |
| Erreur inattendue (le détail reste dans les logs) | 500 |
| SWAPI injoignable ou trop lent (l'URL n'est pas divulguée) | 503 |

### Scénario complet

```bash
# 1. Créer une mission avec le X-wing : noter l'id renvoyé
curl -i -X POST http://localhost:8080/missions \
  -H "Content-Type: application/json" \
  -d '{"nom":"Reconnaissance","planeteId":3,"vaisseauId":12,"equipageIds":[1]}'

# 2. Une seconde mission sur le X-wing est refusée : 409
curl -i -X POST http://localhost:8080/missions \
  -H "Content-Type: application/json" \
  -d '{"nom":"Renfort","planeteId":4,"vaisseauId":12,"equipageIds":[9]}'

# 3. Terminer la première mission
curl -i -X POST http://localhost:8080/missions/{id}/terminer

# 4. Le X-wing est de nouveau disponible : 201
curl -i -X POST http://localhost:8080/missions \
  -H "Content-Type: application/json" \
  -d '{"nom":"Renfort","planeteId":4,"vaisseauId":12,"equipageIds":[9]}'
```
