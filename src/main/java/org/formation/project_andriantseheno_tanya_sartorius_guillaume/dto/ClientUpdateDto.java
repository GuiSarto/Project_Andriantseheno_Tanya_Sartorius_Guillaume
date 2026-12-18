package org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto;

import jakarta.validation.constraints.Null;

public record ClientUpdateDto(
        String nom,
        String prenom,
        String adresse,
        String codePostal,
        String ville,
        String telephone,
        @Null(message = "Le solde ne peut pas etre modifie via cette route")
        Double solde
) {
}