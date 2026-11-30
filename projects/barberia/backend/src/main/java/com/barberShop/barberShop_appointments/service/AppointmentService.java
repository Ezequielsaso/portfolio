package com.barberShop.barberShop_appointments.service;

import com.barberShop.barberShop_appointments.Dto.AppointmentRequestDto;
import com.barberShop.barberShop_appointments.Dto.AppointmentResponseDto;
import com.barberShop.barberShop_appointments.model.Appointment;

import java.util.List;

public interface AppointmentService {

    Appointment createAppointment(AppointmentRequestDto request);

    void cancelAppointment(Long appointmentId);

    void deleteAppoinment(Long appointmentId);

    List<AppointmentResponseDto> listByAllAppointments();

}