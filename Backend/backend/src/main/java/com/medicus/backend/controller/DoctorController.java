package com.medicus.backend.controller;

import com.medicus.backend.dto.DoctorProfileDTO;
import com.medicus.backend.dto.DoctorProfilePatchUpdateDTO;
import com.medicus.backend.dto.DoctorProfileUpdateDTO;
import com.medicus.backend.dto.DoctorPublicProfileDTO;
import com.medicus.backend.dto.PatientPublicProfileDTO;
import com.medicus.backend.service.DoctorService;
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
@PreAuthorize("hasRole('DOCTOR')")
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/doctors")
@Tag(name="Doctor APIs Controller", description ="Doctor related APIs" )
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping("/profile/{userId}")
    public ResponseEntity<DoctorProfileDTO> getDoctorProfile(@PathVariable Integer userId) {
        log.info("Fetching doctor profile for userId: {}", userId);
        DoctorProfileDTO profile = doctorService.getDoctorProfileByUserId(userId);
        log.info("Doctor profile fetched successfully for userId: {}", userId);
        return ResponseEntity.ok(profile);
    }
    
    @GetMapping("/patients/{patientId}")
    public ResponseEntity<PatientPublicProfileDTO> getPatientProfileForDoctor(@PathVariable Integer patientId) {
        log.info("Doctor requested patient profile for userId: {}", patientId);
        PatientPublicProfileDTO profile = doctorService.getPublicPatientProfileByUserId(patientId);
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/profile")
    public ResponseEntity<String> updateDoctorProfile(@Valid @RequestBody DoctorProfileUpdateDTO dto) {
        log.info("Update request received for doctor profile: doctorId={}, email={}", dto.getDoctorId(), dto.getEmail());
        doctorService.updateDoctorProfile(dto);
        log.info("Doctor profile updated successfully for doctorId: {}", dto.getDoctorId());
        return ResponseEntity.ok("Doctor profile updated successfully");
    }

    @PatchMapping("/profile")
    public ResponseEntity<String> patchDoctorProfile(@Valid @RequestBody DoctorProfilePatchUpdateDTO dto) {
        log.info("Patch request received for doctor profile: doctorId={}", dto.getDoctorId());
        doctorService.patchDoctorProfile(dto);
        log.info("Doctor profile patched successfully for doctorId: {}", dto.getDoctorId());
        return ResponseEntity.ok("Doctor profile updated successfully");
    }

   
    // @PreAuthorize("hasAnyRole(\"DOCTOR\", \"PATIENT\")")
    @GetMapping("/active")
    public ResponseEntity<List<DoctorProfileDTO>> getAllDoctors() {
        log.info("Fetching all active doctors");
        List<DoctorProfileDTO> doctors = doctorService.getAllDoctors();
        log.info("Total active doctors fetched: {}", doctors.size());
        return ResponseEntity.ok(doctors);
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivateDoctor(@PathVariable Integer id) {
        log.info("Deactivation request received for doctorId: {}", id);
        doctorService.deactivateDoctor(id);
        log.info("Doctor profile marked as inactive for doctorId: {}", id);
        return ResponseEntity.ok("Doctor profile marked as inactive.");
    }
}
