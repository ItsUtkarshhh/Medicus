package com.medicus.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "doctors")
@Data
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "doctor_id")
    private Integer doctorId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;

    @Column(name = "age")
    private Integer age;

    @Column(name = "speciality")
    private String speciality;

    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;

    @Column(name = "consultation_fees")
    private Double consultationFees;

    @Column(name = "clinic_address", columnDefinition = "TEXT")
    private String clinicAddress;

    @Column(name = "language")
    private String language;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DoctorStatus status = DoctorStatus.ACTIVE;

    public enum Gender {
        M, F, O
    }
    public enum DoctorStatus {
        ACTIVE,
        INACTIVE
    }

     public Doctor() {}

    public Doctor(String name,
                  String email,
                  String phoneNumber,
                  LocalDate dateOfBirth,
                  Gender gender,
                  Integer age,
                  String speciality,
                  Integer yearsOfExperience,
                  Double consultationFees,
                  String clinicAddress,
                  String language,
                  User user,
                  DoctorStatus status) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.age = age;
        this.speciality = speciality;
        this.yearsOfExperience = yearsOfExperience;
        this.consultationFees = consultationFees;
        this.clinicAddress = clinicAddress;
        this.language = language;
        this.user = user;
        this.status = status;
    }
}