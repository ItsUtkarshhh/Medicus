package com.medicus.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorPublicProfileDTO {
    private Integer doctorId;
    private String name;
    private String speciality;
    private String phoneNumber;
    private Integer yearsOfExperience;
    private String language;
    private Double consultationFees;
}
