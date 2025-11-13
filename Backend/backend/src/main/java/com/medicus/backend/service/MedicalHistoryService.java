package com.medicus.backend.service;

import com.medicus.backend.entity.*;
import com.medicus.backend.repository.MedicalHistoryRepository;
import com.medicus.backend.dto.MedicalHistoryDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class MedicalHistoryService {

    private final MedicalHistoryRepository medicalHistoryRepository;

    @Transactional
    public void saveMedicalHistory(Appointments appointment) {

        log.info("Saving medical history for appointmentId={}", appointment.getAppointmentId());

        MedicalHistory history = new MedicalHistory();

        log.debug("Setting patientId={}, doctorId={}",
                appointment.getPatient().getPatientId(),
                appointment.getDoctor().getDoctorId());

        history.setPatient(appointment.getPatient());
        history.setDoctor(appointment.getDoctor());
        history.setAppointment(appointment);
        history.setAppointmentDate(appointment.getAppointmentDate());
        history.setAppointmentTime(appointment.getAppointmentTime());
        history.setConcern(appointment.getConcern());
        history.setMedications(appointment.getMedications());
        history.setFeedback(appointment.getFeedback());

        MedicalHistory.DoctorStatus doctorStatus =
                appointment.getDoctor().getStatus() == Doctor.DoctorStatus.ACTIVE
                        ? MedicalHistory.DoctorStatus.ACTIVE
                        : MedicalHistory.DoctorStatus.INACTIVE;
        history.setDoctorActive(doctorStatus);
        log.debug("Doctor status at time of appointment: {}", doctorStatus);

        history.setCreatedAt(LocalDateTime.now());
        log.debug("Medical history timestamp set to: {}", history.getCreatedAt());

        medicalHistoryRepository.save(history);
        log.info("Medical history saved successfully for appointmentId={}", appointment.getAppointmentId());
    }

    public List<MedicalHistoryDTO> getFullHistoryForPatient(Patient patient) {

        if (patient == null) {
            log.error("Patient argument is null. Cannot fetch medical history.");
            throw new IllegalArgumentException("Patient cannot be null.");
        }

        log.info("Fetching full medical history for patientId={}", patient.getPatientId());

        List<MedicalHistory> historyList = medicalHistoryRepository
                .findByPatientOrderByAppointmentDateDescAppointmentTimeDesc(patient);
        log.debug("Found {} medical history records for patientId={}", historyList.size(), patient.getPatientId());

        List<MedicalHistoryDTO> dtoList = historyList.stream()
                .map(history -> {
                    log.debug("Mapping historyId={} to DTO for appointmentId={}",
                            history.getId(),
                            history.getAppointment().getAppointmentId());
                    return mapToDTO(history);
                })
                .collect(Collectors.toList());

        log.info("Returning {} medical history DTOs for patientId = {}", dtoList.size(), patient.getPatientId());
        return dtoList;
    }

    public List<MedicalHistoryDTO> getRecentHistoryForPatient(Patient patient) {

        log.info("Fetching recent medical history for patientId={}", patient.getPatientId());

        LocalDate fromDate = LocalDate.now().minusDays(30);
        log.debug("Filtering history from date: {}", fromDate);

        List<MedicalHistory> historyList = medicalHistoryRepository
                .findRecentHistoryForPatient(patient, fromDate);
        log.debug("Found {} recent history records for patientId={}", historyList.size(), patient.getPatientId());

        List<MedicalHistoryDTO> dtoList = historyList.stream()
                .map(history -> {
                    log.debug("Mapping historyId = {} to DTO for appointmentId={}",
                            history.getId(),
                            history.getAppointment().getAppointmentId());
                    return mapToDTO(history);
                })
                .collect(Collectors.toList());

        log.info("Returning {} recent medical history DTOs for patientId={}", dtoList.size(), patient.getPatientId());
        return dtoList;
    }

    public MedicalHistoryDTO getHistoryByAppointmentId(String appointmentId) {

        log.info("Fetching medical history for appointmentId={}", appointmentId);

        MedicalHistory history = medicalHistoryRepository.findByAppointment_AppointmentId(appointmentId);

        if (history == null) {
            log.warn("No medical history found for appointmentId={}", appointmentId);
            return null;
        }

        log.debug("Medical history found: historyId={}, patientId={}, doctorId={}",
                history.getId(),
                history.getPatient().getPatientId(),
                history.getDoctor().getDoctorId());

        MedicalHistoryDTO dto = mapToDTO(history);
        log.info("Returning medical history DTO for appointmentId={}", appointmentId);

        return dto;
    }

    private MedicalHistoryDTO mapToDTO(MedicalHistory history) {

        log.debug("Mapping MedicalHistory to DTO: historyId={}, appointmentId={}, doctorId={}, patientId={}",
                history.getId(),
                history.getAppointment().getAppointmentId(),
                history.getDoctor().getDoctorId(),
                history.getPatient().getPatientId());

        String doctorDisplayName = history.getDoctor().getStatus() == Doctor.DoctorStatus.ACTIVE
                ? history.getDoctor().getName()
                : "Doctor (Inactive)";
        log.debug("Resolved doctor display name: {}", doctorDisplayName);

        MedicalHistoryDTO dto = new MedicalHistoryDTO(
                history.getAppointment().getAppointmentId(),
                history.getAppointmentDate(),
                history.getAppointmentTime(),
                doctorDisplayName,
                history.getDoctor().getSpeciality(),
                history.getConcern(),
                history.getMedications(),
                history.getFeedback()
        );

        log.debug("MedicalHistoryDTO created for appointmentId={}", dto.getAppointmentId());
        return dto;
    }

    @Transactional
    public void markDoctorInactiveInHistory(Doctor doctor) {

        log.info("Marking doctor as INACTIVE in medical history: doctorId={}", doctor.getDoctorId());

        List<MedicalHistory> historyList = medicalHistoryRepository.findByDoctor(doctor);
        log.debug("Fetched {} history records for doctorId={}", historyList.size(), doctor.getDoctorId());

        for (MedicalHistory entry : historyList) {
            log.debug("Updating historyId={} to doctorActive=INACTIVE", entry.getId());
            entry.setDoctorActive(MedicalHistory.DoctorStatus.INACTIVE);
        }

        medicalHistoryRepository.saveAll(historyList);
        log.info("All history records updated with doctorInactive status for doctorId={}", doctor.getDoctorId());
    }
}