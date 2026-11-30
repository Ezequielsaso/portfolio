package com.barberShop.barberShop_appointments.mapper;

import org.springframework.stereotype.Component;
import com.barberShop.barberShop_appointments.Dto.ClientRequestDto;
import com.barberShop.barberShop_appointments.Dto.ClientResponseDto;
import com.barberShop.barberShop_appointments.model.Client;

@Component
public class ClientMapper {

    public Client toEntity(ClientRequestDto requestDto) {

        if (requestDto == null) {

            throw new IllegalArgumentException("ClientRequestDto cannot be null");
        }

        Client client = new Client();
        client.setName(requestDto.getName());
        client.setLastName(requestDto.getLastName());
        client.setPhone(requestDto.getPhone());

        return client;

    };

    public ClientResponseDto toResponseDto(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null");
        }

        ClientResponseDto responseDto = new ClientResponseDto();
        responseDto.setId(client.getId());
        responseDto.setName(client.getName());
        responseDto.setLastName(client.getLastName());
        responseDto.setPhone(client.getPhone());

        return responseDto;
    }

}
