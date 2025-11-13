package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.medicus.backend.entity.Doctor;
import java.time.LocalDate;
import lombok.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DoctorProfileDTO {

    private Integer doctorId;
    private Integer userId;
    private String name;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private Integer age;
    private String speciality;
    private Integer yearsOfExperience;
    private Double consultationFees;
    private String clinicAddress;
    private String language;

     public DoctorProfileDTO() {}

    public DoctorProfileDTO(Doctor doctor) {
        this.doctorId = doctor.getDoctorId();
        this.userId = doctor.getUser().getId();
        this.name = doctor.getName();
        this.email = doctor.getEmail();
        this.phoneNumber = doctor.getPhoneNumber();
        this.dateOfBirth = doctor.getDateOfBirth();
        this.gender = (doctor.getGender() != null) ? doctor.getGender().name() : null;
        this.age = doctor.getAge();
        this.speciality = doctor.getSpeciality();
        this.yearsOfExperience = doctor.getYearsOfExperience();
        this.consultationFees = doctor.getConsultationFees();
        this.clinicAddress = doctor.getClinicAddress();
        this.language = doctor.getLanguage();
    }
}
