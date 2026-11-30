package com.barberShop.barberShop_appointments.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import com.barberShop.barberShop_appointments.service.ClientService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barberShop.barberShop_appointments.Dto.ClientRequestDto;
import com.barberShop.barberShop_appointments.Dto.ClientResponseDto;
import com.barberShop.barberShop_appointments.Validator.ClientValidator;

import com.barberShop.barberShop_appointments.mapper.ClientMapper;
import com.barberShop.barberShop_appointments.model.Client;
import com.barberShop.barberShop_appointments.repository.ClientRepository;

@Service
@Transactional
public class ClientServiceImpl implements ClientService {

    private final ClientMapper clientMapper;
    private final ClientRepository clientRepository;
    private final ClientValidator clientValidator;

    public ClientServiceImpl(ClientRepository clientRepository,
                         ClientValidator clientValidator, ClientMapper clientMapper) {

        this.clientRepository = clientRepository;
        this.clientValidator = clientValidator;
        this.clientMapper = clientMapper;
    }

    @Override
    public ClientResponseDto createClient(ClientRequestDto request) {

        clientValidator.validateExistsByPhone(request.getPhone());

        Client client = clientMapper.toEntity(request);

        Client savedClient = clientRepository.save(client);

        return clientMapper.toResponseDto(savedClient);
    }


    @Override
    public void deleteClient(Long id) {

        Client client = clientRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Client not found with id: " + id));

        clientRepository.deleteById(id);
    }

    @Override
    public List<ClientResponseDto> listByAllClients() {

        List<Client> allClients = clientRepository.findAll();

        return allClients.stream().map(clientMapper::toResponseDto).collect(Collectors.toList());

    }

}
