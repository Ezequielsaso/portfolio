package com.barberShop.barberShop_appointments.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.barberShop.barberShop_appointments.service.AppointmentService;
import org.springframework.stereotype.Service;

import com.barberShop.barberShop_appointments.Dto.AppointmentRequestDto;
import com.barberShop.barberShop_appointments.Dto.AppointmentResponseDto;
import com.barberShop.barberShop_appointments.Validator.AppointmentValidator;
import com.barberShop.barberShop_appointments.mapper.AppointmentMapper;
import com.barberShop.barberShop_appointments.model.Barber;
import com.barberShop.barberShop_appointments.model.Client;
import com.barberShop.barberShop_appointments.model.Appointment;
import com.barberShop.barberShop_appointments.model.AppointmentStatus;
import com.barberShop.barberShop_appointments.repository.BarberRepository;
import com.barberShop.barberShop_appointments.repository.ClientRepository;
import com.barberShop.barberShop_appointments.repository.AppointmentRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final ClientRepository clientRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentValidator appointmentValidator;
    private final BarberServiceImpl barberService;


    public AppointmentServiceImpl(

            AppointmentRepository appointmentRepository,
            ClientRepository clientRepository,
            BarberRepository barberRepository,
            AppointmentMapper appointmentMapper, AppointmentValidator appointmentValidator,
            BarberServiceImpl barberService) {

        this.appointmentRepository = appointmentRepository;
        this.clientRepository = clientRepository;
        this.appointmentMapper = appointmentMapper;
        this.appointmentValidator = appointmentValidator;
        this.barberService = barberService;
    }

    @Override
    public Appointment createAppointment(AppointmentRequestDto request) {

        appointmentValidator.nullAndRequestValidator(request);

        LocalDateTime start = request.getDateTime();
        appointmentValidator.validateDateNotInPast(start);

        LocalDateTime end = start.plusMinutes(request.getDurationMinutes());

        Barber barber = barberService.getBarberById(request.getBarberId());
        appointmentValidator.validateOverLapping(barber, start, end);

        Client client = clientRepository.findByPhone(request.getPhone()).orElseGet(() -> {

            Client newClient = new Client();

            newClient.setName(request.getName());
            newClient.setLastName(request.getLastName());
            newClient.setPhone(request.getPhone());

            return clientRepository.save(newClient);

        });

        Appointment appointment = new Appointment(client, request.getDurationMinutes(), request.getDateTime(), barber);

        return appointmentRepository.save(appointment);

    }

    // Cancelar turno

    @Override
    public void cancelAppointment(Long appointmentId) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Turn not found with id. " + appointmentId));

        appointmentValidator.validateCancelAppointment(appointment);

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment); // Guardar cambio de status

    }

    // Eliminar turno (hard delete)
    public void deleteAppoinment(Long appointmentId) {
        appointmentRepository.deleteById(appointmentId);
    }

    public List<AppointmentResponseDto> listByAllAppointments() {

        List<Appointment> allAppointments = appointmentRepository.findAll();

        return allAppointments.stream().map(appointmentMapper::toResponseDto).collect(Collectors.toList());
    }

}
