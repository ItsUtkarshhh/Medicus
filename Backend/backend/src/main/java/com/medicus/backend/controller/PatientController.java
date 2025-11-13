package com.medicus.backend.controller;

import com.medicus.backend.dto.DoctorProfileDTO;
import com.medicus.backend.dto.DoctorPublicProfileDTO;
import com.medicus.backend.dto.PatientProfilePatchUpdateDTO;
import com.medicus.backend.dto.PatientProfileDTO;
import com.medicus.backend.dto.PatientProfileUpdateDTO;
import com.medicus.backend.entity.Patient;
import com.medicus.backend.service.DoctorService;
import com.medicus.backend.service.PatientService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@PreAuthorize("hasRole('PATIENT')")
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/patients")
@Tag(name="Patient APIs Controller", description ="Patient related APIs" )
public class PatientController {

    private final PatientService patientService;

    @GetMapping("/profile/{userId}")
    public ResponseEntity<PatientProfileDTO> getPatientProfile(@PathVariable Integer userId) {
        log.info("Fetching patient profile for userId: {}", userId);
        PatientProfileDTO profile = patientService.getPatientByUserId(userId);
        log.info("Patient profile fetched successfully for userId: {}", userId);
        return ResponseEntity.ok(profile);
    }
    
    @GetMapping("/doctors/{doctorId}")
    public ResponseEntity<DoctorPublicProfileDTO> getDoctorProfileForPatient(@PathVariable Integer doctorId) {
        log.info("Patient requested doctor profile for userId: {}", doctorId);
        DoctorPublicProfileDTO profile = patientService.getPublicDoctorProfileByUserId(doctorId);
        return ResponseEntity.ok(profile);
    }
    
    @GetMapping("/doctors/active")
    public ResponseEntity<List<DoctorProfileDTO>> getAllActiveDoctorsForPatient() {
        log.info("PatientController: Patient requested active doctors");
        List<DoctorProfileDTO> doctors = patientService.getAllActiveDoctors();
        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/all")
    public ResponseEntity<List<PatientProfileDTO>> getAllPatients() {
        log.info("Fetching all patient profiles");
        List<PatientProfileDTO> patients = patientService.getAllPatients();
        log.info("Fetched {} patient profiles", patients.size());
        return ResponseEntity.ok(patients);
    }

    @PutMapping("/profile")
    public ResponseEntity<String> updatePatientProfile(@Valid @RequestBody PatientProfileUpdateDTO dto) {
        log.info("Update request received for patient profile: patientId={}, email={}", dto.getPatientId(), dto.getEmail());
        patientService.updatePatientProfile(dto);
        log.info("Patient profile updated successfully for patientId: {}", dto.getPatientId());
        return ResponseEntity.ok("Patient profile updated successfully");
    }

    @PatchMapping("/profile")
    public ResponseEntity<String> patchPatientProfile(@Valid @RequestBody PatientProfilePatchUpdateDTO dto) {
        log.info("Patch request received for patient profile: patientId={}", dto.getPatientId());
        patientService.patchPatientProfile(dto);
        log.info("Patient profile patched successfully for patientId: {}", dto.getPatientId());
        return ResponseEntity.ok("Patient profile updated successfully");
    }

    @PutMapping("/{patientId}/deactivate")
    public ResponseEntity<String> deactivatePatient(@PathVariable Integer patientId) {
        log.info("Deactivation request received for patientId: {}", patientId);
        patientService.deactivatePatient(patientId);
        log.info("Patient profile marked as inactive for patientId: {}", patientId);
        return ResponseEntity.ok("Patient profile marked as inactive.");
    }
}