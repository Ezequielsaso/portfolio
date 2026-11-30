package com.barberShop.barberShop_appointments.mapper;

import org.springframework.stereotype.Component;

import com.barberShop.barberShop_appointments.Dto.BarberRequestDto;
import com.barberShop.barberShop_appointments.Dto.BarberResponseDto;
import com.barberShop.barberShop_appointments.model.Barber;

@Component
public class BarberMapper {

    public Barber toEntity(BarberRequestDto requestDto) {

        if (requestDto == null) {

            throw new IllegalArgumentException("barberRequestDto cannot be null");
        }

        Barber barber = new Barber();

        barber.setName(requestDto.getName());
        barber.setLastName(requestDto.getLastName());
        barber.setSpecialty(requestDto.getSpecialty());
        barber.setPhone(requestDto.getPhone());
        barber.setEmail(requestDto.getEmail());

        return barber;

    }

    public BarberResponseDto toResponseDto(Barber barber) {
        if (barber == null) {

            throw new IllegalArgumentException("Barber cannot be null");
        }

        return new BarberResponseDto(
                barber.getId(),
                barber.getName(),
                barber.getLastName(),
                barber.getSpecialty(),
                barber.getPhone(),
                barber.getEmail());

    }

}
