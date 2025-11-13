package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import lombok.*;

@Data
public class AppointmentRescheduleDTO {

    @NotBlank(message = "Appointment ID is required")
    private String appointmentId;

    @NotNull(message = "New appointment date is required")
    private LocalDate newDate;

    @NotNull(message = "New appointment time is required")
    private LocalTime newTime;

     public AppointmentRescheduleDTO() {}

    public AppointmentRescheduleDTO(String appointmentId, LocalDate newDate, LocalTime newTime) {
        this.appointmentId = appointmentId;
        this.newDate = newDate;
        this.newTime = newTime;
    }
}