package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PatientAppointmentCardDTO {

    private String appointmentId;

    private String doctorName;
    private String doctorSpecialization;

    private LocalDate appointmentDate;
    private LocalTime appointmentTime;

    private String status;
    private String type;

     public PatientAppointmentCardDTO() {}

    public PatientAppointmentCardDTO(String appointmentId,
                                     String doctorName,
                                     String doctorSpecialization,
                                     LocalDate appointmentDate,
                                     LocalTime appointmentTime,
                                     String status,
                                     String type) {
        this.appointmentId = appointmentId;
        this.doctorName = doctorName;
        this.doctorSpecialization = doctorSpecialization;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.type = type;
    }
}