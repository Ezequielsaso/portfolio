package com.barberShop.barberShop_appointments.service;

import com.barberShop.barberShop_appointments.Dto.ClientRequestDto;
import com.barberShop.barberShop_appointments.Dto.ClientResponseDto;

import java.util.List;

public interface ClientService {

    ClientResponseDto createClient(ClientRequestDto request);
    void deleteClient(Long clientId);
    List<ClientResponseDto> listByAllClients();

}
