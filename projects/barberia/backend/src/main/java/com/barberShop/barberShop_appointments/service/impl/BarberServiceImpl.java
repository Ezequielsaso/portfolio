package com.barberShop.barberShop_appointments.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.barberShop.barberShop_appointments.Dto.BarberRequestDto;
import com.barberShop.barberShop_appointments.Dto.BarberResponseDto;
import com.barberShop.barberShop_appointments.Validator.BarberValidator;
import com.barberShop.barberShop_appointments.mapper.BarberMapper;
import com.barberShop.barberShop_appointments.model.Barber;
import com.barberShop.barberShop_appointments.repository.BarberRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class BarberServiceImpl implements com.barberShop.barberShop_appointments.service.BarberService {

    private final BarberMapper barberMapper;

    private final BarberValidator barberValidator;

    private final BarberRepository barberRepository;

    public BarberServiceImpl(BarberMapper barberMapper, BarberRepository barberRepository,
                             BarberValidator barberValidator) {
        this.barberMapper = barberMapper;
        this.barberRepository = barberRepository;
        this.barberValidator = barberValidator;

    }

    @Override
    public Barber createBarber(BarberRequestDto request) {

        barberValidator.validateExistsByPhone(request.getPhone());

        Barber barber = new Barber();

        barber.setName(request.getName());
        barber.setLastName(request.getLastName());
        barber.setPhone(request.getPhone());
        barber.setEmail(request.getEmail());
        barber.setSpecialty(request.getSpecialty());

        return barberRepository.save(barber);

    }

    @Override
    public Barber updateBarber(Long barberId, BarberRequestDto request) {
        Barber barber = getBarberById(barberId);

        if (request.getPhone() != null && !request.getPhone().equals(barber.getPhone())) {
            barberValidator.validateExistsByPhone(request.getPhone());
        }

        barber.setName(request.getName());
        barber.setLastName(request.getLastName());
        barber.setPhone(request.getPhone());
        barber.setEmail(request.getEmail());
        barber.setSpecialty(request.getSpecialty());

        return barberRepository.save(barber);
    }

    @Override
    public Barber getBarberById(Long barberId) {
        return barberRepository.findById(barberId)
                .orElseThrow(() -> new IllegalArgumentException("Barber not found"));

    }

    public void deleteBarber(Long id) {
        Barber barber = barberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Barber not found with id: " + id));

        barberRepository.deleteById(id);


    }

    // Listar a todos los barberos mediante la busqueda del repository

    public List<BarberResponseDto> listByAllBarbers() {

        List<Barber> allBarbers = barberRepository.findAll();

        return allBarbers.stream().map(barberMapper::toResponseDto).collect(Collectors.toList());

    }

}
