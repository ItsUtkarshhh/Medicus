package com.medicus.backend.service;

import com.medicus.backend.dto.DoctorProfileDTO;
import com.medicus.backend.dto.DoctorPublicProfileDTO;
import com.medicus.backend.dto.PatientProfileDTO;
import com.medicus.backend.dto.PatientProfilePatchUpdateDTO;
import com.medicus.backend.dto.PatientProfileUpdateDTO;
import com.medicus.backend.entity.Appointments;
import com.medicus.backend.entity.Doctor;
import com.medicus.backend.entity.Patient;
import com.medicus.backend.entity.User;
import com.medicus.backend.exceptions.BadRequestException;
import com.medicus.backend.exceptions.ConflictException;
import com.medicus.backend.exceptions.ResourceNotFoundException;
import com.medicus.backend.repository.AppointmentRepository;
import com.medicus.backend.repository.DoctorRepository;
import com.medicus.backend.repository.PatientRepository;
import com.medicus.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;

    public PatientProfileDTO getPatientByUserId(Integer userId) {

        log.info("Fetching patient profile for userId = {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User not found with ID: " + userId);
                });
        log.debug("User found: email = {}, role = {}", user.getEmail(), user.getRole());

        Patient patient = patientRepository.findByUser(user)
                .orElseThrow(() -> {
                    log.warn("Patient not found for userId = {}", userId);
                    return new ResourceNotFoundException("Patient not found for user ID: " + userId);
                });
        log.debug("Patient found: name = {}, status = {}.", patient.getName(), patient.getStatus());

        PatientProfileDTO dto = new PatientProfileDTO(patient);
        log.info("Returning patient profile DTO for userId={}", userId);

        return dto;
    }

    public void updatePatientProfile(PatientProfileUpdateDTO dto) {

        log.info("Updating patient profile for patientId = {}", dto.getPatientId());

        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> {
                    log.warn("Patient not found with ID: {}", dto.getPatientId());
                    return new RuntimeException("Patient not found with ID: " + dto.getPatientId());
                });
        log.debug("Patient found: name = {}, status = {}.", patient.getName(), patient.getStatus());

        LocalDate today = LocalDate.now();
        LocalDate dob = dto.getDateOfBirth();
        log.debug("Validating date of birth: {}", dob);

        if (!dob.isBefore(today)) {
            log.warn("Invalid DOB for patientId = {}: must be in the past.", dto.getPatientId());
            throw new BadRequestException("Date of birth must be in the past (not today or future)");
        }

        log.debug("Updating patient fields for patientId = {}", dto.getPatientId());
        patient.setName(dto.getName());
        patient.setPhoneNumber(dto.getPhoneNumber());
        patient.setDateOfBirth(dob);
        patient.setAge(Period.between(dob, today).getYears());

        patient.setGender(Patient.Gender.valueOf(dto.getGender()));
        patient.setAddress(dto.getAddress());
        patient.setBloodGroup(Patient.BloodGroup.valueOf(dto.getBloodGroup()));
        patient.setEmergencyContact(dto.getEmergencyContact());

        User user = patient.getUser();
        log.debug("Updating associated user email for patientId = {}: newEmail = {}", dto.getPatientId(), dto.getEmail());
        user.setEmail(dto.getEmail());

        userRepository.save(user);
        patientRepository.save(patient);
        log.info("Patient profile updated successfully for patientId = {}", dto.getPatientId());
    }

    public void patchPatientProfile(PatientProfilePatchUpdateDTO dto) {

        log.info("Patching patient profile for patientId={}", dto.getPatientId());

        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> {
                    log.warn("Patient not found with ID : {}", dto.getPatientId());
                    return new ResourceNotFoundException("Patient not found with ID: " + dto.getPatientId());
                });
        log.debug("Patient found: name = {}, status = {}", patient.getName(), patient.getStatus());

        if (dto.getName() != null) {
            log.debug("Updating name for patientId = {}: {}", dto.getPatientId(), dto.getName());
            patient.setName(dto.getName());
        }

        if (dto.getPhoneNumber() != null) {
            log.debug("Updating phone number for patientId = {}: {}", dto.getPatientId(), dto.getPhoneNumber());
            patient.setPhoneNumber(dto.getPhoneNumber());
        }

        if (dto.getDateOfBirth() != null) {
            LocalDate today = LocalDate.now();
            LocalDate dob = dto.getDateOfBirth();
            log.debug("Validating and updating DOB for patientId = {}: {}", dto.getPatientId(), dob);

            if (!dob.isBefore(today)) {
                log.warn("Invalid DOB for patientId = {}: must be in the past", dto.getPatientId());
                throw new BadRequestException("Date of birth must be in the past (not today or future)");
            }

            patient.setDateOfBirth(dob);
            patient.setAge(Period.between(dob, today).getYears());
        }

        if (dto.getGender() != null) {
            log.debug("Updating gender for patientId = {}: {}", dto.getPatientId(), dto.getGender());
            try {
                patient.setGender(Patient.Gender.valueOf(dto.getGender()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid gender value for patientId = {}: {}", dto.getPatientId(), dto.getGender());
                throw new BadRequestException("Invalid gender value");
            }
        }

        if (dto.getAddress() != null) {
            log.debug("Updating address for patientId = {}", dto.getPatientId());
            patient.setAddress(dto.getAddress());
        }

        if (dto.getBloodGroup() != null) {
            log.debug("Updating blood group for patientId = {}: {}", dto.getPatientId(), dto.getBloodGroup());
            try {
                patient.setBloodGroup(Patient.BloodGroup.valueOf(dto.getBloodGroup()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid blood group value for patientId = {}: {}", dto.getPatientId(), dto.getBloodGroup());
                throw new BadRequestException("Invalid Blood Group value");
            }
        }

        if (dto.getEmergencyContact() != null) {
            log.debug("Updating emergency contact for patientId = {}", dto.getPatientId());
            patient.setEmergencyContact(dto.getEmergencyContact());
        }

        if (dto.getEmail() != null) {
            log.debug("Updating email for patientId = {}: {}", dto.getPatientId(), dto.getEmail());
            User user = patient.getUser();
            user.setEmail(dto.getEmail());
            userRepository.save(user);
            log.info("User email updated for patientId = {}", dto.getPatientId());
        }

        patientRepository.save(patient);
        log.info("Patient profile patched successfully for patientId = {}", dto.getPatientId());
    }
    
    public List<DoctorProfileDTO> getAllActiveDoctors() {
        log.info("PatientService: Fetching all active doctors");

        List<Doctor> activeDoctors = doctorRepository.findByStatus(Doctor.DoctorStatus.ACTIVE);
        log.debug("Found {} active doctors", activeDoctors.size());

        List<DoctorProfileDTO> doctorDTOs = activeDoctors.stream()
                .map(doctor -> {
                    log.debug("Mapping doctorId={} to DTO", doctor.getDoctorId());
                    return new DoctorProfileDTO(doctor);
                })
                .collect(Collectors.toList());

        log.info("Returning {} doctor profiles to patient", doctorDTOs.size());
        return doctorDTOs;
    }
    
    public DoctorPublicProfileDTO getPublicDoctorProfileByUserId(Integer doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
            .orElseThrow(() -> new ResourceNotFoundException("Doctor not found for userId: " + doctorId));

        return new DoctorPublicProfileDTO(
            doctor.getDoctorId(),
            doctor.getName(),
            doctor.getSpeciality(),
            doctor.getPhoneNumber(),
            doctor.getYearsOfExperience(),
            doctor.getLanguage(),
            doctor.getConsultationFees()
        );
    }

    public List<PatientProfileDTO> getAllPatients() {

        log.info("Fetching all active patients from the system");

        List<Patient> patientList = patientRepository.findByStatus(Patient.PatientStatus.ACTIVE);
        log.debug("Found {} active patient records", patientList.size());

        List<PatientProfileDTO> dtoList = patientList.stream()
                .map(patient -> {
                    log.debug("Mapping patientId={} to PatientProfileDTO", patient.getPatientId());
                    return new PatientProfileDTO(patient);
                })
                .collect(Collectors.toList());

        log.info("Returning {} active patient profiles", dtoList.size());
        return dtoList;
    }

    public void deactivatePatient(Integer patientId) {

        log.info("Attempting to deactivate patient profile: patientId={}", patientId);

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> {
                    log.warn("Patient not found with ID : {}.", patientId);
                    return new ResourceNotFoundException("Patient not found with ID: " + patientId);
                });
        log.debug("Patient found : name = {}, status = {}.", patient.getName(), patient.getStatus());

        List<Appointments> upcomingAppointments = appointmentRepository
                .findUpcomingAppointmentsForPatient(patient, LocalDate.now());
        log.debug("Upcoming appointments count for patientId = {} as of {}: {}",
                patientId, LocalDate.now(), upcomingAppointments.size());

        if (!upcomingAppointments.isEmpty()) {
            log.warn("Patient has {} upcoming appointments. Deactivation blocked: patientId={}",
                    upcomingAppointments.size(), patientId);
            throw new ConflictException("Cannot deactivate patient with upcoming appointments.");
        }

        patient.setStatus(Patient.PatientStatus.INACTIVE);
        patientRepository.save(patient);
        log.info("Patient profile marked as INACTIVE and saved: patientId = {}", patientId);
    }
}