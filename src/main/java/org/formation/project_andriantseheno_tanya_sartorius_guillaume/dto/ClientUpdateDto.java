package org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto;

public record ClientUpdateDto(
        String nom,
        String prenom,
        String adresse,
        String codePostal,
        String ville,
        String telephone
) {
}