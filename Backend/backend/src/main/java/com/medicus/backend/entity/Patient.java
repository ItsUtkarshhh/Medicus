package com.medicus.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "patients")
@Data
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "patient_id")
    private Integer patientId;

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

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_group")
    private BloodGroup bloodGroup;

    @Column(name = "emergency_contact")
    private String emergencyContact;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private PatientStatus status = PatientStatus.ACTIVE;

    public enum Gender {
        M, F, O
    }

    public enum BloodGroup {
        A_POS, A_NEG, B_POS, B_NEG, AB_POS, AB_NEG, O_POS, O_NEG
    }

    public enum PatientStatus {
        ACTIVE,
        INACTIVE
    }

    public Patient() {}

    public Patient(String name,
                   String email,
                   String phoneNumber,
                   LocalDate dateOfBirth,
                    Gender gender,
                   Integer age,
                   String address,
                   BloodGroup bloodGroup,
                   String emergencyContact,
                   User user,
                   PatientStatus status) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.age = age;
        this.address = address;
        this.bloodGroup = bloodGroup;
        this.emergencyContact = emergencyContact;
        this.user = user;
        this.status = status;
    }
    
    public boolean isProfileComplete() {
        return name != null && !name.trim().isEmpty()
            && gender != null
            && email != null
            && phoneNumber != null
            && bloodGroup != null
            && dateOfBirth != null;
    }
}