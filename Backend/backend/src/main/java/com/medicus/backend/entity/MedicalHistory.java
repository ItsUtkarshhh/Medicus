package com.medicus.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_history")
@Data
public class MedicalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", referencedColumnName = "id", nullable = false)
    private Appointments appointment;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "appointment_time", nullable = false)
    private LocalTime appointmentTime;

    @Column(columnDefinition = "TEXT")
    private String concern;

    @Column(columnDefinition = "TEXT")
    private String medications;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Enumerated(EnumType.STRING)
    @Column(name = "doctor_active", nullable = false)
    private DoctorStatus doctorActive = DoctorStatus.ACTIVE;

    public enum DoctorStatus {
        ACTIVE,
        INACTIVE
    }

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public MedicalHistory() {}

    public MedicalHistory(Patient patient,
                          Doctor doctor,
                          Appointments appointment,
                          LocalDate appointmentDate,
                          LocalTime appointmentTime,
                          String concern,
                          String medications,
                          String feedback,
                          DoctorStatus doctorActive,
                          LocalDateTime createdAt) {
        this.patient = patient;
        this.doctor = doctor;
        this.appointment = appointment;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.concern = concern;
        this.medications = medications;
        this.feedback = feedback;
        this.doctorActive = doctorActive;
        this.createdAt = createdAt;
    }
}
