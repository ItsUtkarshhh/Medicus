package com.medicus.backend.service;

import com.medicus.backend.dto.LoginDTO;
import com.medicus.backend.dto.PatientRegistrationDTO;
import com.medicus.backend.dto.UserResponseDTO;
import com.medicus.backend.entity.Doctor;
//import com.medicus.backend.entity.Patient;
import com.medicus.backend.entity.Patient;
import com.medicus.backend.entity.User;
import com.medicus.backend.exceptions.*;
import com.medicus.backend.repository.DoctorRepository;
//import com.medicus.backend.repository.PatientRepository;
import com.medicus.backend.repository.PatientRepository;
import com.medicus.backend.repository.UserRepository;
import com.medicus.backend.dto.DoctorRegistrationDTO;
import com.medicus.backend.security.JwtUtils;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;


@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public String registerDoctor(DoctorRegistrationDTO dto) {
        LocalDate today = LocalDate.now();
        LocalDate dob = dto.getDateOfBirth();
        LocalDate minAllowedDate = today.minusYears(18);

        log.info("Received doctor registration request for email: {}", dto.getEmail());

        log.debug("Validating age and gender for dateOfBirth: {}, gender: {}", dto.getDateOfBirth(), dto.getGender());
        if (dob.isAfter(minAllowedDate)) {
            log.warn("Doctor age validation failed: DOB={}, must be before {}", dob, minAllowedDate);
            throw new BadRequestException("Doctor must be at least 18 years old.");
        }

        try {
            Doctor.Gender.valueOf(dto.getGender());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid gender value. Must be M, F, or O.");
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            log.warn("Password mismatch for email: {}", dto.getEmail());
            throw new BadRequestException("Passwords do not match.");
        }

        Optional<User> existingUserOpt = userRepository.findByEmail(dto.getEmail());

        if (existingUserOpt.isPresent()) {
            log.info("Existing user found for email: {}", dto.getEmail());
            User existingUser = existingUserOpt.get();

            if (existingUser.getRole() != User.Role.DOCTOR) {
                log.warn("Role mismatch: existing role={}, attempted role=DOCTOR", existingUser.getRole());
                throw new UserRoleMismatchException("Email already registered with a non-doctor role.");
            }

            Doctor doctor = doctorRepository.findByUser(existingUser)
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor record not found for the given user."));

            if (doctor.getStatus() == Doctor.DoctorStatus.ACTIVE) {
                log.warn("Doctor already active for email: {}", dto.getEmail());
                throw new AlreadyRegisteredException("Doctor already registered. Please login.");
            }

            log.info("Reactivating doctor account for email: {}", dto.getEmail());
            doctor.setStatus(Doctor.DoctorStatus.ACTIVE);

            log.debug("Updating doctor profile: name={}, phone={}", dto.getName(), dto.getPhoneNumber());
            doctor.setName(dto.getName());
            doctor.setPhoneNumber(dto.getPhoneNumber());
            doctor.setDateOfBirth(dob);
            doctor.setAge(Period.between(dob, today).getYears());
            doctor.setGender(Doctor.Gender.valueOf(dto.getGender()));

            doctorRepository.save(doctor);

            log.info("Doctor reactivation successful for email: {}", dto.getEmail());
            return "Doctor account reactivated successfully. Please login.";
        }

        if (doctorRepository.existsByPhoneNumber(dto.getPhoneNumber())) {
            log.warn("Phone number already registered: {}", dto.getPhoneNumber());
            throw new AlreadyRegisteredException("Phone number already registered.");
        }

        log.info("Creating new doctor user and profile for email: {}", dto.getEmail());
        log.debug("Saving user and doctor entities to database");

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(User.Role.DOCTOR);
        User savedUser = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setName(dto.getName());
        doctor.setEmail(dto.getEmail());
        doctor.setPhoneNumber(dto.getPhoneNumber());
        doctor.setDateOfBirth(dob);
        doctor.setAge(Period.between(dob, today).getYears());
        doctor.setGender(Doctor.Gender.valueOf(dto.getGender()));
        doctor.setUser(savedUser);
        doctor.setStatus(Doctor.DoctorStatus.ACTIVE);

        doctorRepository.save(doctor);

        log.info("Doctor registration successful for email: {}", dto.getEmail());
        return "Doctor registered successfully.";
    }

    public String registerPatient(PatientRegistrationDTO dto) {
        LocalDate today = LocalDate.now();
        LocalDate dob = dto.getDateOfBirth();

        log.info("Received patient registration request for email: {}", dto.getEmail());

        log.debug("Validating DOB and gender: DOB={}, gender={}", dto.getDateOfBirth(), dto.getGender());
        if (!dob.isBefore(today)) {
            log.warn("Invalid DOB: {}, must be before today", dob);
            throw new BadRequestException("Date of birth must be in the past.");
        }

        try {
            Patient.Gender.valueOf(dto.getGender());
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid Gender, must be M, F, or O.");
            throw new BadRequestException("Invalid gender value. Must be M, F, or O.");
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            log.warn("Password mismatch for email: {}", dto.getEmail());
            throw new BadRequestException("Passwords do not match.");
        }

        Optional<User> existingUserOpt = userRepository.findByEmail(dto.getEmail());

        if (existingUserOpt.isPresent()) {
            log.info("Existing user found for email: {}", dto.getEmail());
            User existingUser = existingUserOpt.get();

            if (existingUser.getRole() != User.Role.PATIENT) {
                log.warn("Role mismatch: existing role={}, attempted role=PATIENT", existingUser.getRole());
                throw new UserRoleMismatchException("Email already registered with a non-patient role.");
            }

            Patient patient = patientRepository.findByUser(existingUser)
                    .orElseThrow(() -> new ResourceNotFoundException("Patient record not found for the given user."));

            if (patient.getStatus() == Patient.PatientStatus.ACTIVE) {
                log.warn("Patient already active for email: {}", dto.getEmail());
                throw new AlreadyRegisteredException("Patient already registered. Please login.");
            }

            log.info("Reactivating patient account for email: {}", dto.getEmail());
            patient.setStatus(Patient.PatientStatus.ACTIVE);

            log.debug("Updating patient profile: name={}, phone={}", dto.getName(), dto.getPhoneNumber());
            patient.setName(dto.getName());
            patient.setPhoneNumber(dto.getPhoneNumber());
            patient.setDateOfBirth(dob);
            patient.setAge(Period.between(dob, today).getYears());
            patient.setGender(Patient.Gender.valueOf(dto.getGender()));

            patientRepository.save(patient);

            log.info("Patient reactivation successful for email: {}", dto.getEmail());
            return "Patient account reactivated successfully. Please login.";
        }

        if (patientRepository.existsByPhoneNumber(dto.getPhoneNumber())) {
            log.warn("Phone number already registered: {}", dto.getPhoneNumber());
            throw new AlreadyRegisteredException("Phone number already registered.");
        }

        log.info("Creating new patient user and profile for email: {}", dto.getEmail());
        log.debug("Saving user and patient entities to database");

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(User.Role.PATIENT);
        User savedUser = userRepository.save(user);

        Patient patient = new Patient();
        patient.setName(dto.getName());
        patient.setEmail(dto.getEmail());
        patient.setPhoneNumber(dto.getPhoneNumber());
        patient.setDateOfBirth(dob);
        patient.setAge(Period.between(dob, today).getYears());
        patient.setGender(Patient.Gender.valueOf(dto.getGender()));
        patient.setUser(savedUser);
        patient.setStatus(Patient.PatientStatus.ACTIVE);

        patientRepository.save(patient);

        log.info("Patient registration successful for email: {}", dto.getEmail());
        return "Patient registered successfully.";
    }

    public UserResponseDTO loginUser(LoginDTO dto, String expectedRole) {
        log.info("Login attempt for email: {} with expectedRole: {}", dto.getEmail(), expectedRole);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
            );
            log.debug("Authentication successful for email: {}", dto.getEmail());
        } catch (DisabledException e) {
            log.warn("Login failed: account disabled for email: {}", dto.getEmail());
            throw new UserInactiveException("Account is deactivated. Please register again.");
        } catch (BadCredentialsException e) {
            log.warn("Login failed: bad credentials for email: {}", dto.getEmail());
            throw new BadRequestException("Invalid credentials.");
        }

        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> {
                    log.warn("User not found for email: {}", dto.getEmail());
                    return new ResourceNotFoundException("User not found");
                });

        log.debug("User found: id={}, role={}", user.getId(), user.getRole());

        if (!user.getRole().name().equalsIgnoreCase(expectedRole)) {
            log.warn("Role mismatch during login: expected={}, actual={}", expectedRole, user.getRole());
            throw new UserRoleMismatchException("Role Mismatch");
        }

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );

        log.debug("Generating JWT token for user: {}", user.getEmail());
        String token = jwtUtils.generateToken(userDetails);

        log.info("Login successful for email: {}, role: {}", user.getEmail(), user.getRole());
        return new UserResponseDTO(user.getId(), user.getEmail(), user.getRole().name(), token);
    }
}