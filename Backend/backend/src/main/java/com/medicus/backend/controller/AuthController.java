package com.medicus.backend.controller;

import com.medicus.backend.dto.*;
import com.medicus.backend.entity.User;
import com.medicus.backend.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@Slf4j
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name="Authentication Controller APIs",description ="APIs for Doctor Register/Login and Patient Register/Login")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/doctor")
    public ResponseEntity<String> registerDoctor(@Valid @RequestBody DoctorRegistrationDTO dto) {
        log.info("Doctor registration attempt: {}", dto.getEmail());
        String message = authService.registerDoctor(dto);
        log.info("Doctor registered successfully: {}", dto.getEmail());
        return ResponseEntity.status(201).body(message);
    }

    @PostMapping("/login/doctor")
    public ResponseEntity<UserResponseDTO> loginDoctor(@Valid @RequestBody LoginDTO dto) {
        log.info("Doctor login attempt: {}", dto.getEmail());
        UserResponseDTO response = authService.loginUser(dto, "DOCTOR");
        log.info("Doctor login successful: {}", dto.getEmail());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register/patient")
    public ResponseEntity<String> registerPatient(@Valid @RequestBody PatientRegistrationDTO dto) {
        log.info("Patient registration attempt: {}", dto.getEmail());
        String message = authService.registerPatient(dto);
        log.info("Patient registered successfully: {}", dto.getEmail());
        return ResponseEntity.status(201).body(message);
    }

    @PostMapping("/login/patient")
    public ResponseEntity<UserResponseDTO> loginPatient(@Valid @RequestBody LoginDTO dto) {
        log.info("Patient login attempt: {}", dto.getEmail());
        UserResponseDTO response = authService.loginUser(dto, "PATIENT");
        log.info("Patient login successful: {}", dto.getEmail());
        return ResponseEntity.ok(response);
    }
}