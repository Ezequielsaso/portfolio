package com.barberShop.barberShop_appointments.Validator;

import java.time.LocalDateTime;

import com.barberShop.barberShop_appointments.Dto.AppointmentRequestDto;
import com.barberShop.barberShop_appointments.model.Barber;
import com.barberShop.barberShop_appointments.model.Appointment;
import com.barberShop.barberShop_appointments.model.AppointmentStatus;
import com.barberShop.barberShop_appointments.repository.AppointmentRepository;
import org.springframework.stereotype.Component;

@Component
public class AppointmentValidator {

    private final AppointmentRepository appointmentRepository;

    public AppointmentValidator(AppointmentRepository appointmentRepository) {

        this.appointmentRepository = appointmentRepository;

    }

    public void validateDateNotInPast(LocalDateTime start) {
        if (start == null) {
            throw new IllegalArgumentException("La fecha no puede ser null. ");
        }
        if (start.isBefore(LocalDateTime.now())) {

            throw new IllegalArgumentException("La fecha no puede ser en el pasado. ");
        }

    }

    public void validateOverLapping(Barber barber, LocalDateTime start, LocalDateTime end) {

        boolean overLapping = appointmentRepository.existsByBarberIdAndStartTimeLessThanAndEndTimeGreaterThan(barber.getId(),
                end, start);

        if (overLapping) {
            throw new IllegalArgumentException("El barbero ya tiene turno entre " + start + "y " + end);
        }

    }

    public void nullAndRequestValidator(AppointmentRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("El request no puede ser null.");
        }

        if (request.getDateTime() == null) {
            throw new IllegalArgumentException("Fecha y Hora es requerido.");
        }

        if (request.getBarberId() == null) {
            throw new IllegalArgumentException("BarberId es requerido.");
        }

        if (request.getPhone() == null || request.getPhone().isBlank()) {
            throw new IllegalArgumentException("Se requiere teléfono.");
        }

        if (request.getDurationMinutes() == null || request.getDurationMinutes() <= 0) {

            throw new IllegalArgumentException("La duración debe ser mayor a cero.");
        }
    }

    public void validateCancelAppointment(Appointment appointment) {

        if (appointment.getStartTime().isBefore(LocalDateTime.now())) {

            throw new IllegalArgumentException("No se puede cancelar un turno que ya pasó.");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {

            throw new IllegalArgumentException("El turno ya fue cancelado.");

        }

    }

}
