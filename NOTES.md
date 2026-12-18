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
Cela ne dépend pas du stockage : au jour 3, on pourra remplacer la mémoire par
un fichier sans changer la génération des identifiants.

## Jour 2 Partie A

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

### Règles et tests modifiés
- R3 ne compte plus que les missions non terminées (R5).
- R6 est vérifiée avant R3 : avec 4 vaisseaux, R3 refuserait toujours la 5e mission avant R6.
- `Mission` a un statut (`EN_COURS`, `TERMINEE`) et une méthode `terminer()`.
- Les tests ont été réorganisés selon la pyramide du cours : JUnit pur pour les règles,
  `@WebMvcTest` pour les contrôleurs, un seul `@SpringBootTest` pour le scénario.
  Toutes les règles R1 à R3 restent testées.

### Contexte Spring partagé
Un seul test démarre Spring (`RebelAllianceMissionPlannerApplicationTests`).
`@DirtiesContext` jette son contexte à la fin : les missions qu'il crée ne passent pas
dans un autre test.
