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

## Jour 2

### Liste des missions : tableau JSON nu ou objet ?

Nous renvoyons un objet : `{"missions": [...], "total": 2}`.
Il contient déjà un total, et on pourrait y ajouter une pagination (`page`,
`taille`) sans casser les clients, qui continueraient à lire `missions`.
Avec un tableau nu, il n'y a pas de place pour ces informations : il faudrait
le transformer en objet, ce qui casserait tous les clients existants.
