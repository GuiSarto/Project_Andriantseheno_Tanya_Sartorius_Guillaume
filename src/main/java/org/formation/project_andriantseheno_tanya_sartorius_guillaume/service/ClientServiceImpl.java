package org.formation.project_andriantseheno_tanya_sartorius_guillaume.service;

import jakarta.annotation.PostConstruct;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientCreateDto;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientDto;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientUpdateDto;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.entity.CarteBancaireEntity;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.entity.ClientEntity;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.entity.CompteBancaireEntity;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.entity.TypeCarte;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.mapper.ClientMapper;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public ClientServiceImpl(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    @PostConstruct
    void initDb() {
        if (clientRepository.count() == 0) {
            createClient(new ClientCreateDto(
                    "Dupont",
                    "Jean",
                    "10 rue de Paris",
                    "75001",
                    "Paris",
                    "0601020304"
            ));
        }
    }

    @Override
    @Transactional
    public ClientDto createClient(ClientCreateDto dto) {
        ClientEntity client = clientMapper.toEntity(dto);

        String numeroCompte = "CPT-" + UUID.randomUUID().toString().substring(0, 8);
        CompteBancaireEntity compte = new CompteBancaireEntity(
                null,
                numeroCompte,
                0.0,
                LocalDate.now(),
                1000.0
        );

        String numeroCarte = "CARTE-" + UUID.randomUUID().toString().substring(0, 8);
        CarteBancaireEntity carte = new CarteBancaireEntity(
                null,
                numeroCarte,
                TypeCarte.VISA_ELECTRON,
                true
        );

        compte.getCartes().add(carte);
        client.setCompteBancaire(compte);

        ClientEntity savedClient = clientRepository.save(client);
        return clientMapper.toDto(savedClient);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDto> getAllClients() {
        return clientRepository.findAll()
                .stream()
                .map(clientMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClientDto> getClientById(Long id) {
        return clientRepository.findById(id)
                .map(clientMapper::toDto);
    }

    @Override
    @Transactional
    public Optional<ClientDto> updateClient(Long id, ClientUpdateDto dto) {
        return clientRepository.findById(id).map(existing -> {
            clientMapper.updateEntity(existing, dto);
            return clientMapper.toDto(existing);
        });
    }

    @Override
    @Transactional
    public boolean deleteClient(Long id) {
        Optional<ClientEntity> optionalClient = clientRepository.findById(id);
        if (optionalClient.isEmpty()) {
            return false;
        }

        ClientEntity client = optionalClient.get();
        double tolerance = 0.0001;

        if (client.getCompteBancaire() != null && Math.abs(client.getCompteBancaire().getSolde()) > tolerance) {
            throw new IllegalStateException(
                    "Suppression impossible : le compte courant n'est pas a 0 (solde actuel : "
                            + client.getCompteBancaire().getSolde() + ")"
            );
        }

        if (client.getCompteEpargne() != null && Math.abs(client.getCompteEpargne().getSolde()) > tolerance) {
            throw new IllegalStateException(
                    "Suppression impossible : le compte epargne n'est pas a 0 (solde actuel : "
                            + client.getCompteEpargne().getSolde() + ")"
            );
        }

        if (client.getCompteBancaire() != null) {
            for (CarteBancaireEntity carte : client.getCompteBancaire().getCartes()) {
                carte.setActive(false);
            }
            clientRepository.flush();
            client.getCompteBancaire().getCartes().clear();
            clientRepository.flush();
        }

        clientRepository.delete(client);
        return true;
    }
}