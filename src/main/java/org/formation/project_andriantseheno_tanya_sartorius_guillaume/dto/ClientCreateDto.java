package org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto;

import jakarta.validation.constraints.NotBlank;

public record ClientCreateDto(
        @NotBlank(message = "Le nom est obligatoire")
        String nom,
        @NotBlank(message = "Le prenom est obligatoire")
        String prenom,
        String adresse,
        String codePostal,
        String ville,
        String telephone
) {
}