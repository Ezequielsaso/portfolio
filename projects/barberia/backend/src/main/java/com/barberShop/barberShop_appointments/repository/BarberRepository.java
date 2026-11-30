package com.barberShop.barberShop_appointments.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.barberShop.barberShop_appointments.model.Barber;

public interface BarberRepository extends JpaRepository<Barber, Long> {

    boolean existsByPhone(String phone);

}
