package org.formation.project_andriantseheno_tanya_sartorius_guillaume.controller;

import jakarta.validation.Valid;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientCreateDto;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientDto;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.dto.ClientUpdateDto;
import org.formation.project_andriantseheno_tanya_sartorius_guillaume.service.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    List<ClientDto> getAllClients() {
        return clientService.getAllClients();
    }

    @GetMapping("{id}")
    ResponseEntity<ClientDto> getClientById(@PathVariable Long id) {
        return clientService.getClientById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    ClientDto createClient(@RequestBody @Valid ClientCreateDto dto) {
        return clientService.createClient(dto);
    }

    @PatchMapping("{id}")
    ResponseEntity<ClientDto> updateClient(@PathVariable Long id, @RequestBody @Valid ClientUpdateDto dto) {
        return clientService.updateClient(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("{id}")
    ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        if (clientService.deleteClient(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}