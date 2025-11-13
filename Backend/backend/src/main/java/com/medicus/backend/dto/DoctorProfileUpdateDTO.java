package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data
public class DoctorProfileUpdateDTO {

    @NotNull(message = "Doctor ID is required")
    private Integer doctorId;

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Phone number must start with 6-9 and be 10 digits")
    private String phoneNumber;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "M|F|O", message = "Gender must be M, F, or O")
    private String gender;

    @NotBlank(message = "Speciality is required")
    private String speciality;

    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Years of experience must be non-negative")
    private Integer yearsOfExperience;

    @NotNull(message = "Consultation fees are required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Consultation fees must be positive")
    private Double consultationFees;

    @NotBlank(message = "Clinic address is required")
    private String clinicAddress;

    @NotBlank(message = "Language is required")
    private String language;
}