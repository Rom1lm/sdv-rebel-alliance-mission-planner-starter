# Notes de conception

## Jour 1

### 1. Où vit chaque règle ?

Les règles R1, R2 et R3 sont vérifiées dans `MissionService`.
R2 ne concerne qu'une seule mission : elle compare son équipage à la capacité
de son vaisseau. Elle pourrait donc aussi être placée dans `Mission`.
R3 dépend de toutes les missions : une mission seule ne peut pas savoir si son
vaisseau est déjà pris. Il faut interroger le `MissionRepository`, donc cette
règle doit être dans le service.

### 2. Qui génère l'identifiant d'une mission ?

C'est `MissionService`, avec `UUID.randomUUID()`, une fois les règles validées.
La mission a ainsi un identifiant dès sa construction et n'est jamais incomplète.
Cela ne dépend pas du stockage : au jour 3, on a remplacé la mémoire par
un fichier sans changer la génération des identifiants.

### 3. Les règles dépendent-elles de Spring ?

Au jour 1, les services étaient créés à la main. Nous les avons ensuite annotés
`@Service`, et la limite de R6 est lue avec `@Value`. Ce sont les seuls liens avec
Spring : les règles elles-mêmes restent du Java pur. Les tests de règles
(`MissionServiceReglesTest`) créent le service avec `new`, sans démarrer Spring.

## Jour 2 · Partie A

### Liste des missions : tableau JSON nu ou objet ?

Nous renvoyons un objet : `{"missions": [...], "total": 2}`.
Il contient déjà un total, et on pourrait y ajouter une pagination (`page`,
`taille`) sans casser les clients, qui continueraient à lire `missions`.
Avec un tableau nu, il n'y a pas de place pour ces informations : il faudrait
le transformer en objet, ce qui casserait tous les clients existants.

## Jour 2 · Partie B

### Pourquoi 409 pour un vaisseau déjà engagé, et 422 pour un équipage trop nombreux ?

409 signale un conflit avec l'état actuel du serveur : la requête est correcte, mais le
vaisseau est déjà pris. La même requête pourra réussir plus tard, une fois la mission terminée.
422 signale une requête bien formée mais refusée par une règle métier : un équipage trop
nombreux sera toujours refusé pour ce vaisseau, quel que soit le moment.

### Pourquoi une action « terminer » plutôt qu'une modification du statut ?

Le serveur garde le contrôle des transitions : le client demande « terminer », et c'est le
métier qui décide si c'est possible (R5 : pas deux fois). Si le client modifiait le statut
librement, il pourrait revenir en arrière ou contourner les règles.

### Statut `EN_COURS` plutôt que « planifiée »

L'énoncé parle de mission « planifiée ». Nous avons nommé ce statut `EN_COURS` : pour nous,
une mission non terminée occupe déjà son vaisseau (R3) et compte dans la limite R6.
Le comportement est le même, seul le nom change.

### Règles et tests modifiés

- R3 ne compte plus que les missions non terminées (R5).
- R6 est vérifiée avant R3 : avec 4 vaisseaux, R3 refuserait toujours la 5e mission avant R6.
- `Mission` a un statut (`EN_COURS`, `TERMINEE`) et une méthode `terminer()`.
- Les tests ont été réorganisés selon la pyramide du cours : JUnit pur pour les règles,
  `@WebMvcTest` pour les contrôleurs, un seul `@SpringBootTest` pour le scénario.
  Toutes les règles R1 à R3 restent testées.

### Contexte Spring partagé

Un seul test démarre Spring (`RebelAllianceMissionPlannerApplicationTests`).
Il utilise le profil `test` (`@ActiveProfiles("test")`), qui stocke les missions en mémoire
et utilise les vaisseaux en dur : les missions créées par les tests ne sont jamais écrites
dans le vrai fichier et disparaissent à la fin de l'exécution. Relancer les tests donne donc
toujours le même résultat.

## Jour 3 · Partie A

### Comment choisit-on le stockage ?

`MissionRepository` a deux implémentations : `MissionRepositoryInMemory` et
`MissionRepositoryFichier`. `@ConditionalOnProperty` sur `stockage.type` décide laquelle
Spring crée (`memoire` par défaut). Le service ne connaît que l'interface : ni les règles
ni les contrôleurs n'ont été modifiés.

### Le stockage relit-il le fichier à chaque opération ?

Oui. `findAll` et `findById` relisent le fichier, et `save` relit toutes les missions,
remplace ou ajoute la mission, puis réécrit le fichier entier. C'est simple et toujours à jour,
mais cela a des limites :

- **Performance** : chaque opération lit tout le fichier. C'est acceptable pour quelques
  missions, pas pour des milliers.
- **Deux instances en même temps** : chacune lit, modifie puis écrit. La dernière qui écrit
  efface la mission ajoutée par l'autre. C'est aussi possible avec deux requêtes simultanées
  sur une seule instance, car l'accès au fichier n'est pas synchronisé.
- **Arrêt brutal pendant l'écriture** : le fichier peut rester à moitié écrit. Au redémarrage,
  il est illisible : une erreur avec son chemin est écrite dans les logs, et l'API répond 500
  sans ce détail. Écrire d'abord dans un fichier temporaire puis le renommer (`Files.move`
  avec `ATOMIC_MOVE`) éviterait ce problème.

### Sérialise-t-on le modèle directement ?

