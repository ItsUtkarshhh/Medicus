package com.medicus.backend.controller;

import com.medicus.backend.dto.DoctorAppointmentCardDTO;
import com.medicus.backend.dto.DoctorAppointmentCompletionDTO;
import com.medicus.backend.dto.DoctorAppointmentDetailsDTO;
import com.medicus.backend.dto.DoctorDashboardStatsDTO;
import com.medicus.backend.service.AppointmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@PreAuthorize("hasRole('DOCTOR')")
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/doctor/appointments")
@Tag(name="Doctor Appointment APIs Controller", description ="Doctor Appointment related APIs" )
public class DoctorAppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping("/upcoming")
    public ResponseEntity<List<DoctorAppointmentCardDTO>> getUpcomingAppointments(@RequestParam Integer doctorId) {
        List<DoctorAppointmentCardDTO> appointments = appointmentService.getUpcomingAppointmentsForDoctor(doctorId);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/completed")
    public ResponseEntity<List<DoctorAppointmentCardDTO>> getCompletedAppointments(@RequestParam Integer doctorId) {
        List<DoctorAppointmentCardDTO> appointments = appointmentService.getRecentCompletedAppointmentsForDoctor(doctorId);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/cancelled")
    public ResponseEntity<List<DoctorAppointmentCardDTO>> getCancelledAppointments(@RequestParam Integer doctorId) {
        List<DoctorAppointmentCardDTO> appointments = appointmentService.getRecentCancelledAppointmentsForDoctor(doctorId);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/details/{appointmentId}")
    public ResponseEntity<DoctorAppointmentDetailsDTO> getAppointmentDetails(@PathVariable String appointmentId) {
        DoctorAppointmentDetailsDTO details = appointmentService.getAppointmentDetailsForDoctor(appointmentId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<DoctorDashboardStatsDTO> getDoctorDashboardStats(@RequestParam Integer doctorId) {
        DoctorDashboardStatsDTO stats = appointmentService.getDashboardStatsForDoctor(doctorId);
        return ResponseEntity.ok(stats);
    }

    @PostMapping("/complete")
    public ResponseEntity<String> completeAppointment(@Valid @RequestBody DoctorAppointmentCompletionDTO dto) {
        appointmentService.completeAppointmentByDoctor(dto);
        return ResponseEntity.ok("Appointment marked as COMPLETED successfully.");
    }
}