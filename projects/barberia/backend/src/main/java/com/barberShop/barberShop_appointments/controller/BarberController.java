package com.barberShop.barberShop_appointments.controller;

import java.net.URI;
import java.util.List;

import com.barberShop.barberShop_appointments.service.impl.BarberServiceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import com.barberShop.barberShop_appointments.Dto.BarberRequestDto;
import com.barberShop.barberShop_appointments.Dto.BarberResponseDto;
import com.barberShop.barberShop_appointments.mapper.BarberMapper;
import com.barberShop.barberShop_appointments.model.Barber;


@RestController
@RequestMapping("/barbers")
public class BarberController {

    private final BarberMapper barberMapper;
    private final BarberServiceImpl barberService;

    public BarberController(BarberMapper barberMapper, BarberServiceImpl barberService) {
        this.barberMapper = barberMapper;
        this.barberService = barberService;
    }

    @PostMapping
    public ResponseEntity<?> createBarber(@RequestBody BarberRequestDto requestDto) {

        try {

            Barber createdBarber = barberService.createBarber(requestDto);
            BarberResponseDto responseDto = barberMapper.toResponseDto(createdBarber);


            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(createdBarber.getId())
                    .toUri();
            return ResponseEntity.created(location).body(responseDto);


        } catch (Exception e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBarber(@PathVariable Long id, @RequestBody BarberRequestDto requestDto) {
        try {
            Barber updatedBarber = barberService.updateBarber(id, requestDto);
            BarberResponseDto responseDto = barberMapper.toResponseDto(updatedBarber);
            return ResponseEntity.ok(responseDto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBarber(@PathVariable Long id) {

        barberService.deleteBarber(id);
        return ResponseEntity.noContent().build();


    }

    @GetMapping
    public List<BarberResponseDto> getAllBarbers() {

        return barberService.listByAllBarbers();
    }
}
