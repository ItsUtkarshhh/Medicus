package com.medicus.backend.controller;

import com.medicus.backend.dto.*;
import com.medicus.backend.service.AppointmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@PreAuthorize("hasRole('PATIENT')")
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/patient/appointments")
@Tag(name="Patient Appointment APIs Controller", description ="Patient Appointment related APIs" )
public class PatientAppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/book")
    public ResponseEntity<AppointmentBookingResponseDTO> bookAppointment(@Valid @RequestBody AppointmentBookingDTO dto) {
        log.info("Booking appointment for patientId: {} with doctorId: {} on {}", dto.getPatientId(), dto.getDoctorId(), dto.getAppointmentDate());
        AppointmentBookingResponseDTO response = appointmentService.bookAppointment(dto);
        log.info("Appointment booked successfully: appointmentId={}, status={}", response.getAppointmentId(), response.getStatus());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<PatientAppointmentCardDTO>> getUpcomingAppointments(@RequestParam Integer patientId) {
        log.info("Fetching upcoming appointments for patientId: {}", patientId);
        List<PatientAppointmentCardDTO> appointments = appointmentService.getUpcomingAppointmentsForPatient(patientId);
        log.info("Fetched {} upcoming appointments for patientId: {}", appointments.size(), patientId);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/completed")
    public ResponseEntity<List<PatientAppointmentCardDTO>> getCompletedAppointments(@RequestParam Integer patientId) {
        log.info("Fetching completed appointments for patientId: {}", patientId);
        List<PatientAppointmentCardDTO> appointments = appointmentService.getRecentCompletedAppointmentsForPatient(patientId);
        log.info("Fetched {} completed appointments for patientId: {}", appointments.size(), patientId);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/cancelled")
    public ResponseEntity<List<PatientAppointmentCardDTO>> getCancelledAppointments(@RequestParam Integer patientId) {
        log.info("Fetching cancelled appointments for patientId: {}", patientId);
        List<PatientAppointmentCardDTO> appointments = appointmentService.getRecentCancelledAppointmentsForPatient(patientId);
        log.info("Fetched {} cancelled appointments for patientId: {}", appointments.size(), patientId);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/details/{appointmentId}")
    public ResponseEntity<PatientAppointmentsDetailsDTO> getAppointmentDetails(@PathVariable String appointmentId) {
        log.info("Fetching appointment details for appointmentId: {}", appointmentId);
        PatientAppointmentsDetailsDTO details = appointmentService.getAppointmentDetailsForPatient(appointmentId);
        log.info("Appointment details fetched for appointmentId: {}", appointmentId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<PatientDashboardStatsDTO> getPatientDashboardStats(@RequestParam Integer patientId) {
        log.info("Fetching dashboard stats for patientId: {}", patientId);
        PatientDashboardStatsDTO stats = appointmentService.getDashboardStatsForPatient(patientId);
        log.info("Dashboard stats fetched for patientId: {}", patientId);
        return ResponseEntity.ok(stats);
    }
}
