package org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto;

public record ClientDto(
        Long id,
        String nom,
        String prenom,
        String adresse,
        String codePostal,
        String ville,
        String telephone,
        String numeroCompte,
        double solde,
        String numeroCarte
) {
}