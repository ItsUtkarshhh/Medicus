package com.medicus.backend.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.*;

@Data
public class AppointmentBookingDTO {

    @NotNull(message = "Patient ID is required")
    private Integer patientId;

    @NotNull(message = "Doctor ID is required")
    private Integer doctorId;

    @NotNull(message = "Appointment date is required")
    @FutureOrPresent(message = "Appointment date must be today or in the future")
    private LocalDate appointmentDate;

    @NotNull(message = "Appointment time is required")
    private LocalTime appointmentTime;

    @NotBlank(message = "Concern is required")
    @Size(max = 500, message = "Concern must be under 500 characters")
    private String concern;

    @NotBlank(message = "Appointment type is required")
    @Pattern(regexp = "In Person|Online", message = "Type must be 'In Person' or 'Online'")
    private String type;

    @NotBlank(message = "Payment method is required")
    @Pattern(regexp = "Card|UPI|Cash", message = "Payment method must be 'Card', 'UPI', or 'Cash'")
    private String paymentMethod;

    @Size(max = 300, message = "Allergies must be under 300 characters")
    private String allergies;

     public AppointmentBookingDTO() {}

    public AppointmentBookingDTO(Integer patientId, Integer doctorId, LocalDate appointmentDate,
                                 LocalTime appointmentTime, String concern, String type,
                                 String paymentMethod, String allergies) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.concern = concern;
        this.type = type;
        this.paymentMethod = paymentMethod;
        this.allergies = allergies;
    }
}
