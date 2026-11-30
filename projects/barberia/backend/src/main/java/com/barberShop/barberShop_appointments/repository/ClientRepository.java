package com.barberShop.barberShop_appointments.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.barberShop.barberShop_appointments.model.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByPhone(String phone);

    Boolean existsByPhone(String phone);

}
