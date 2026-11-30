package com.barberShop.barberShop_appointments.Validator;

import org.springframework.stereotype.Component;

import com.barberShop.barberShop_appointments.repository.BarberRepository;

@Component
public class BarberValidator {

    private final BarberRepository barberRepository;

    public BarberValidator(BarberRepository barberRepository) {

        this.barberRepository = barberRepository;
    }

    public void validateExistsByPhone(String phone) {
        if (barberRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException("Ya está registrado ese teléfono.");
        }
    }
}
