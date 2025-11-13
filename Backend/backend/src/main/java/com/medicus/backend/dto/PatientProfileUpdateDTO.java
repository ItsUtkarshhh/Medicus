package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.medicus.backend.entity.Patient;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data
public class PatientProfileUpdateDTO {
    @NotNull(message = "Patient ID is required")
    private Integer patientId;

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

    @NotBlank(message = "Address is required")
    private String address;

    @NotNull(message = "Blood group is required")
    private String bloodGroup;

    @NotBlank(message = "Emergency contact is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Emergency contact must start with 6-9 and be 10 digits")
    private String emergencyContact;

     public PatientProfileUpdateDTO() {}

    public PatientProfileUpdateDTO(String name,
                                   String email,
                                   String phoneNumber,
                                   LocalDate dateOfBirth,
                                   String gender,
                                   String address,
                                   String bloodGroup,
                                   String emergencyContact) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.address = address;
        this.bloodGroup = bloodGroup;
        this.emergencyContact = emergencyContact;
    }
}