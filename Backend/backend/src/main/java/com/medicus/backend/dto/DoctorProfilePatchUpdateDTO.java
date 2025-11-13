package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.*;

@Data
public class DoctorProfilePatchUpdateDTO {

    @NotNull(message = "Doctor ID is required")
    private Integer doctorId;

    private String name;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private String speciality;
    private Integer yearsOfExperience;
    private Double consultationFees;
    private String clinicAddress;
    private String language;
}