Oui. Le fichier contient un objet `{"missions": [...]}` (le record privé `Missions`), et chaque
mission est le record `Mission` du modèle, écrit tel quel par Jackson.
C'est rapide à écrire, mais le format du fichier dépend du modèle. Si on renomme un champ
(par exemple `nom` en `titre`), les anciens fichiers ne correspondent plus : le nouveau champ
est absent, la validation de `Mission` échoue, et **tout** le fichier devient illisible.
Un objet dédié au fichier, ou `@JsonAlias`, permettrait de faire évoluer le modèle sans casser
les données existantes.

Autre conséquence : une mission enregistre une **copie** de sa planète, de son vaisseau et de
son équipage. Si le catalogue change ensuite (par exemple un nom dans SWAPI), la mission garde
les anciennes valeurs.

### Tests

- `MissionRepositoryFichierTest` travaille dans un dossier temporaire (`@TempDir`), jamais
  sur le vrai fichier : fichier absent, écriture puis relecture (simulation d'un redémarrage),
  plusieurs missions, remplacement d'une mission terminée, recherche par id, création du dossier.
- Le `@SpringBootTest` utilise le profil `test`, donc le stockage en mémoire.

## Jour 3 · Partie B

### Ce qui pose problème dans les données de SWAPI

1. **Pas de champ `id`** : l'identifiant est caché dans l'URL
   (`"url": "https://swapi.dev/api/starships/10/"` → 10). Les identifiants ne se suivent pas
   (2, 3, 5, 9, 10…).
2. **Les nombres sont du texte** : `"passengers": "6"`, pas `6`.
3. **Séparateurs de milliers** : l'Étoile de la Mort a `"passengers": "843,342"`.
4. **Valeurs inconnues** : certains vaisseaux ont `"n/a"` (Star Destroyer, Executor),
   d'autres `"unknown"`.
5. **Pagination** : SWAPI renvoie 10 vaisseaux par page (champ `next`). Nous ne lisons que
   la première page, donc certains vaisseaux de SWAPI ne sont pas proposés.

### Décision sur les capacités inconnues ou mal formées

Un vaisseau dont la capacité n'est pas un nombre entier (`"n/a"`, `"unknown"`, ou `"843,342"`
avec son séparateur de milliers) est **exclu** du catalogue. Sans capacité fiable, on ne peut pas
vérifier R2 : nous préférons ne pas proposer le vaisseau plutôt que d'inventer une valeur.
L'application ne plante pas : le vaisseau est simplement absent, et une mission qui le demande
reçoit un 404 comme pour un vaisseau inconnu.

Cette décision est prise à **un seul endroit** : `StarshipDTO.versVaisseau()` lève une exception
si la valeur n'est pas un nombre, et `PageStarshipsDTO.versVaisseaux()` écarte ce vaisseau.

Limite connue : l'Étoile de la Mort, présente dans le catalogue en dur, disparaît avec SWAPI.
Retirer les virgules avant la conversion (`passengers.replace(",", "")`) suffirait à la garder.

### Où est la conversion ? Objets distincts ?

Oui, nous avons des objets distincts. La réponse de SWAPI est lue dans `PageStarshipsDTO` et
`StarshipDTO` (package `dto.swapi`), qui reprennent les champs et les types de SWAPI (tout en
texte). La conversion vers notre modèle `Vaisseau` est faite dans ces objets
(`versVaisseau()`, `versVaisseaux()`), appelés uniquement par `VaisseauRepositorySwapi`.
Le reste de l'application (service, règles, contrôleurs) ne voit que des `Vaisseau` et ne sait
pas que SWAPI existe.

### Et si demain les vaisseaux venaient d'un fichier local ?

Il suffirait d'écrire une nouvelle implémentation de `VaisseauRepository` (par exemple
`VaisseauRepositoryFichier`) et une nouvelle valeur pour `catalogue.source`. Le service, les
règles, les contrôleurs et le modèle ne changeraient pas. Les objets SWAPI ne seraient plus
utilisés, puisque le fichier aurait son propre format.

### Indisponibilité de SWAPI

L'adresse de SWAPI (`catalogue.swapi.url`) et les délais d'attente
(`spring.http.clients.connect-timeout` et `read-timeout`) sont dans `application.yml`.
Le `RestClient` est construit à partir du `RestClient.Builder` fourni par Spring, qui applique
ces délais. Toute erreur de communication (`RestClientException`) devient une
`SwapiIndisponibleException`, qui conserve la cause d'origine. `GestionnaireExceptions` la
traduit en **503** avec un message fixe, sans l'URL de SWAPI ; la cause complète est écrite
dans les logs. Un vaisseau absent de SWAPI reste un **404** : les deux cas ne sont pas confondus.

### Tests sans réseau

Le profil `test` impose `catalogue.source: local` : le `@SpringBootTest` utilise les vaisseaux
en dur et n'appelle jamais SWAPI. Les tests `@WebMvcTest` remplacent les services par des
mocks, et les tests de règles n'utilisent pas Spring. `mvn clean test` passe donc sans connexion.

### Combien de requêtes vers SWAPI pour créer une mission ?

Une seule : `findById` réutilise `findAll`, qui charge la première page. Mais chaque création
de mission et chaque consultation du catalogue renvoie une requête vers SWAPI. Garder les
vaisseaux en mémoire après le premier appel (un cache) éviterait ces appels répétés.
