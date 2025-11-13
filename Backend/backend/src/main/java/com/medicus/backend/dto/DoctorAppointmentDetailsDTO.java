package com.medicus.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DoctorAppointmentDetailsDTO {

    private String appointmentId;
    private Integer patientId;
    private String patientName;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String status;
    private String type;
    private String paymentMethod;
    private String concern;
    private String allergies;
    private String medications;
    private String feedback;

     public DoctorAppointmentDetailsDTO() {}

    public DoctorAppointmentDetailsDTO(String appointmentId,
    								   Integer patientId,
                                       String patientName,
                                       LocalDate appointmentDate,
                                       LocalTime appointmentTime,
                                       String status,
                                       String type,
                                       String paymentMethod,
                                       String concern,
                                       String allergies,
                                       String medications,
                                       String feedback) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.type = type;
        this.paymentMethod = paymentMethod;
        this.concern = concern;
        this.allergies = allergies;
        this.medications = medications;
        this.feedback = feedback;
    }
}
