package com.medicus.backend.dto;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeaveDatesResponseDTO {

    private Integer doctorId;
    private List<LocalDate> leaveDates;

    public LeaveDatesResponseDTO() {}

    public LeaveDatesResponseDTO(Integer doctorId, List<LocalDate> leaveDates) {
        this.doctorId = doctorId;
        this.leaveDates = leaveDates;
    }
}
