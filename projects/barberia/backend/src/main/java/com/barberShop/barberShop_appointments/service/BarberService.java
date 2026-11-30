package com.barberShop.barberShop_appointments.service;

import com.barberShop.barberShop_appointments.Dto.BarberRequestDto;
import com.barberShop.barberShop_appointments.model.Barber;

public interface BarberService {

    Barber createBarber(BarberRequestDto request);

    Barber updateBarber(Long barberId, BarberRequestDto request);

    Barber getBarberById(Long barberId);

}
