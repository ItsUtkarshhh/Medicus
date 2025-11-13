package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.medicus.backend.entity.Patient;
import java.time.LocalDate;
import lombok.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PatientProfileDTO {

    private Integer patientId;
    private Integer userId;
    private String name;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;

    private Integer age;

    private String bloodGroup;
    private String emergencyContact;

     public PatientProfileDTO() {}

    public PatientProfileDTO(Patient patient) {
        this.patientId = patient.getPatientId();
        this.userId = patient.getUser().getId();
        this.name = patient.getName();
        this.email = patient.getEmail();
        this.phoneNumber = patient.getPhoneNumber();
        this.dateOfBirth = patient.getDateOfBirth();
        this.gender = (patient.getGender() != null) ? patient.getGender().name() : null;
        this.age = patient.getAge();
        this.bloodGroup = (patient.getBloodGroup() != null) ? patient.getBloodGroup().name() : null;
        this.emergencyContact = patient.getEmergencyContact();
    }
}