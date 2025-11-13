package com.medicus.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "appointments")
@Data
public class Appointments {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "appointment_id", unique = true, nullable = false)
    @NotBlank(message = "Appointment ID cannot be blank")
    private String appointmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    @NotNull(message = "Patient is required")
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    @NotNull(message = "Doctor is required")
    private Doctor doctor;

    @Column(name = "appointment_date", nullable = false)
    @NotNull(message = "Appointment date is required")
    private LocalDate appointmentDate;

    @Column(name = "appointment_time", nullable = false)
    @NotNull(message = "Appointment time is required")
    private LocalTime appointmentTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.SCHEDULED;

    @Column(columnDefinition = "TEXT")
    private String concern;

    @Column(length = 20)
    @Pattern(regexp = "In Person|Online", message = "Type must be 'In Person' or 'Online'")
    private String type;

    @Column(name = "payment_method", length = 50)
    @Pattern(regexp = "Card|UPI|Cash", message = "Payment method must be 'Card', 'UPI', or 'Cash'")
    private String paymentMethod;

    @Column(columnDefinition = "TEXT")
    private String allergies;

    @Column(columnDefinition = "TEXT")
    private String medications;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "last_modified_by", length = 20)
    @Pattern(regexp = "PATIENT|DOCTOR", message = "Last modified by must be 'PATIENT' or 'DOCTOR'")
    private String lastModifiedBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Status {
        SCHEDULED,
        COMPLETED,
        CANCELLED,
        RESCHEDULED
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Appointments() {}

    public Appointments(String appointmentId,
                        Patient patient,
                        Doctor doctor,
                        LocalDate appointmentDate,
                        LocalTime appointmentTime,
                        Status status,
                        String concern,
                        String type,
                        String paymentMethod,
                        String allergies,
                        String medications,
                        String feedback,
                        String lastModifiedBy) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.concern = concern;
        this.type = type;
        this.paymentMethod = paymentMethod;
        this.allergies = allergies;
        this.medications = medications;
        this.feedback = feedback;
        this.lastModifiedBy = lastModifiedBy;
    }
}