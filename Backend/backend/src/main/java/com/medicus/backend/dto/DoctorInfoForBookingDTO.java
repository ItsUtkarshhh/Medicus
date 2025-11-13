package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DoctorInfoForBookingDTO {

    private Integer doctorId;
    private String doctorName;
    private String specialization;
    private String qualification;
    private String experience;
    private String consultationFee;
    private String clinicAddress;

     public DoctorInfoForBookingDTO() {}

    public DoctorInfoForBookingDTO(Integer doctorId, String doctorName, String specialization,
                                   String qualification, String experience, String consultationFee,
                                   String clinicAddress) {
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.specialization = specialization;
        this.qualification = qualification;
        this.experience = experience;
        this.consultationFee = consultationFee;
        this.clinicAddress = clinicAddress;
    }
}
