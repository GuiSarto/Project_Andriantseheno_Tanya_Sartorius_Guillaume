package org.formation.project_andriantseheno_tanya_sartorius_guillaume.service;

import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientCreateDto;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientDto;

import java.util.List;
import java.util.Optional;

public interface ClientService {

    ClientDto createClient(ClientCreateDto dto);
    List<ClientDto> getAllClients();
    Optional<ClientDto> getClientById(Long id);
}