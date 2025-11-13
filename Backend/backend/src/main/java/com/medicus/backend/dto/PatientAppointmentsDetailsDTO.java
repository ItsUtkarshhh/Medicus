package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PatientAppointmentsDetailsDTO {

    private String appointmentId;
    private Integer doctorId;

    private String doctorName;
    private String doctorSpecialization;

    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String status;
    private String type;
    private String paymentMethod;

    private String concern;
    private String allergies;

    private String medications;
    private String feedback;

     public PatientAppointmentsDetailsDTO() {}

    public PatientAppointmentsDetailsDTO(String appointmentId,
    									 Integer doctorId,
                                         String doctorName,
                                         String doctorSpecialization,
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
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.doctorSpecialization = doctorSpecialization;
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
