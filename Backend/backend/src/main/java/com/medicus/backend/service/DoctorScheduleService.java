package com.medicus.backend.service;

import com.medicus.backend.dto.LeaveDatesSaveRequestDTO;
import com.medicus.backend.entity.Doctor;
import com.medicus.backend.entity.DoctorManageSchedule;
import com.medicus.backend.exceptions.ForbiddenOperationException;
import com.medicus.backend.exceptions.ResourceNotFoundException;
import com.medicus.backend.repository.AppointmentRepository;
import com.medicus.backend.repository.DoctorManageScheduleRepository;
import com.medicus.backend.repository.DoctorRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.medicus.backend.entity.Doctor.DoctorStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DoctorScheduleService {

    private final DoctorRepository doctorRepository;
    private final DoctorManageScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional
    public void saveLeaveDates(LeaveDatesSaveRequestDTO dto) {

        log.info("Saving leave dates for doctorId={} with {} dates", dto.getDoctorId(), dto.getLeaveDates().size());

        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID: {}", dto.getDoctorId());
                    return new ResourceNotFoundException("Doctor not found");
                });
        log.debug("Doctor found: name={}, status={}", doctor.getName(), doctor.getStatus());

        if (doctor.getStatus() == DoctorStatus.INACTIVE) {
            log.warn("Inactive doctor attempted to save leave dates: doctorId={}", dto.getDoctorId());
            throw new ForbiddenOperationException("Inactive doctor cannot manage leave dates.");
        }

        log.info("Deleting existing leave dates for doctorId={}", dto.getDoctorId());
        scheduleRepository.deleteByDoctor(doctor);

        List<DoctorManageSchedule> newEntries = new ArrayList<>();
        for (LocalDate date : dto.getLeaveDates()) {
            log.debug("Preparing leave entry for date: {}", date);
            DoctorManageSchedule entry = new DoctorManageSchedule(doctor, date);
            newEntries.add(entry);
        }

        log.info("Saving {} new leave entries for doctorId={}", newEntries.size(), dto.getDoctorId());
        scheduleRepository.saveAll(newEntries);

        log.info("Leave dates saved successfully for doctorId={}", dto.getDoctorId());
    }

    public List<LocalDate> getLeaveDates(Integer doctorId) {

        log.info("Fetching leave dates for doctorId={}", doctorId);

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID: {}", doctorId);
                    return new ResourceNotFoundException("Doctor not found");
                });
        log.debug("Doctor found: name={}, status={}", doctor.getName(), doctor.getStatus());

        if (doctor.getStatus() == DoctorStatus.INACTIVE) {
            log.warn("Inactive doctor attempted to view leave dates: doctorId={}", doctorId);
            throw new ForbiddenOperationException("Inactive doctor cannot view leave dates.");
        }

        List<DoctorManageSchedule> entries = scheduleRepository.findByDoctor(doctor);
        log.info("Found {} leave entries for doctorId={}", entries.size(), doctorId);

        List<LocalDate> leaveDates = new ArrayList<>();
        for (DoctorManageSchedule entry : entries) {
            log.debug("Extracting leave date: {}", entry.getUnavailableDate());
            leaveDates.add(entry.getUnavailableDate());
        }

        log.info("Returning {} leave dates for doctorId={}", leaveDates.size(), doctorId);
        return leaveDates;
    }

    public boolean isDoctorOnLeave(Integer doctorId, LocalDate date) {

        log.info("Checking leave status for doctorId={} on date={}", doctorId, date);

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID: {}", doctorId);
                    return new ResourceNotFoundException("Doctor not found");
                });
        log.debug("Doctor found: name={}, status={}", doctor.getName(), doctor.getStatus());

        if (doctor.getStatus() == DoctorStatus.INACTIVE) {
            log.warn("Doctor is inactive, considered on leave: doctorId={}", doctorId);
            return true;
        }

        boolean isOnLeave = scheduleRepository.existsByDoctorAndUnavailableDate(doctor, date);
        log.info("Doctor leave status for doctorId={} on {}: {}", doctorId, date, isOnLeave);

        return isOnLeave;
    }

    public boolean isSlotUnavailable(Integer doctorId, LocalDate date, LocalTime time) {

        log.info("Checking slot availability for doctorId={} on {} at {}", doctorId, date, time);

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID: {}", doctorId);
                    return new ResourceNotFoundException("Doctor not found");
                });
        log.debug("Doctor found: name={}, status={}", doctor.getName(), doctor.getStatus());

        if (doctor.getStatus() == DoctorStatus.INACTIVE) {
            log.warn("Doctor is inactive, slot considered unavailable: doctorId={}", doctorId);
            return true;
        }

        boolean isOnLeave = scheduleRepository.existsByDoctorAndUnavailableDate(doctor, date);
        log.debug("Doctor leave status on {}: {}", date, isOnLeave);
        if (isOnLeave) {
            log.info("Slot unavailable due to doctor leave: doctorId={}, date={}", doctorId, date);
            return true;
        }

        if (date.isEqual(LocalDate.now()) && time.isBefore(LocalTime.now())) {
            log.info("Slot is in the past: date={}, time={}", date, time);
            return true;
        }

        boolean isBooked = appointmentRepository.existsByDoctorAndAppointmentDateAndAppointmentTime(doctor, date, time);
        log.debug("Slot booking status for doctorId={} on {} at {}: {}", doctorId, date, time, isBooked);

        if (isBooked) {
            log.info("Slot unavailable due to existing booking: doctorId={}, date={}, time={}", doctorId, date, time);
        } else {
            log.info("Slot is available: doctorId={}, date={}, time={}", doctorId, date, time);
        }

        return isBooked;
    }

}
