# Projet Spring Boot — ProxiBanqueSI

Projet réalisé dans le cadre d'un exercice de 3 heures.

## Choix techniques

- **Langage / Framework :** Java avec Spring Boot
- **Architecture :** Architecture en couches (`controller`, `service`, `repository`, `domain`)
- **Base de données :** Base de données embarquée H2
- **Modélisation JPA :** Pas d'héritage JPA — les variantes de comptes et de cartes sont gérées via des `enum` (`TypeCompte`, `TypeCarte`) pour garder un mapping simple et fiable.

---

## Décisions métier

### Conseillers et Clients
- C'est le conseiller qui effectue toutes les actions de gestion (le client n'effectue pas d'action).
- Un client est rattaché à un conseiller.
- Un conseiller peut gérer au maximum 10 clients.
- Un conseiller peut créer, consulter, modifier et supprimer un client.
- À la création d'un client, un compte courant et une carte bancaire liée à ce compte courant sont automatiquement créés.
- Si on supprime un client, ses comptes et ses cartes sont supprimés avec lui (uniquement si tous ses comptes ont un solde à 0 €).

### Comptes
- Il existe deux types de comptes : `COURANT` et `EPARGNE`.
- Un client peut avoir au maximum un compte courant et un compte épargne.
- Le compte courant a un découvert autorisé par défaut (1000 €).
- Le compte épargne a un taux de rémunération par défaut (3 %).
- Le numéro de compte est généré automatiquement à la création.
- On ne peut pas supprimer un compte si son solde est différent de 0 € (positif ou négatif).

### Cartes bancaires
- Deux types de cartes : `VISA_ELECTRON` et `VISA_PREMIER`.
- Une carte bancaire est rattachée uniquement au compte courant du client.
- Une carte bancaire est créée automatiquement lors de la création du client (et de son compte courant).
- Si le compte courant ou le client est supprimé, la carte associée est supprimée avec lui.

### Opérations bancaires
- Le conseiller peut créditer (ajouter de l'argent) et débiter (retirer de l'argent) un compte.
- Un débit est refusé si le solde dépasse la limite autorisée (0 € pour une épargne, -1000 € par défaut pour un compte courant).
- On garde un historique des opérations effectuées.

---

## Mis de côté (hors périmètre sur les 3h)

- La gestion des agences, des gérants et l'audit des comptes à découvert.
- La gestion des clients fortunés.
- La simulation de crédit.
- L'authentification et la sécurité (login / mots de passe).
- L'interface graphique (API REST uniquement).

---

## Diagramme de classes UML (sans héritage JPA)

```mermaid
classDiagram
    class Conseiller {
        -Long id
        -String nom
        -String prenom
    }

    class Client {
        -Long id
        -String nom
        -String prenom
        -String adresse
        -String codePostal
        -String ville
        -String telephone
    }

    class Compte {
        -Long id
        -String numeroCompte
        -TypeCompte type
        -BigDecimal solde
        -LocalDate dateOuverture
        -BigDecimal decouvertAutorise
        -BigDecimal tauxRemuneration
    }

    class CarteBancaire {
        -Long id
        -String numeroCarte
        -TypeCarte type
        -boolean active
    }

    class Operation {
        -Long id
        -TypeOperation type
        -BigDecimal montant
        -LocalDateTime dateOperation
    }

    class TypeCompte {
        <<enumeration>>
        COURANT
        EPARGNE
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

    Conseiller "1" --> "0..10" Client : gère
    Client "1" *-- "1..2" Compte : possède (1 courant, 0..1 épargne)
    Compte "1" *-- "0..*" CarteBancaire : associe (si COURANT)
Compte "1" o-- "0..*" Operation : enregistre
Compte --> TypeCompte
CarteBancaire --> TypeCarte
Operation --> TypeOperation
```

---

## Lancer le projet

1. Ouvrir le projet dans IntelliJ.
2. Lancer la classe principale Spring Boot.
3. Tester les routes via Postman ou le client HTTP d'IntelliJ sur `http://localhost:8080`.