package com.medicus.backend.service;

import com.medicus.backend.dto.*;
import com.medicus.backend.entity.Appointments;
import com.medicus.backend.entity.Doctor;
import com.medicus.backend.entity.Patient;
import com.medicus.backend.exceptions.*;
import com.medicus.backend.repository.AppointmentRepository;
import com.medicus.backend.repository.DoctorManageScheduleRepository;
import com.medicus.backend.repository.DoctorRepository;
import com.medicus.backend.repository.PatientRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleService doctorScheduleService;
    private final DoctorManageScheduleRepository doctorManageScheduleRepository;
    private final MedicalHistoryService medicalHistoryService;
    private final EmailService emailService;

    @Value("${medicus.email.enabled}")
    private boolean emailEnabled;

    private String generateAppointmentId(LocalDate appointmentDate) {
        String prefix = "APPT";
        String formattedDate = appointmentDate.toString();
        long timestamp = System.currentTimeMillis();
        String uuidSuffix = UUID.randomUUID().toString();

        return prefix + "-" + formattedDate + "-" + timestamp + "-" + uuidSuffix;
    }

    public boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@gmail\\.com$");
    }

    @Transactional
    public AppointmentBookingResponseDTO bookAppointment(AppointmentBookingDTO dto) {

        log.info("Received appointment booking request for patientId={} with doctorId={} on {} at {}",
                dto.getPatientId(), dto.getDoctorId(), dto.getAppointmentDate(), dto.getAppointmentTime());

        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> {
                    log.warn("Patient not found with ID: {}", dto.getPatientId());
                    return new ResourceNotFoundException("Patient not found");
                });
        log.debug("Patient found: {}", patient.getName());
        
        if (!patient.isProfileComplete()) {
            log.warn("Patient profile incomplete for patientId: {}", dto.getPatientId());
            throw new BadRequestException("Cannot book appointment. Please complete your profile first.");
        }

        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID: {}", dto.getDoctorId());
                    return new ResourceNotFoundException("Doctor not found");
                });
        log.debug("Doctor found: {}", doctor.getName());

        if (doctor.getStatus() == Doctor.DoctorStatus.INACTIVE) {
            log.warn("Attempt to book appointment with inactive doctorId: {}", dto.getDoctorId());
            throw new ConflictException("Cannot book appointment. Doctor is inactive.");
        }

        boolean exists = appointmentRepository.existsByPatientAndDoctorAndAppointmentDateAndAppointmentTime(
                patient, doctor, dto.getAppointmentDate(), dto.getAppointmentTime()
        );
        if (exists) {
            log.warn("Duplicate appointment detected for patientId={} and doctorId={} on {} at {}",
                    dto.getPatientId(), dto.getDoctorId(), dto.getAppointmentDate(), dto.getAppointmentTime());
            throw new DuplicateAppointmentException("Appointment already exists at this time");
        }

        String appointmentId = generateAppointmentId(dto.getAppointmentDate());
        log.info("Generated appointmentId: {}", appointmentId);

        LocalDate today = LocalDate.now();
        if (dto.getAppointmentDate().isBefore(today)) {
            log.warn("Invalid appointment date: {} (before today)", dto.getAppointmentDate());
            throw new BadRequestException("Appointment date cannot be in the past");
        }

        if (doctorScheduleService.isSlotUnavailable(dto.getDoctorId(), dto.getAppointmentDate(), dto.getAppointmentTime())) {
            log.warn("Slot unavailable for doctorId={} on {} at {}", dto.getDoctorId(), dto.getAppointmentDate(), dto.getAppointmentTime());
            throw new InvalidAppointmentException("Selected slot is unavailable or already booked");
        }

        Appointments appointment = new Appointments();
        appointment.setAppointmentId(appointmentId);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(dto.getAppointmentDate());
        appointment.setAppointmentTime(dto.getAppointmentTime());
        appointment.setConcern(dto.getConcern());
        appointment.setType(dto.getType());
        appointment.setPaymentMethod(dto.getPaymentMethod());
        appointment.setAllergies(dto.getAllergies());
        appointment.setStatus(Appointments.Status.SCHEDULED);

        appointmentRepository.save(appointment);
        log.info("Appointment saved successfully: appointmentId={}", appointmentId);

