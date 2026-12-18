# Projet Spring Boot - ProxiBanqueSI

Projet réalisé dans le cadre d'un exercice de 3 heures.

## Choix techniques

- **Langage / Framework :** Java avec Spring Boot
- **Architecture :** Architecture en couches (`entity`, `dto`, `mapper`, `repository`, `service`, `controller`)
- **DTO :** `record` Java avec validation Jakarta (`@Valid`, `@NotBlank`, `@Null`)
- **Base de données :** Base embarquée H2 en mémoire avec Spring Data JPA
- **Modélisation JPA :** Pas d'héritage JPA. `CompteBancaireEntity` (compte courant) et `CompteEpargneEntity` sont deux classes distinctes. Les types de cartes et d'opérations sont gérés avec des `enum` (`TypeCarte`, `TypeOperation`). Un seul `id` par classe (pas d'id de correspondance en Java).
- **Cascade JPA :** `CascadeType.ALL` + `orphanRemoval = true` sur les comptes du client et les opérations, mais uniquement `CascadeType.PERSIST` et `CascadeType.MERGE` sur les cartes bancaires afin de pouvoir les désactiver et les détacher sans les supprimer lors de la suppression d'un client.

---

## Ce qui est fait et testable

- **Création d'un client (`POST /clients`) :** création automatique d'un compte courant (solde à `0.0`, découvert autorisé à `1000.0`) et d'une carte bancaire active (`VISA_ELECTRON`).
- **Lecture des clients (`GET /clients` et `GET /clients/{id}`) :** liste complète ou recherche par identifiant (`404` si inexistant).
- **Modification partielle d'un client (`PATCH /clients/{id}`) :** seuls les champs renseignés sont modifiés (`404` si inexistant). La modification du `solde` est bloquée (`422` si une valeur non nulle est envoyée).
- **Suppression d'un client (`DELETE /clients/{id}`) :**
    - Bloquée (`409 Conflict`) si le solde d'un compte (courant ou épargne) est différent de `0` (positif ou négatif), avec une tolérance d'arrondi de `0.0001`. Dans ce cas, rien n'est supprimé ni désactivé.
    - Si tous les comptes sont à `0` : les cartes bancaires liées sont **désactivées** (`active = false`) et détachées du compte (`compte_bancaire_id = NULL`), puis le client et ses comptes sont supprimés (`204 No Content`, `404` si inexistant).
- **Jeu de test au démarrage (`@PostConstruct`) :** création automatique de Jean Dupont (`id = 1`) si la base est vide.
- **Gestion des erreurs (`ControllerExceptionHandler`) :**
    - `422` (`MethodArgumentNotValidException`) : champs obligatoires `nom` / `prenom` manquants ou tentative de modification du `solde`.
    - `409 Conflict` (`IllegalStateException`) : blocage d'une règle métier (avec un message par défaut si l'exception n'a pas de message).

---

## Décisions métier

### Conseillers et Clients
- C'est le conseiller qui effectue toutes les actions de gestion (au maximum 10 clients par conseiller).
- **Conforme au sujet :** la suppression d'un client entraîne la suppression de tous ses comptes associés et la **désactivation** de ses cartes bancaires.
- **Ajouts de l'équipe (non imposés par le sujet) :**
    - Création automatique d'un compte courant et d'une carte `VISA_ELECTRON` à la création du client.
    - Blocage de la suppression du client si au moins un de ses comptes a un solde différent de `0` (vérifié compte par compte, pas en somme globale).

### Comptes
- Deux classes distinctes : `CompteBancaireEntity` (courant) et `CompteEpargneEntity` (épargne).
- Un client peut avoir au maximum un compte courant et un compte épargne.
- Attributs communs : `numeroCompte` (généré automatiquement via `UUID`), `solde`, `dateOuverture`.
- Compte courant : découvert autorisé par défaut à `1000.0`.
- Compte épargne : taux de rémunération par défaut à `0.03` (3 %).
- Le `solde` ne peut pas être modifié via `PATCH /clients/{id}` (retourne une erreur `422`). *(Limite connue : `"solde": null` envoyé explicitement reste accepté sans rien modifier, et les champs JSON inconnus restent ignorés par défaut par Jackson.)*

### Cartes bancaires
- Deux types de cartes : `VISA_ELECTRON` et `VISA_PREMIER`.
- Rattachées uniquement au compte courant.
- À la suppression du client, les cartes sont conservées en base avec `active = false` et `compte_bancaire_id = NULL`.

### Opérations bancaires *(ajout de l'équipe modélisé en entité, hors sujet PDF)*
- Entité `OperationEntity` prévue pour tracer les crédits (`CREDIT`) et débits (`DEBIT`) sur chaque compte (non exposée en API faute de temps).

---

## Pas encore codé (manque de temps sur les 3h)

- Service de **virement compte à compte** *(lot prioritaire du sujet)*.
- Service dédié aux **clients fortunés** (> 500 000 € : gestion de patrimoine, placements non toxiques sur Paris, New-York, Tokyo) *(lot prioritaire du sujet)*.
- Routes pour gérer les conseillers et la limite de 10 clients (et retirer proprement un client de la liste de son conseiller lors d'un `DELETE`).
- Routes pour ouvrir un compte épargne et gérer les cartes bancaires (`VISA_ELECTRON` / `VISA_PREMIER`).
- Routes pour créditer, débiter et consulter l'historique des opérations.
- Améliorations techniques éventuelles : `BigDecimal` à la place de `double` pour les montants, exception métier dédiée à la place d'`IllegalStateException`.

## Mis de côté (hors périmètre)

- Gestion des agences (identifiant alphanumérique de 5 caractères, date de création) et du gérant unique.
- Audit d'agence (vérification des comptes particuliers débiteurs > 5 000 € et comptes entreprise débiteurs > 50 000 €).
- Simulation de crédit (consommation et immobilier).
- Authentification et sécurité (login / mots de passe).
- Interface graphique (API REST uniquement).

---

## Diagramme de classes UML

```mermaid
classDiagram
    class ConseillerEntity {
        -Long id
        -String nom
        -String prenom
    }

    class ClientEntity {
        -Long id
        -String nom
        -String prenom
        -String adresse
        -String codePostal
        -String ville
        -String telephone
    }

    class CompteBancaireEntity {
        -Long id
        -String numeroCompte
        -double solde
        -LocalDate dateOuverture
        -double decouvertAutorise
    }

    class CompteEpargneEntity {
        -Long id
        -String numeroCompte
        -double solde
        -LocalDate dateOuverture
        -double tauxRemuneration
    }

    class CarteBancaireEntity {
        -Long id
        -String numeroCarte
        -TypeCarte type
        -boolean active
    }

    class OperationEntity {
        -Long id
        -TypeOperation type
        -double montant
        -LocalDateTime dateOperation
    }

    class TypeCarte {
        <<enumeration>>
        VISA_ELECTRON
        VISA_PREMIER
    }

    class TypeOperation {
        <<enumeration>>
        CREDIT
        DEBIT
    }

    ConseillerEntity "1" --> "0..10" ClientEntity : gere
    ClientEntity "1" *-- "1" CompteBancaireEntity : possede
    ClientEntity "1" *-- "0..1" CompteEpargneEntity : possede
    CompteBancaireEntity "1" --> "0..*" CarteBancaireEntity : associe
    CompteBancaireEntity "1" --> "0..*" OperationEntity : enregistre
    CompteEpargneEntity "1" --> "0..*" OperationEntity : enregistre
    CarteBancaireEntity --> TypeCarte
    OperationEntity --> TypeOperation
```

---

## Lancer et tester le projet

### Lancement

1. Ouvrir le projet dans IntelliJ.
2. Lancer `ProjectAndriantsehenoTanyaSartoriusGuillaumeApplication`.
3. Tester les routes via Postman, Swagger ou le navigateur sur `http://localhost:8080/clients`.

### Actions testables

#### 1. Lecture des clients (`GET`)

- `GET http://localhost:8080/clients` : liste tous les clients. Au démarrage, seul Jean Dupont (`id: 1`) est créé automatiquement via `@PostConstruct`. Après avoir exécuté les deux exemples de création ci-dessous, la réponse ressemble à :

```json
[
  {
    "id": 1,
    "nom": "Dupont",
    "prenom": "Jean",
    "adresse": "10 rue de Paris",
    "codePostal": "75001",
    "ville": "Paris",
    "telephone": "0601020304",
    "numeroCompte": "CPT-9a0a5eb1",
    "solde": 0.0,
    "numeroCarte": "CARTE-1a124388"
  },
  {
    "id": 2,
    "nom": "Martin",
    "prenom": "Sophie",
    "adresse": "25 avenue de la République",
    "codePostal": "69001",
    "ville": "Lyon",
    "telephone": "0611223344",
    "numeroCompte": "CPT-5a4cd857",
    "solde": 0.0,
    "numeroCarte": "CARTE-a229037b"
  },
  {
    "id": 3,
    "nom": "Elan",
    "prenom": "Pierre",
    "adresse": null,
    "codePostal": null,
    "ville": null,
    "telephone": null,
    "numeroCompte": "CPT-38b33986",
    "solde": 0.0,
    "numeroCarte": "CARTE-f3dabdc4"
  }
]
```

- `GET http://localhost:8080/clients/1` : renvoie uniquement Jean Dupont (`200 OK`).
- `GET http://localhost:8080/clients/99` : renvoie `404 Not Found`.

#### 2. Créer un client (`POST /clients`)

- **Cas complet :**

```json
{
  "nom": "Martin",
  "prenom": "Sophie",
  "adresse": "25 avenue de la République",
  "codePostal": "69001",
  "ville": "Lyon",
  "telephone": "0611223344"
}
```

- **Cas minimal (champs obligatoires uniquement) :**

```json
{
  "nom": "Elan",
  "prenom": "Pierre"
}
```

- **Gestion d'erreur :** si `nom` ou `prenom` est manquant ou vide, l'API renvoie une erreur **`422`** avec le message associé (ex. `"nom": "Le nom est obligatoire"`).

#### 3. Modifier un client (`PATCH /clients/{id}`)

- **Modification partielle valide** sur `PATCH http://localhost:8080/clients/1` (les autres champs, le compte et la carte ne changent pas) :

```json
{
  "ville": "Bordeaux",
  "telephone": "0699887766"
}
```

- **Client inexistant :** `PATCH http://localhost:8080/clients/99` → `404 Not Found`.
- **Blocage de la modification du solde :** envoyer le JSON suivant sur `PATCH http://localhost:8080/clients/1` renvoie une erreur **`422`** avec `"solde": "Le solde ne peut pas etre modifie via cette route"` :

```json
{
  "solde": 5000
}
```

#### 4. Supprimer un client (`DELETE /clients/{id}`)

- **Client avec solde à `0` :** `DELETE http://localhost:8080/clients/1` → **`204 No Content`**. Le client et ses comptes sont supprimés (`GET /clients` ne l'affiche plus).
- **Client inexistant :** `DELETE http://localhost:8080/clients/99` → **`404 Not Found`**.
- **Client avec solde différent de `0` (positif ou négatif) :** renvoie **`409 Conflict`** avec un message d'erreur ; ni le client, ni les comptes, ni les cartes ne sont touchés.

La ligne de la carte doit toujours exister avec `ACTIVE = FALSE` et `COMPTE_BANCAIRE_ID = NULL`.