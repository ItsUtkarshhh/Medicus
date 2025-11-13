package com.medicus.backend.controller;

import com.medicus.backend.dto.LeaveDatesSaveRequestDTO;
import com.medicus.backend.service.DoctorScheduleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@PreAuthorize("hasAnyRole('DOCTOR')")
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/doctors")
@Tag(name="Doctor Schedule APIs Controller", description ="Doctor Schedule related APIs" )
public class DoctorScheduleController {

    private final DoctorScheduleService scheduleService;

    @PostMapping("/{doctorId}/leave-dates")
    public ResponseEntity<Void> saveLeaveDates(@PathVariable Integer doctorId, @RequestBody LeaveDatesSaveRequestDTO dto) {
        log.info("Received leave dates submission for doctorId: {} with dates: {}", doctorId, dto.getLeaveDates());
        dto.setDoctorId(doctorId);
        scheduleService.saveLeaveDates(dto);
        log.info("Leave dates saved successfully for doctorId: {}", doctorId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'PATIENT')")
    @GetMapping("/{doctorId}/leave-dates")
    public ResponseEntity<List<LocalDate>> getLeaveDates(@PathVariable Integer doctorId) {
        log.info("Fetching leave dates for doctorId: {}", doctorId);
        List<LocalDate> leaveDates = scheduleService.getLeaveDates(doctorId);
        log.info("Fetched {} leave dates for doctorId: {}", leaveDates.size(), doctorId);
        return ResponseEntity.ok(leaveDates);
    }

    @GetMapping("/{doctorId}/leave-dates/{date}")
    public ResponseEntity<Boolean> isDoctorOnLeave(@PathVariable Integer doctorId, @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("Checking leave status for doctorId: {} on date: {}", doctorId, date);
        boolean isOnLeave = scheduleService.isDoctorOnLeave(doctorId, date);
        log.info("DoctorId: {} is {} on {}", doctorId, isOnLeave ? "on leave" : "available", date);
        return ResponseEntity.ok(isOnLeave);
    }
}