//        if (emailEnabled && isValidEmail(appointment.getPatient().getEmail())) {
//            log.debug("Sending confirmation email to patient: {}", appointment.getPatient().getEmail());
//            emailService.sendEmail(
//                    appointment.getPatient().getEmail(),
//                    "Appointment Confirmed",
//                    "Hi " + appointment.getPatient().getName() +
//                            ", your appointment with Dr. " + appointment.getDoctor().getName() +
//                            " on " + appointment.getAppointmentDate() + " at " + appointment.getAppointmentTime() +
//                            " has been successfully booked." + "\n\nRegards,\nMedicus Team"
//            );
//        } else {
//            log.error("Invalid patient email format: {}", appointment.getPatient().getEmail());
//            throw new IllegalArgumentException("Invalid email format: " + appointment.getPatient().getEmail());
//        }
//
//        if (emailEnabled && isValidEmail(appointment.getDoctor().getEmail())) {
//            log.debug("Sending notification email to doctor: {}", appointment.getDoctor().getEmail());
//            emailService.sendEmail(
//                    appointment.getDoctor().getEmail(),
//                    "New Appointment Booked",
//                    "Hi Dr. " + appointment.getDoctor().getName() +
//                            ", a new appointment has been booked with patient " + appointment.getPatient().getName() + " on " +
//                            appointment.getAppointmentDate() + " at " +
//                            appointment.getAppointmentTime() + "." + "\n\nRegards,\nMedicus Team"
//            );
//        } else {
//            log.error("Invalid doctor email format: {}", appointment.getDoctor().getEmail());
//            throw new InvalidEmailException("Invalid email format: " + appointment.getDoctor().getEmail());
//        }

        log.info("Returning booking response for appointmentId: {}", appointmentId);
        return new AppointmentBookingResponseDTO(
                appointmentId,
                doctor.getName(),
                doctor.getSpeciality(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getType(),
                appointment.getPaymentMethod(),
                appointment.getStatus().name(),
                appointment.getConcern()
        );
    }

    public List<PatientAppointmentCardDTO> getUpcomingAppointmentsForPatient(Integer patientId) {

        log.info("Fetching upcoming appointments for patientId: {}", patientId);

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> {
                    log.warn("Patient not found with ID: {}", patientId);
                    return new ResourceNotFoundException("Patient not found with ID: " + patientId);
                });
        log.debug("Patient found: {}", patient.getName());

        LocalDate today = LocalDate.now();
        log.debug("Filtering appointments from date: {}", today);

        List<Appointments> upcomingAppointments = appointmentRepository
                .findUpcomingAppointmentsForPatient(patient, today);
        log.info("Found {} upcoming appointments for patientId: {}", upcomingAppointments.size(), patientId);

        List<PatientAppointmentCardDTO> dtoList = upcomingAppointments.stream()
                .map(appointment -> {
                    log.debug("Mapping appointmentId={} to DTO", appointment.getAppointmentId());
                    return new PatientAppointmentCardDTO(
                            appointment.getAppointmentId(),
                            appointment.getDoctor().getName(),
                            appointment.getDoctor().getSpeciality(),
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime(),
                            appointment.getStatus().name(),
                            appointment.getType()
                    );
                })
                .collect(Collectors.toList());

        log.info("Returning {} appointment DTOs for patientId: {}", dtoList.size(), patientId);
        return dtoList;
    }

    public List<PatientAppointmentCardDTO> getRecentCompletedAppointmentsForPatient(Integer patientId) {

        log.info("Fetching completed appointments (last 30 days) for patientId: {}", patientId);

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> {
                    log.warn("Patient not found with ID: {}", patientId);
                    return new ResourceNotFoundException("Patient not found with ID: " + patientId);
                });
        log.debug("Patient found: {}", patient.getName());

        LocalDate fromDate = LocalDate.now().minusDays(30);
        log.debug("Filtering completed appointments from date: {}", fromDate);

        List<Appointments> completedAppointments = appointmentRepository
                .findRecentCompletedAppointmentsForPatient(patient, fromDate);
        log.info("Found {} completed appointments for patientId: {}", completedAppointments.size(), patientId);

        List<PatientAppointmentCardDTO> dtoList = completedAppointments.stream()
                .map(appointment -> {
                    String doctorName = appointment.getDoctor().getStatus() == Doctor.DoctorStatus.ACTIVE
                            ? appointment.getDoctor().getName()
                            : "Doctor (Inactive)";
                    log.debug("Mapping appointmentId={} with doctorStatus={} to DTO",
                            appointment.getAppointmentId(), appointment.getDoctor().getStatus());

                    return new PatientAppointmentCardDTO(
                            appointment.getAppointmentId(),
                            doctorName,
                            appointment.getDoctor().getSpeciality(),
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime(),
                            appointment.getStatus().name(),
                            appointment.getType()
                    );
                })
                .collect(Collectors.toList());

        log.info("Returning {} completed appointment DTOs for patientId: {}", dtoList.size(), patientId);
        return dtoList;
    }

    public List<PatientAppointmentCardDTO> getRecentCancelledAppointmentsForPatient(Integer patientId) {

        log.info("Fetching cancelled appointments (last 30 days) for patientId: {}", patientId);

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> {
                    log.warn("Patient not found with ID: {}", patientId);
                    return new ResourceNotFoundException("Patient not found with ID: " + patientId);
                });
        log.debug("Patient found: {}", patient.getName());

        LocalDate fromDate = LocalDate.now().minusDays(30);
        log.debug("Filtering cancelled appointments from date: {}", fromDate);

        List<Appointments> cancelledAppointments = appointmentRepository
                .findRecentCancelledAppointmentsForPatient(patient, fromDate);
        log.info("Found {} cancelled appointments for patientId: {}", cancelledAppointments.size(), patientId);

        List<PatientAppointmentCardDTO> dtoList = cancelledAppointments.stream()
                .map(appointment -> {
                    String doctorName = appointment.getDoctor().getStatus() == Doctor.DoctorStatus.ACTIVE
                            ? appointment.getDoctor().getName()
                            : "Doctor (Inactive)";
                    log.debug("Mapping appointmentId={} with doctorStatus={} to DTO",
                            appointment.getAppointmentId(), appointment.getDoctor().getStatus());

                    return new PatientAppointmentCardDTO(
                            appointment.getAppointmentId(),
                            doctorName,
                            appointment.getDoctor().getSpeciality(),
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime(),
                            appointment.getStatus().name(),
                            appointment.getType()
                    );
                })
                .collect(Collectors.toList());

        log.info("Returning {} cancelled appointment DTOs for patientId: {}", dtoList.size(), patientId);
        return dtoList;
    }

    public PatientAppointmentsDetailsDTO getAppointmentDetailsForPatient(String appointmentId) {

        log.info("Fetching appointment details for patient view: appointmentId={}", appointmentId);

        Appointments appointment = appointmentRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> {
                    log.warn("Appointment not found with ID: {}", appointmentId);
                    return new ResourceNotFoundException("Appointment not found with ID: " + appointmentId);
                });
        log.debug("Appointment found: doctorId={}, patientId={}, date={}, time={}",
                appointment.getDoctor().getDoctorId(),
                appointment.getPatient().getPatientId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime());

        Doctor doctor = appointment.getDoctor();
        Patient patient = appointment.getPatient();

        String doctorName = doctor.getStatus() == Doctor.DoctorStatus.ACTIVE ? doctor.getName() : "Doctor (Inactive)";
        log.debug("Doctor status: {}, resolved name: {}", doctor.getStatus(), doctorName);

        PatientAppointmentsDetailsDTO dto = new PatientAppointmentsDetailsDTO(
                appointment.getAppointmentId(),
                doctor.getDoctorId(),
                doctorName,
                doctor.getSpeciality(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getStatus().name(),
                appointment.getType(),
                appointment.getPaymentMethod(),
                appointment.getConcern(),
                appointment.getAllergies(),
                appointment.getMedications(),
                appointment.getFeedback()
        );

        log.info("Returning appointment details DTO for appointmentId: {}", appointmentId);
        return dto;
    }

    public PatientDashboardStatsDTO getDashboardStatsForPatient(Integer patientId) {
        log.info("Fetching dashboard stats for patientId: {}", patientId);
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> {
                    log.warn("Patient not found with ID: {}", patientId);
                    return new ResourceNotFoundException("Patient not found with ID: " + patientId);
                });
        log.debug("Patient found: {}", patient.getName());

        LocalDate today = LocalDate.now();
        log.debug("Counting upcoming appointments from date: {}", today);

        int upcomingCount = appointmentRepository.countUpcomingAppointmentsForPatient(patient, today);
        log.info("Upcoming appointments count for patientId {}: {}", patientId, upcomingCount);
        
        int cancelledCount = appointmentRepository.countCancelledAppointmentsForPatient(patient);
        log.info("Cancelled appointments count for patientId {}: {}", patientId, cancelledCount);
        
        int completedCount = appointmentRepository.countCompletedAppointmentsForPatient(patient);
        log.info("Completed appointments count for patientId {}: {}", patientId, completedCount);

        PatientDashboardStatsDTO stats = new PatientDashboardStatsDTO(patientId, patient.getName(), upcomingCount, cancelledCount, completedCount);
        log.info("Returning dashboard stats DTO for patientId: {}", patientId);

        return stats;
    }

    public List<DoctorAppointmentCardDTO> getUpcomingAppointmentsForDoctor(Integer doctorId) {

        log.info("Fetching upcoming appointments for doctorId: {}", doctorId);

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID: {}", doctorId);
                    return new ResourceNotFoundException("Doctor not found");
                });
        log.debug("Doctor found: {}", doctor.getName());

        LocalDate today = LocalDate.now();
        log.debug("Filtering appointments from date: {}", today);

        List<Appointments> appointments = appointmentRepository
                .findUpcomingAppointmentsForDoctor(doctor, today);
        log.info("Found {} upcoming appointments for doctorId: {}", appointments.size(), doctorId);

        List<DoctorAppointmentCardDTO> dtoList = appointments.stream()
                .map(a -> {
                    log.debug("Mapping appointmentId={} for patient: {}", a.getAppointmentId(), a.getPatient().getName());
                    return new DoctorAppointmentCardDTO(
                            a.getAppointmentId(),
                            a.getPatient().getName(),
                            a.getAppointmentDate(),
                            a.getAppointmentTime(),
                            a.getStatus().name(),
                            a.getType(),
                            a.getConcern(),
                            a.getAllergies()
                    );
                })
                .collect(Collectors.toList());

        log.info("Returning {} appointment DTOs for doctorId: {}", dtoList.size(), doctorId);
        return dtoList;
    }

    public List<DoctorAppointmentCardDTO> getRecentCompletedAppointmentsForDoctor(Integer doctorId) {

        log.info("Fetching completed appointments (last 30 days) for doctorId: {}", doctorId);

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID: {}", doctorId);
                    return new ResourceNotFoundException("Doctor not found");
                });
        log.debug("Doctor found: {}", doctor.getName());

        LocalDate fromDate = LocalDate.now().minusDays(30);
        log.debug("Filtering completed appointments from date: {}", fromDate);

        List<Appointments> appointments = appointmentRepository
                .findRecentCompletedAppointmentsForDoctor(doctor, fromDate);
        log.info("Found {} completed appointments for doctorId: {}", appointments.size(), doctorId);

        List<DoctorAppointmentCardDTO> dtoList = appointments.stream()
                .map(a -> {
                    log.debug("Mapping appointmentId={} for patient: {}", a.getAppointmentId(), a.getPatient().getName());
                    return new DoctorAppointmentCardDTO(
                            a.getAppointmentId(),
                            a.getPatient().getName(),
                            a.getAppointmentDate(),
                            a.getAppointmentTime(),
                            a.getStatus().name(),
                            a.getType(),
                            a.getConcern(),
                            a.getAllergies()
                    );
                })
                .collect(Collectors.toList());

        log.info("Returning {} completed appointment DTOs for doctorId: {}", dtoList.size(), doctorId);
        return dtoList;
    }

    public List<DoctorAppointmentCardDTO> getRecentCancelledAppointmentsForDoctor(Integer doctorId) {

        log.info("Fetching cancelled appointments (last 30 days) for doctorId: {}", doctorId);

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID: {}", doctorId);
                    return new ResourceNotFoundException("Doctor not found");
                });
        log.debug("Doctor found: {}", doctor.getName());

        LocalDate fromDate = LocalDate.now().minusDays(30);
        log.debug("Filtering cancelled appointments from date: {}", fromDate);

        List<Appointments> appointments = appointmentRepository
                .findRecentCancelledAppointmentsForDoctor(doctor, fromDate);
        log.info("Found {} cancelled appointments for doctorId: {}", appointments.size(), doctorId);

        List<DoctorAppointmentCardDTO> dtoList = appointments.stream()
                .map(a -> {
                    log.debug("Mapping appointmentId={} for patient: {}", a.getAppointmentId(), a.getPatient().getName());
                    return new DoctorAppointmentCardDTO(
                            a.getAppointmentId(),
                            a.getPatient().getName(),
                            a.getAppointmentDate(),
                            a.getAppointmentTime(),
                            a.getStatus().name(),
                            a.getType(),
                            a.getConcern(),
                            a.getAllergies()
                    );
                })
                .collect(Collectors.toList());

        log.info("Returning {} cancelled appointment DTOs for doctorId: {}", dtoList.size(), doctorId);
        return dtoList;
    }

    public DoctorAppointmentDetailsDTO getAppointmentDetailsForDoctor(String appointmentId) {

        log.info("Fetching appointment details for doctor view: appointmentId={}", appointmentId);

        Appointments appointment = appointmentRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> {
                    log.warn("Appointment not found with ID: {}", appointmentId);
                    return new ResourceNotFoundException("Appointment not found with ID: " + appointmentId);
                });
        log.debug("Appointment found: patientId={}, date={}, time={}",
                appointment.getPatient().getPatientId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime());

        Patient patient = appointment.getPatient();
        log.debug("Patient associated with appointment: {}", patient.getName());

        DoctorAppointmentDetailsDTO dto = new DoctorAppointmentDetailsDTO(
                appointment.getAppointmentId(),
                appointment.getPatient().getPatientId(),
                patient.getName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getStatus().name(),
                appointment.getType(),
                appointment.getPaymentMethod(),
                appointment.getConcern(),
                appointment.getAllergies(),
                appointment.getMedications(),
                appointment.getFeedback()
        );

        log.info("Returning appointment details DTO for appointmentId: {}", appointmentId);
        return dto;
    }

    public DoctorDashboardStatsDTO getDashboardStatsForDoctor(Integer doctorId) {

        log.info("Fetching dashboard stats for doctorId: {}", doctorId);

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> {
                    log.warn("Doctor not found with ID: {}", doctorId);
                    return new ResourceNotFoundException("Doctor not found with ID: " + doctorId);
                });
        log.debug("Doctor found: {}", doctor.getName());

        LocalDate today = LocalDate.now();
        log.debug("Counting upcoming appointments from date: {}", today);

        int upcomingCount = appointmentRepository.countUpcomingAppointmentsForDoctor(doctor, today);
        log.info("Upcoming appointments count for doctorId {}: {}", doctorId, upcomingCount);
        
        int cancelledCount = appointmentRepository.countCancelledAppointmentsForDoctor(doctor);
        log.info("Cancelled appointments count for doctorId {}: {}", doctorId, cancelledCount);
        
        int completedCount = appointmentRepository.countCompletedAppointmentsForDoctor(doctor);
        log.info("Completed appointments count for doctorId {}: {}", doctorId, completedCount);

        DoctorDashboardStatsDTO stats = new DoctorDashboardStatsDTO(doctorId, doctor.getName(), upcomingCount, cancelledCount, completedCount);
        log.info("Returning dashboard stats DTO for doctorId: {}", doctorId);

        return stats;
    }

    @Transactional
    public void completeAppointmentByDoctor(DoctorAppointmentCompletionDTO dto) {

        log.info("Completing appointment: appointmentId={}", dto.getAppointmentId());

        Appointments appointment = appointmentRepository.findByAppointmentId(dto.getAppointmentId())
                .orElseThrow(() -> {
                    log.warn("Appointment not found with ID: {}", dto.getAppointmentId());
                    return new ResourceNotFoundException("Appointment not found with ID: " + dto.getAppointmentId());
                });
        log.debug("Appointment found: patientId={}, doctorId={}, status={}", appointment.getPatient().getPatientId(), appointment.getDoctor().getDoctorId(), appointment.getStatus());

        if (!(appointment.getStatus() == Appointments.Status.SCHEDULED ||
                appointment.getStatus() == Appointments.Status.RESCHEDULED)) {
            log.warn("Invalid appointment status for completion: {}", appointment.getStatus());
            throw new InvalidAppointmentStateException("Only scheduled or rescheduled appointments can be completed.");
        }

        if (dto.getMedications() == null || dto.getMedications().trim().isEmpty()) {
            log.warn("Missing medications in completion request for appointmentId: {}", dto.getAppointmentId());
            throw new MissingFieldException("Medications must be provided to complete the appointment.");
        }

        if (dto.getFeedback() == null || dto.getFeedback().trim().isEmpty()) {
            log.warn("Missing feedback in completion request for appointmentId: {}", dto.getAppointmentId());
            throw new MissingFieldException("Feedback must be provided to complete the appointment.");
        }

        appointment.setMedications(dto.getMedications());
        appointment.setFeedback(dto.getFeedback());
        appointment.setStatus(Appointments.Status.COMPLETED);
        log.info("Appointment marked as COMPLETED: appointmentId={}", dto.getAppointmentId());

        medicalHistoryService.saveMedicalHistory(appointment);
        log.debug("Medical history saved for appointmentId: {}", dto.getAppointmentId());

        appointmentRepository.save(appointment);
        log.info("Appointment saved to repository: appointmentId={}", dto.getAppointmentId());

//        if (emailEnabled && isValidEmail(appointment.getPatient().getEmail())) {
//            log.debug("Sending completion email to patient: {}", appointment.getPatient().getEmail());
//            emailService.sendEmail(
//                    appointment.getPatient().getEmail(),
//                    "Appointment Completed",
//                    "Hi " + appointment.getPatient().getName() +
//                            ", your appointment with Dr. " + appointment.getDoctor().getName() +
//                            " has been marked as completed.\n\nMedications: " + dto.getMedications() +
//                            "\nFeedback: " + dto.getFeedback() +
//                            "\n\nRegards,\nMedicus Team"
//            );
//        } else {
//            log.error("Invalid patient email format: {}", appointment.getPatient().getEmail());
//            throw new IllegalArgumentException("Invalid email format: " + appointment.getPatient().getEmail());
//        }
    }

    @Transactional
    public void rescheduleAppointment(AppointmentRescheduleDTO dto) {

        log.info("Rescheduling appointment: appointmentId={} to newDate={} at newTime={}",
                dto.getAppointmentId(), dto.getNewDate(), dto.getNewTime());

        Appointments appointment = appointmentRepository.findByAppointmentId(dto.getAppointmentId())
                .orElseThrow(() -> {
                    log.warn("Appointment not found with ID: {}", dto.getAppointmentId());
                    return new ResourceNotFoundException("Appointment not found with ID: " + dto.getAppointmentId());
                });
        log.debug("Appointment found: doctorId={}, patientId={}, currentDate={}, currentTime={}",
                appointment.getDoctor().getDoctorId(),
                appointment.getPatient().getPatientId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime());

        if (appointment.getStatus() != Appointments.Status.SCHEDULED) {
            log.warn("Invalid appointment status for rescheduling: {}", appointment.getStatus());
            throw new InvalidAppointmentStateException("Only scheduled appointments can be rescheduled.");
        }

        Doctor doctor = appointment.getDoctor();
        boolean isLeaveDay = doctorManageScheduleRepository.existsByDoctorAndUnavailableDate(doctor, dto.getNewDate());
        if (isLeaveDay) {
            log.warn("Doctor is on leave on the selected date: {}", dto.getNewDate());
            throw new SlotUnavailableException("Doctor is on leave on the selected date.");
        }

        boolean isSlotTaken = appointmentRepository.existsByDoctorAndAppointmentDateAndAppointmentTimeAndStatusIn(
                doctor,
                dto.getNewDate(),
                dto.getNewTime(),
                List.of(Appointments.Status.SCHEDULED, Appointments.Status.RESCHEDULED)
        );
        if (isSlotTaken) {
            log.warn("Selected slot already booked for doctorId={} on {} at {}", doctor.getDoctorId(), dto.getNewDate(), dto.getNewTime());
            throw new SlotUnavailableException("Selected slot is already booked.");
        }

        if (dto.getNewDate().equals(appointment.getAppointmentDate()) &&
                dto.getNewTime().equals(appointment.getAppointmentTime())) {
            log.warn("New date and time are same as current appointment for appointmentId={}", dto.getAppointmentId());
            throw new BadRequestException("New date and time must be different from current appointment.");
        }

        appointment.setAppointmentDate(dto.getNewDate());
        appointment.setAppointmentTime(dto.getNewTime());
        appointment.setStatus(Appointments.Status.RESCHEDULED);
        log.info("Appointment updated to RESCHEDULED: appointmentId={}, newDate={}, newTime={}",
                appointment.getAppointmentId(), dto.getNewDate(), dto.getNewTime());

        appointmentRepository.save(appointment);
        log.info("Appointment saved to repository: appointmentId={}", appointment.getAppointmentId());

//        if (emailEnabled && isValidEmail(appointment.getPatient().getEmail())) {
//            log.debug("Sending reschedule email to patient: {}", appointment.getPatient().getEmail());
//            emailService.sendEmail(
//                    appointment.getPatient().getEmail(),
//                    "Appointment Rescheduled",
//                    "Hi " + appointment.getPatient().getName() +
//                            ", your appointment with Dr. " + appointment.getDoctor().getName() +
//                            " has been rescheduled to " + dto.getNewDate() +
//                            " at " + dto.getNewTime() + ".\n\nRegards,\nMedicus Team"
//            );
//        } else {
//            log.error("Invalid patient email format: {}", appointment.getPatient().getEmail());
//            throw new InvalidEmailException("Invalid email format: " + appointment.getPatient().getEmail());
//        }
//
//        if (emailEnabled && isValidEmail(appointment.getDoctor().getEmail())) {
//            log.debug("Sending reschedule email to doctor: {}", appointment.getDoctor().getEmail());
//            emailService.sendEmail(
//                    appointment.getDoctor().getEmail(),
//                    "Appointment Rescheduled",
//                    "Hi Dr. " + appointment.getDoctor().getName() +
//                            ", the appointment with patient " + appointment.getPatient().getName() +
//                            " has been rescheduled to " + dto.getNewDate() +
//                            " at " + dto.getNewTime() + ".\n\nRegards,\nMedicus Team"
//            );
//        } else {
//            log.error("Invalid doctor email format: {}", appointment.getDoctor().getEmail());
//            throw new InvalidEmailException("Invalid email format: " + appointment.getDoctor().getEmail());
//        }

        log.info("Reschedule flow completed for appointmentId: {}", appointment.getAppointmentId());
    }


    @Transactional
    public void cancelAppointment(AppointmentCancelDTO dto) {

        log.info("Cancelling appointment: appointmentId={}", dto.getAppointmentId());

        Appointments appointment = appointmentRepository.findByAppointmentId(dto.getAppointmentId())
                .orElseThrow(() -> {
                    log.warn("Appointment not found with ID: {}", dto.getAppointmentId());
                    return new RuntimeException("Appointment not found with ID: " + dto.getAppointmentId());
                });
        log.debug("Appointment found: doctorId={}, patientId={}, status={}, date={}, time={}",
                appointment.getDoctor().getDoctorId(),
                appointment.getPatient().getPatientId(),
                appointment.getStatus(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime());

        if (appointment.getStatus() == Appointments.Status.COMPLETED || appointment.getStatus() == Appointments.Status.CANCELLED) {
            log.warn("Appointment already in terminal state ({}), cannot cancel: appointmentId={}",
                    appointment.getStatus(), dto.getAppointmentId());
            throw new InvalidAppointmentStateException("Appointment is already completed or cancelled.");
        }

        appointment.setStatus(Appointments.Status.CANCELLED);
        log.info("Appointment marked as CANCELLED: appointmentId={}", dto.getAppointmentId());

        appointmentRepository.save(appointment);
        log.info("Appointment saved to repository: appointmentId={}", dto.getAppointmentId());

//        if (emailEnabled && isValidEmail(appointment.getPatient().getEmail())) {
//            log.debug("Sending cancellation email to patient: {}", appointment.getPatient().getEmail());
//            emailService.sendEmail(
//                    appointment.getPatient().getEmail(),
//                    "Appointment Cancelled",
//                    "Hi " + appointment.getPatient().getName() +
//                            ", your appointment with Dr. " + appointment.getDoctor().getName() +
//                            " on " + appointment.getAppointmentDate() +
//                            " at " + appointment.getAppointmentTime() +
//                            " has been cancelled.\n\nRegards,\nMedicus Team"
//            );
//        } else {
//            log.error("Invalid patient email format: {}", appointment.getPatient().getEmail());
//            throw new InvalidEmailException("Invalid email format: " + appointment.getPatient().getEmail());
//        }
//
//        if (emailEnabled && isValidEmail(appointment.getDoctor().getEmail())) {
//            log.debug("Sending cancellation email to doctor: {}", appointment.getDoctor().getEmail());
//            emailService.sendEmail(
//                    appointment.getDoctor().getEmail(),
//                    "Appointment Cancelled",
//                    "Hi Dr. " + appointment.getDoctor().getName() +
//                            ", the appointment with patient " + appointment.getPatient().getName() +
//                            " scheduled on " + appointment.getAppointmentDate() +
//                            " at " + appointment.getAppointmentTime() +
//                            " has been cancelled.\n\nRegards,\nMedicus Team"
//            );
//        } else {
//            log.error("Invalid doctor email format: {}", appointment.getDoctor().getEmail());
//            throw new InvalidEmailException("Invalid email format: " + appointment.getDoctor().getEmail());
//        }

        log.info("Cancellation flow completed for appointmentId: {}", dto.getAppointmentId());
    }
}
