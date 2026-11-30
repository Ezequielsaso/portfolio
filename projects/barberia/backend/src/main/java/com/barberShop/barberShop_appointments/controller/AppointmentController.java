package com.barberShop.barberShop_appointments.controller;

import com.barberShop.barberShop_appointments.service.AppointmentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.barberShop.barberShop_appointments.Dto.AppointmentRequestDto;
import com.barberShop.barberShop_appointments.Dto.AppointmentResponseDto;
import com.barberShop.barberShop_appointments.mapper.AppointmentMapper;
import com.barberShop.barberShop_appointments.model.Appointment;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentMapper turnMapper;

    private final AppointmentService turnService;

    public AppointmentController(AppointmentService turnService, AppointmentMapper turnMapper) {

        this.turnService = turnService;
        this.turnMapper = turnMapper;
    }

    @PostMapping()
    public ResponseEntity<?> createTurn(@RequestBody AppointmentRequestDto requestDto) {

    Appointment createdTurn = turnService.createAppointment(requestDto);
    AppointmentResponseDto responseDto = turnMapper.toResponseDto(createdTurn);

    URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(createdTurn.getId())
            .toUri();

    return ResponseEntity.created(location).body(responseDto);


    }

    @GetMapping()
    public List<AppointmentResponseDto> getAllAppointments() {

        return turnService.listByAllAppointments();

    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteTurn(@PathVariable Long id) {

        turnService.deleteAppoinment(id);

        return ResponseEntity.noContent().build();

    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelTurn(@PathVariable Long id) {
        turnService.cancelAppointment(id);
        return ResponseEntity.ok().build();
    }

}
