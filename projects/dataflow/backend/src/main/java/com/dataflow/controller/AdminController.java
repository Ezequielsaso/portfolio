package com.dataflow.controller;

import com.dataflow.entity.Role;
import com.dataflow.entity.User;
import com.dataflow.dto.ImportDtos.UserResponse;
import com.dataflow.exception.ApiException;
import com.dataflow.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserRepository users;

    public AdminController(UserRepository users) {
        this.users = users;
    }

    @GetMapping
    public List<UserResponse> all() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }

    @PatchMapping("/{id}/role")
    public UserResponse changeRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        User user = users.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        try {
            user.setRole(Role.valueOf(body.get("role").toUpperCase()));
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Rol inválido");
        }
        return UserResponse.from(users.save(user));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!users.existsById(id)) throw new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        users.deleteById(id);
    }
}
