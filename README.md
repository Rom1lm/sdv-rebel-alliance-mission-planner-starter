# Rebel Alliance Mission Planner · Starter

Point de départ du TP du module M1. L'énoncé est fourni à part (TP jour 1, 2 et 3).

## Technologies

- Java 25
- Spring Boot 4.2
- Maven (wrapper fourni)

## Lancer

Depuis IntelliJ IDEA (classe `RebelAllianceMissionPlannerApplication`), ou en ligne de commande :

```bash
mvnw.cmd spring-boot:run
mvnw.cmd clean test
```

## Ce que le starter fournit

Le **catalogue écrit en dur** du jour 1, réparti selon les couches vues en cours :

| Type (`model`) | Contrat (`repository`) | Implémentation en dur (`repository`) |
|---|---|---|
| `Vaisseau` (id, nom, capacité de passagers) | `VaisseauRepository` | `VaisseauRepositoryInMemory` |
| `Planete` (id, nom) | `PlaneteRepository` | `PlaneteRepositoryInMemory` |
| `Personnage` (id, nom) | `PersonnageRepository` | `PersonnageRepositoryInMemory` |

Les identifiants sont ceux de [SWAPI](https://swapi.dev). Les implémentations sont des beans Spring (`@Repository`) : il suffit de demander le contrat dans un constructeur.

> Les noms des classes, des attributs, des méthodes et des packages **ne sont pas imposés** : renommez, déplacez, complétez librement.

Tout le reste (missions, règles métier, API, persistance, client SWAPI) est à écrire.


## API

| Verbe | URL | Description | Succès |
|---|---|---|---|
| GET | `/catalogue/planetes` | Lister les planètes | 200 |
| GET | `/catalogue/vaisseaux` | Lister les vaisseaux | 200 |
| GET | `/catalogue/personnages` | Lister les personnages | 200 |
| POST | `/missions` | Créer une mission | 201 + `Location` |
| GET | `/missions` | Lister les missions | 200 |
| GET | `/missions/{id}` | Consulter une mission | 200 |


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

# Lister les missions
curl http://localhost:8080/missions

# Consulter une mission (remplacer {id} par l'identifiant reçu)
curl http://localhost:8080/missions/{id}
```
