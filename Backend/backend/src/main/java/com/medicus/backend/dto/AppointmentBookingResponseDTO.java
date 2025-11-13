package com.medicus.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AppointmentBookingResponseDTO {

    private String appointmentId;
    private String doctorName;
    private String specialization;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String type;
    private String paymentMethod;
    private String status;
    private String concern;

     public AppointmentBookingResponseDTO() {}

    public AppointmentBookingResponseDTO(String appointmentId,
                                         String doctorName,
                                         String specialization,
                                         LocalDate appointmentDate,
                                         LocalTime appointmentTime,
                                         String type,
                                         String paymentMethod,
                                         String status,
                                         String concern) {
        this.appointmentId = appointmentId;
        this.doctorName = doctorName;
        this.specialization = specialization;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.type = type;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.concern = concern;
    }
}
