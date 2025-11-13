package com.medicus.backend.controller;

import com.medicus.backend.dto.MedicalHistoryDTO;
import com.medicus.backend.entity.MedicalHistory;
import com.medicus.backend.entity.Patient;
import com.medicus.backend.exceptions.ResourceNotFoundException;
import com.medicus.backend.repository.PatientRepository;
import com.medicus.backend.service.MedicalHistoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('PATIENT')")
@RequestMapping("/api/patient/medical-history")
@Tag(name="Medical History APIs Controller", description ="Medical History related APIs" )
public class MedicalHistoryController {

    private final MedicalHistoryService medicalHistoryService;
    private final PatientRepository patientRepository;


    private Patient getAuthenticatedPatient(Principal principal) {
        String email = principal.getName();
        log.debug("Fetching authenticated patient for email: {}", email);
        return patientRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Authenticated patient not found for email: {}", email);
                    return new ResourceNotFoundException("Authenticated patient not found");
                });
    }

    @GetMapping("/all")
    public ResponseEntity<List<MedicalHistoryDTO>> getFullHistory(Principal principal) {
        Patient patient = getAuthenticatedPatient(principal);
        log.info("Fetching full medical history for patientId: {}", patient.getPatientId());
        List<MedicalHistoryDTO> history = medicalHistoryService.getFullHistoryForPatient(patient);
        log.info("Fetched {} medical history records for patientId: {}", history.size(), patient.getPatientId());
        return ResponseEntity.ok(history);
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<MedicalHistoryDTO> getHistoryByAppointment(@PathVariable String appointmentId, Principal principal) {
        log.info("Fetching medical history for appointmentId: {}", appointmentId);
        MedicalHistoryDTO dto = medicalHistoryService.getHistoryByAppointmentId(appointmentId);
        log.info("Medical history fetched successfully for appointmentId: {}", appointmentId);
        return ResponseEntity.ok(dto);
    }
}
