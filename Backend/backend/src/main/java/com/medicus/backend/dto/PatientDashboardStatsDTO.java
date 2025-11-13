package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PatientDashboardStatsDTO {

    private Integer patientId;
    private String patientName;
    private Integer upcomingAppointmentsCount;
    private Integer cancelledAppointmentCount;
    private Integer completedAppointmentCount;

     public PatientDashboardStatsDTO() {}

    public PatientDashboardStatsDTO(Integer patientId,
    		String patientName,
    		Integer upcomingAppointmentsCount,
    		Integer cancelledAppointmentCount,
    		Integer completedAppointmentCount) {
        this.patientId = patientId;
        this.upcomingAppointmentsCount = upcomingAppointmentsCount;
        this.patientName = patientName;
        this.cancelledAppointmentCount = cancelledAppointmentCount;
        this.completedAppointmentCount = completedAppointmentCount;
    }
}