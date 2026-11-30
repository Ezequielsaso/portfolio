package com.barberShop.barberShop_appointments.Validator;

import org.springframework.stereotype.Component;

import com.barberShop.barberShop_appointments.repository.ClientRepository;

@Component
public class ClientValidator {

    private final ClientRepository clientRepository;

    public ClientValidator(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;

    }

    public void validateExistsByPhone(String phone) {

        if (clientRepository.existsByPhone(phone)) {

            throw new IllegalArgumentException("Ya está registrado ese teléfono.");
        }

    }

}
