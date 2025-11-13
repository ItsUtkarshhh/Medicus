package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.medicus.backend.entity.Patient.BloodGroup;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;

@Data
public class PatientProfilePatchUpdateDTO {

    @NotNull(message = "Patient ID is required")
    private Integer patientId;

    private String name;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String bloodGroup;
    private String emergencyContact;


}
