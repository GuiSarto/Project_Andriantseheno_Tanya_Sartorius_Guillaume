# Projet Spring Boot - ProxiBanqueSI

Projet realise dans le cadre d'un exercice de 3 heures.

## Choix techniques

- **Langage / Framework :** Java avec Spring Boot
- **Architecture :** Architecture en couches (`entity`, `dto`, `mapper`, `repository`, `service`, `controller`)
- **DTO :** `record` Java avec validation (`@Valid`, `@NotBlank`)
- **Base de donnees :** Base embarquee H2 en memoire avec Spring Data JPA
- **Modelisation JPA :** Pas d'heritage JPA. `CompteBancaireEntity` (compte courant) et `CompteEpargneEntity` sont deux classes distinctes. Les types de cartes et d'operations sont geres avec des `enum` (`TypeCarte`, `TypeOperation`). Un seul `id` par classe (pas d'id de correspondance en Java).

---

## Ce qui est fait et testable

- Creation d'un client (`POST /clients`) avec creation automatique d'un compte courant (solde a 0, decouvert autorise a 1000) et d'une carte bancaire active (`VISA_ELECTRON`).
- Liste de tous les clients (`GET /clients`).
- Lecture d'un client par son id (`GET /clients/{id}`).
- Creation d'un client de test au demarrage (`@PostConstruct`).
- Verification des champs obligatoires (`nom` et `prenom`) avec `ControllerExceptionHandler`.

---

## Decisions metier

### Conseillers et Clients
- C'est le conseiller qui effectue toutes les actions de gestion.
- Un conseiller peut gerer au maximum 10 clients.
- A la creation d'un client, un compte courant et une carte bancaire liee a ce compte sont crees automatiquement.
- Si on supprime un client, ses comptes et ses cartes sont supprimes avec lui (uniquement si tous ses comptes ont un solde a 0).

### Comptes
- Deux classes distinctes : `CompteBancaireEntity` (courant) et `CompteEpargneEntity` (epargne).
- Un client peut avoir au maximum un compte courant et un compte epargne.
- Le compte courant a un decouvert autorise par defaut (1000).
- Le compte epargne a un taux de remuneration par defaut (0.03 soit 3 %).
- Le numero de compte est genere automatiquement a la creation.
- On ne peut pas supprimer un compte si son solde est different de 0 (positif ou negatif).

### Cartes bancaires
- Deux types de cartes : `VISA_ELECTRON` et `VISA_PREMIER`.
- Une carte bancaire est rattachee uniquement au compte courant.
- Une carte est creee automatiquement a la creation du client.

### Operations bancaires
- Le conseiller peut crediter (ajouter de l'argent) et debiter (retirer de l'argent) un compte.
- Un debit est refuse si le solde depasse la limite autorisee (0 pour une epargne, -1000 par defaut pour un compte courant).
- Historique des operations effectuees sur chaque compte.

---

## Pas encore code (manque de temps sur les 3h)

- Routes pour gerer les conseillers et la limite de 10 clients.
- Modification et suppression d'un client et de ses comptes (regle du solde a 0).
- Routes pour ouvrir un compte epargne.
- Routes pour crediter, debiter et consulter l'historique des operations.

## Mis de cote (hors perimetre)

- La gestion des agences, des gerants et l'audit des comptes a decouvert.
- La gestion des clients fortunes.
- La simulation de credit.
- L'authentification et la securite (login / mots de passe).
- L'interface graphique (API REST uniquement).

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
    CompteBancaireEntity "1" *-- "1..*" CarteBancaireEntity : associe
    CompteBancaireEntity "1" --> "0..*" OperationEntity : enregistre
    CompteEpargneEntity "1" --> "0..*" OperationEntity : enregistre
CarteBancaireEntity --> TypeCarte
OperationEntity --> TypeOperation
```

---

## Lancer et tester le projet

### Actions : 

#### Lecture des clients

1. Ouvrir le projet dans IntelliJ.
2. Lancer `ProjectAndriantsehenoTanyaSartoriusGuillaumeApplication`.
3. Tester les routes sur `http://localhost:8080/clients`.
4. Cela affichera : ```[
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
]```

#### Crée un client (cas avec toutes les informations et avec les informations required)

Avec Rest Swagger, si on rentre uniquement le prénom et le nom, cela crée le client 
```{
  "nom": "Elan",
  "prenom": "Pierre"
}``` 

Gestion d'erreur : Si une des informations obligatoires (prenom ou nom) est manquante, alors renvoie une ERROR 422 avec le message d'erreur associée. 

##### Update un client

