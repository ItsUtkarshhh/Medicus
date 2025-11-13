package com.medicus.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
public class LeaveDatesSaveRequestDTO {

    @NotNull(message = "Doctor ID is required")
    private Integer doctorId;

    @NotNull(message = "Leave dates list cannot be null")
    private List<LocalDate> leaveDates;

    public LeaveDatesSaveRequestDTO() {}

    public LeaveDatesSaveRequestDTO(Integer doctorId, List<LocalDate> leaveDates) {
        this.doctorId = doctorId;
        this.leaveDates = leaveDates;
    }
}