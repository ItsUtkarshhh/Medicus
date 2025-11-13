package com.medicus.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
public class AppointmentCancelDTO {

    @NotBlank(message = "Appointment ID is required")
    private String appointmentId;

     public AppointmentCancelDTO() {}

    public AppointmentCancelDTO(String appointmentId) {
         this.appointmentId = appointmentId;
    }
}
