package org.formation.project_andriantseheno_tanya_sartorius_guillaume.mapper;

import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientCreateDto;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientDto;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientUpdateDto;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.entity.ClientEntity;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public ClientEntity toEntity(ClientCreateDto dto) {
        ClientEntity entity = new ClientEntity();
        entity.setNom(dto.nom());
        entity.setPrenom(dto.prenom());
        entity.setAdresse(dto.adresse());
        entity.setCodePostal(dto.codePostal());
        entity.setVille(dto.ville());
        entity.setTelephone(dto.telephone());
        return entity;
    }

    public void updateEntity(ClientEntity target, ClientUpdateDto dto) {
        if (dto.nom() != null) {
            target.setNom(dto.nom());
        }
        if (dto.prenom() != null) {
            target.setPrenom(dto.prenom());
        }
        if (dto.adresse() != null) {
            target.setAdresse(dto.adresse());
        }
        if (dto.codePostal() != null) {
            target.setCodePostal(dto.codePostal());
        }
        if (dto.ville() != null) {
            target.setVille(dto.ville());
        }
        if (dto.telephone() != null) {
            target.setTelephone(dto.telephone());
        }
    }

    public ClientDto toDto(ClientEntity entity) {
        String numeroCompte = null;
        double solde = 0.0;
        String numeroCarte = null;

        if (entity.getCompteBancaire() != null) {
            numeroCompte = entity.getCompteBancaire().getNumeroCompte();
            solde = entity.getCompteBancaire().getSolde();

            if (!entity.getCompteBancaire().getCartes().isEmpty()) {
                numeroCarte = entity.getCompteBancaire().getCartes().get(0).getNumeroCarte();
            }
        }

        return new ClientDto(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getAdresse(),
                entity.getCodePostal(),
                entity.getVille(),
                entity.getTelephone(),
                numeroCompte,
                solde,
                numeroCarte
        );
    }
}