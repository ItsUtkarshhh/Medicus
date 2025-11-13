package com.medicus.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;

@Entity
@Table(name = "doctor_manage_schedule")
@Data
public class DoctorManageSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "unavailable_date", nullable = false)
    private LocalDate unavailableDate;

     public DoctorManageSchedule() {}

    public DoctorManageSchedule(Doctor doctor, LocalDate unavailableDate) {
        this.doctor = doctor;
        this.unavailableDate = unavailableDate;
    }
}
