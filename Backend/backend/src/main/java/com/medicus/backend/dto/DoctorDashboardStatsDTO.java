package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DoctorDashboardStatsDTO {

    private Integer doctorId;
    private String doctorName;
    private Integer upcomingAppointmentsCount;
    private Integer cancelledAppointmentCount;
    private Integer completedAppointmentCount;

    public DoctorDashboardStatsDTO() {}

    public DoctorDashboardStatsDTO(Integer doctorId,
    		String doctorName,
    		Integer upcomingAppointmentsCount,
    		Integer cancelledAppointmentCount,
    		Integer completedAppointmentCount) {
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.upcomingAppointmentsCount = upcomingAppointmentsCount;
        this.cancelledAppointmentCount = cancelledAppointmentCount;
        this.completedAppointmentCount = completedAppointmentCount;
    }
}