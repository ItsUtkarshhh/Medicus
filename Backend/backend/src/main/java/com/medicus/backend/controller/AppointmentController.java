package com.medicus.backend.controller;

import com.medicus.backend.dto.AppointmentRescheduleDTO;
import com.medicus.backend.dto.AppointmentCancelDTO;
import com.medicus.backend.service.AppointmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR')") 
@RequiredArgsConstructor
@RequestMapping("/appointments")
@Tag(name="General Appointment APIs Controller", description ="General Appointment related APIs" )
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/reschedule")
    public ResponseEntity<String> rescheduleAppointment(@Valid @RequestBody AppointmentRescheduleDTO dto) {
        log.info("Reschedule request received for appointmentId: {} to newDate: {}", dto.getAppointmentId(), dto.getNewDate());
        appointmentService.rescheduleAppointment(dto);
        log.info("Appointment {} rescheduled successfully", dto.getAppointmentId());
        return ResponseEntity.ok("Appointment rescheduled successfully.");
    }

    @PostMapping("/cancel")
    public ResponseEntity<String> cancelAppointment(@Valid @RequestBody AppointmentCancelDTO dto) {
        log.info("Cancellation request received for appointmentId: {}", dto.getAppointmentId());
        appointmentService.cancelAppointment(dto);
        log.info("Appointment {} cancelled successfully", dto.getAppointmentId());
        return ResponseEntity.ok("Appointment cancelled successfully.");
    }
}
