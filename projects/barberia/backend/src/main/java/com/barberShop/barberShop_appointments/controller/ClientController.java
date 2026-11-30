package com.barberShop.barberShop_appointments.controller;

import java.net.URI;
import java.util.List;

import com.barberShop.barberShop_appointments.service.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import com.barberShop.barberShop_appointments.Dto.ClientRequestDto;
import com.barberShop.barberShop_appointments.Dto.ClientResponseDto;



@RestController
@RequestMapping("/clients")
public class ClientController {

  private final ClientService clientService;

  public ClientController(ClientService clientService) {

    this.clientService = clientService;
  }

  @PostMapping()
  public ResponseEntity<ClientResponseDto> createClient(@RequestBody ClientRequestDto requestDto) {

    ClientResponseDto responseDto = clientService.createClient(requestDto);

    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(responseDto.getId())
        .toUri();

    return ResponseEntity.created(location).body(responseDto);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
    clientService.deleteClient(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping
  public List<ClientResponseDto> getAllClients() {
    return clientService.listByAllClients();

  }

}
