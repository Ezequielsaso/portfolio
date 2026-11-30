package com.barberShop.barberShop_appointments.mapper;

import org.springframework.stereotype.Component;

import com.barberShop.barberShop_appointments.Dto.AppointmentRequestDto;
import com.barberShop.barberShop_appointments.Dto.AppointmentResponseDto;
import com.barberShop.barberShop_appointments.model.Appointment;

@Component
public class AppointmentMapper {

    public Appointment toEntity(AppointmentRequestDto requestDto) {
        if (requestDto == null) {
            throw new IllegalArgumentException("TurnRequestDto cannot be null");
        }

        Appointment turn = new Appointment();
        turn.setDateTime(requestDto.getDateTime());
        turn.setDurationMinutes(requestDto.getDurationMinutes());

        return turn;
    }

    public AppointmentResponseDto toResponseDto(Appointment turn) {

        if (turn == null) {
            throw new IllegalArgumentException("Turn cannot be null");
        }

        var client = turn.getClient();
        var barber = turn.getBarber();

        String clientFullName = client.getName() + " " + client.getLastName();

        return new AppointmentResponseDto(
                turn.getId(),
                turn.getDateTime(),
                turn.getDurationMinutes(),
                turn.getStatus(),
                clientFullName,
                client.getPhone(),
                barber.getName());
    }
}
