package com.medicus.backend.service;

import com.medicus.backend.dto.DoctorProfileDTO;
import com.medicus.backend.dto.DoctorProfilePatchUpdateDTO;
import com.medicus.backend.dto.DoctorProfileUpdateDTO;
import com.medicus.backend.dto.PatientPublicProfileDTO;
import com.medicus.backend.entity.Doctor;
import com.medicus.backend.entity.User;
import com.medicus.backend.entity.Doctor.Gender;
import com.medicus.backend.entity.Patient;
import com.medicus.backend.exceptions.BadRequestException;
import com.medicus.backend.exceptions.ConflictException;
import com.medicus.backend.exceptions.ResourceNotFoundException;
import com.medicus.backend.repository.AppointmentRepository;
import com.medicus.backend.repository.DoctorRepository;
import com.medicus.backend.repository.MedicalHistoryRepository;
import com.medicus.backend.repository.PatientRepository;
import com.medicus.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalHistoryRepository medicalHistoryRepository;
    private final MedicalHistoryService medicalHistoryService;

    public DoctorProfileDTO getDoctorProfileByUserId(Integer userId) {

        log.info("Fetching doctor profile for userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User not found");
                });
        log.debug("User found: email={}, role={}", user.getEmail(), user.getRole());

        Doctor doctor = doctorRepository.findByUser_Id(userId)
                .orElseThrow(() -> {
                    log.warn("Doctor entity not found for userId={}", userId);
                    return new ResourceNotFoundException("Doctor not found");
                });
        log.debug("Doctor found: name={}, status={}", doctor.getName(), doctor.getStatus());

        DoctorProfileDTO profileDTO = new DoctorProfileDTO(doctor);
        log.info("Returning doctor profile DTO for userId={}", userId);

        return profileDTO;
    }
    
    public PatientPublicProfileDTO getPublicPatientProfileByUserId(Integer patientId) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> {
                return new ResourceNotFoundException("Patient not found");
            });

        return new PatientPublicProfileDTO(
        		patient.getPatientId(),
        		patient.getName(),
        		patient.getPhoneNumber(),
        		patient.getAge(),
        		patient.getGender().name(),
        		patient.getBloodGroup().name(),
        		patient.getAddress()
        );
    }



    public void updateDoctorProfile(DoctorProfileUpdateDTO dto) {

        log.info("Updating doctor profile for doctorId={}", dto.getDoctorId());

        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID: {}", dto.getDoctorId());
                    return new ResourceNotFoundException("Doctor not found with ID: " + dto.getDoctorId());
                });
        log.debug("Doctor found : name = {}, status = {}", doctor.getName(), doctor.getStatus());

        if (doctor.getStatus() == Doctor.DoctorStatus.INACTIVE) {
            log.warn("Attempt to update profile of inactive doctor: doctorId={}", dto.getDoctorId());
            throw new RuntimeException("Cannot update profile. Doctor is inactive.");
        }

        LocalDate today = LocalDate.now();
        LocalDate minAllowedDate = today.minusYears(18);
        if (dto.getDateOfBirth().isAfter(minAllowedDate)) {
            log.warn("Invalid DOB for doctorId={}: must be before {}", dto.getDoctorId(), minAllowedDate);
            throw new BadRequestException("Doctor must be at least 18 years old");
        }

        log.debug("Updating doctor profile fields for doctorId={}", dto.getDoctorId());
        doctor.setName(dto.getName());
        doctor.setPhoneNumber(dto.getPhoneNumber());
        doctor.setDateOfBirth(dto.getDateOfBirth());

        LocalDate dob = dto.getDateOfBirth();
        doctor.setAge(Period.between(dob, today).getYears());

        doctor.setGender(Gender.valueOf(dto.getGender()));
        doctor.setSpeciality(dto.getSpeciality());
        doctor.setYearsOfExperience(dto.getYearsOfExperience());
        doctor.setConsultationFees(dto.getConsultationFees());
        doctor.setClinicAddress(dto.getClinicAddress());
        doctor.setLanguage(dto.getLanguage());

        User user = doctor.getUser();
        log.debug("Updating associated user email for doctorId={}: newEmail={}", dto.getDoctorId(), dto.getEmail());
        user.setEmail(dto.getEmail());

        userRepository.save(user);
        doctorRepository.save(doctor);
        log.info("Doctor profile updated successfully for doctorId={}", dto.getDoctorId());
    }

    public void patchDoctorProfile(DoctorProfilePatchUpdateDTO dto) {

        log.info("Patching doctor profile for doctorId={}", dto.getDoctorId());

        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID : {}", dto.getDoctorId());
                    return new ResourceNotFoundException("Doctor not found with ID: " + dto.getDoctorId());
                });
        log.debug("Doctor found: name = {}, status = {}", doctor.getName(), doctor.getStatus());

        if (doctor.getStatus() == Doctor.DoctorStatus.INACTIVE) {
            log.warn("Attempt to patch profile of inactive doctor: doctorId={}", dto.getDoctorId());
            throw new ConflictException("Cannot update profile. Doctor is inactive.");
        }

        if (dto.getName() != null) {
            log.debug("Updating name for doctorId : {}", dto.getName());
            doctor.setName(dto.getName());
        }

        if (dto.getPhoneNumber() != null) {
            log.debug("Updating phone number for doctorId : {}", dto.getPhoneNumber());
            doctor.setPhoneNumber(dto.getPhoneNumber());
        }

        if (dto.getDateOfBirth() != null) {
            LocalDate today = LocalDate.now();
            LocalDate dob = dto.getDateOfBirth();
            log.debug("Validating and updating DOB for doctorId : {}", dob);

            if (!dob.isBefore(today)) {
                log.warn("Invalid DOB for doctorId = {} : must be in the past", dto.getDoctorId());
                throw new BadRequestException("Date of birth must be in the past (not today or future)");
            }

            doctor.setDateOfBirth(dob);
            doctor.setAge(Period.between(dob, today).getYears());
        }

        if (dto.getGender() != null) {
            log.debug("Updating gender for doctorId : {}", dto.getGender());
            try {
                doctor.setGender(Gender.valueOf(dto.getGender()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid gender value for doctorId : {}", dto.getGender());
                throw new BadRequestException("Invalid gender value");
            }
        }

        if (dto.getSpeciality() != null) {
            log.debug("Updating speciality for doctorId : {}", dto.getSpeciality());
            doctor.setSpeciality(dto.getSpeciality());
        }

        if (dto.getYearsOfExperience() != null) {
            log.debug("Updating years of experience for doctorId : {}", dto.getYearsOfExperience());
            doctor.setYearsOfExperience(dto.getYearsOfExperience());
        }

        if (dto.getConsultationFees() != null) {
            log.debug("Updating consultation fees for doctorId : {}", dto.getConsultationFees());
            doctor.setConsultationFees(dto.getConsultationFees());
        }

        if (dto.getClinicAddress() != null) {
            log.debug("Updating clinic address for doctorId : {}", dto.getClinicAddress());
            doctor.setClinicAddress(dto.getClinicAddress());
        }

        if (dto.getLanguage() != null) {
            log.debug("Updating language for doctorId : {}", dto.getLanguage());
            doctor.setLanguage(dto.getLanguage());
        }

        if (dto.getEmail() != null) {
            log.debug("Updating email for doctorId : {}", dto.getEmail());
            User user = doctor.getUser();
            user.setEmail(dto.getEmail());
            userRepository.save(user);
            log.info("User email updated for doctorId : {}", dto.getDoctorId());
        }

        doctorRepository.save(doctor);
        log.info("Doctor profile patched successfully for doctorId : {}", dto.getDoctorId());
    }


    public List<DoctorProfileDTO> getAllDoctors() {

        log.info("Fetching all active doctors from the system");

        List<Doctor> activeDoctors = doctorRepository.findByStatus(Doctor.DoctorStatus.ACTIVE);
        log.debug("Found {} active doctor records", activeDoctors.size());

        List<DoctorProfileDTO> doctorDTOs = activeDoctors.stream()
                .map(doctor -> {
                    log.debug("Mapping doctorId={} to DoctorProfileDTO", doctor.getDoctorId());
                    return new DoctorProfileDTO(doctor);
                })
                .collect(Collectors.toList());

        log.info("Returning {} active doctor profiles", doctorDTOs.size());
        return doctorDTOs;
    }

    public void deactivateDoctor(Integer doctorId) {

        log.info("Attempting to deactivate doctor profile: doctorId={}", doctorId);

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID : {}", doctorId);
                    return new ResourceNotFoundException("Doctor not found with ID: " + doctorId);
                });
        log.debug("Doctor found : name = {}, status = {}", doctor.getName(), doctor.getStatus());

        LocalDate today = LocalDate.now();
        int upcomingCount = appointmentRepository.countUpcomingAppointmentsForDoctor(doctor, today);
        log.debug("Upcoming appointments count for doctorId={} as of {}: {}", doctorId, today, upcomingCount);

        if (upcomingCount > 0) {
            log.warn("Doctor has {} upcoming appointments. Deactivation blocked: doctorId={}", upcomingCount, doctorId);
            throw new ConflictException("Cannot deactivate profile. Doctor has upcoming appointments.");
        }

        doctor.setStatus(Doctor.DoctorStatus.INACTIVE);
        doctorRepository.save(doctor);
        log.info("Doctor profile marked as INACTIVE and saved: doctorId = {}", doctorId);

        medicalHistoryService.markDoctorInactiveInHistory(doctor);
        log.info("Doctor marked as inactive in medical history: doctorId = {}", doctorId);
    }
}