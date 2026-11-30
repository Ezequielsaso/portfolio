package com.barberShop.barberShop_appointments.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.barberShop.barberShop_appointments.model.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByBarberIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long barberId,
            LocalDateTime end,
            LocalDateTime start);

}
