package com.medicus.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
public class DoctorAppointmentCompletionDTO {

    @NotBlank(message = "Appointment ID is required")
    private String appointmentId;

    @NotBlank(message = "Medications must not be blank")
    private String medications;

    @NotBlank(message = "Feedback must not be blank")
    private String feedback;

    public DoctorAppointmentCompletionDTO() {}

    public DoctorAppointmentCompletionDTO(String appointmentId, String medications, String feedback) {
        this.appointmentId = appointmentId;
        this.medications = medications;
        this.feedback = feedback;
    }
}