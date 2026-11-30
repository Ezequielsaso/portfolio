package com.barberShop.barberShop_appointments.Dto;

import java.time.LocalDateTime;
import com.barberShop.barberShop_appointments.model.AppointmentStatus;

public class AppointmentResponseDto {

    private final Long id;
    private final LocalDateTime dateTime;
    private final Integer durationMinutes;
    private final AppointmentStatus status;

    private final String clientFullName;
    private final String clientPhone;
    private final String barberName;

    public AppointmentResponseDto(
            Long id,
            LocalDateTime dateTime,
            Integer durationMinutes,
            AppointmentStatus status,
            String clientFullName,
            String clientPhone,
            String barberName) {

        this.id = id;
        this.dateTime = dateTime;
        this.durationMinutes = durationMinutes;
        this.status = status;
        this.clientFullName = clientFullName;
        this.clientPhone = clientPhone;
        this.barberName = barberName;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public String getClientFullName() {
        return clientFullName;
    }

    public String getClientPhone() {
        return clientPhone;
    }

    public String getBarberName() {
        return barberName;
    }

}
