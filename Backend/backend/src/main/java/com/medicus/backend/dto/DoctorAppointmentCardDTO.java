package com.medicus.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DoctorAppointmentCardDTO {

    private String appointmentId;
    private String patientName;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String status;
    private String type;
    private String concern;
    private String allergies;

     public DoctorAppointmentCardDTO() {}

    public DoctorAppointmentCardDTO(String appointmentId,
                                    String patientName,
                                    LocalDate appointmentDate,
                                    LocalTime appointmentTime,
                                    String status,
                                    String type,
                                    String concern,
                                    String allergies) {
        this.appointmentId = appointmentId;
        this.patientName = patientName;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.type = type;
        this.concern = concern;
        this.allergies = allergies;
    }
}
