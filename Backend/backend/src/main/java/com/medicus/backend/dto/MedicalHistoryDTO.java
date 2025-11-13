package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MedicalHistoryDTO {

    private String appointmentId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;

    private String doctorName;
    private String doctorSpeciality;

    private String concern;
    private String medications;
    private String feedback;

    public MedicalHistoryDTO() {}

    public MedicalHistoryDTO(String appointmentId,
                             LocalDate appointmentDate,
                             LocalTime appointmentTime,
                             String doctorName,
                             String doctorSpeciality,
                             String concern,
                             String medications,
                             String feedback) {
        this.appointmentId = appointmentId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.doctorName = doctorName;
        this.doctorSpeciality = doctorSpeciality;
        this.concern = concern;
        this.medications = medications;
        this.feedback = feedback;
    }
}
