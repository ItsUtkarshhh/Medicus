package com.medicus.backend.repository;

import com.medicus.backend.entity.Appointments;
import com.medicus.backend.entity.Doctor;
import com.medicus.backend.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointments, Integer> {

    Optional<Appointments> findByAppointmentId(String appointmentId);

    List<Appointments> findByAppointmentDate(LocalDate appointmentDate);

    List<Appointments> findByDoctorAndAppointmentDate(Doctor doctor, LocalDate date);

    List<Appointments> findByPatient(Patient patient);

    boolean existsByPatientAndDoctorAndAppointmentDateAndAppointmentTime(Patient patient, Doctor doctor, LocalDate date, LocalTime time);

    boolean existsByDoctorAndAppointmentDateAndAppointmentTime(Doctor doctor, LocalDate date, LocalTime time);

    @Query("SELECT a FROM Appointments a WHERE a.patient = :patient AND a.appointmentDate >= :date AND a.status IN ('SCHEDULED', 'RESCHEDULED') ORDER BY a.appointmentDate ASC, a.appointmentTime ASC")
    List<Appointments> findUpcomingAppointmentsForPatient(@Param("patient") Patient patient, @Param("date") LocalDate date);

    @Query("SELECT a FROM Appointments a " + "WHERE a.patient = :patient AND a.status = 'COMPLETED' AND a.appointmentDate >= :fromDate " + "ORDER BY a.appointmentDate DESC, a.appointmentTime DESC")
    List<Appointments> findRecentCompletedAppointmentsForPatient(@Param("patient") Patient patient, @Param("fromDate") LocalDate fromDate);

    @Query("SELECT a FROM Appointments a " + "WHERE a.patient = :patient AND a.status = 'CANCELLED' AND a.appointmentDate >= :fromDate " + "ORDER BY a.appointmentDate DESC, a.appointmentTime DESC")
    List<Appointments> findRecentCancelledAppointmentsForPatient(@Param("patient") Patient patient, @Param("fromDate") LocalDate fromDate);

    @Query("SELECT a FROM Appointments a " + "WHERE a.doctor = :doctor AND a.appointmentDate >= :date AND a.status IN ('SCHEDULED', 'RESCHEDULED') " + "ORDER BY a.appointmentDate ASC, a.appointmentTime ASC")
    List<Appointments> findUpcomingAppointmentsForDoctor(@Param("doctor") Doctor doctor, @Param("date") LocalDate date);

    @Query("SELECT a FROM Appointments a " + "WHERE a.doctor = :doctor AND a.status = 'COMPLETED' AND a.appointmentDate >= :fromDate " + "ORDER BY a.appointmentDate DESC, a.appointmentTime DESC")
    List<Appointments> findRecentCompletedAppointmentsForDoctor(@Param("doctor") Doctor doctor, @Param("fromDate") LocalDate fromDate);

    @Query("SELECT a FROM Appointments a " + "WHERE a.doctor = :doctor AND a.status = 'CANCELLED' AND a.appointmentDate >= :fromDate " + "ORDER BY a.appointmentDate DESC, a.appointmentTime DESC")
    List<Appointments> findRecentCancelledAppointmentsForDoctor(@Param("doctor") Doctor doctor, @Param("fromDate") LocalDate fromDate);

    @Query("SELECT COUNT(a) FROM Appointments a " + "WHERE a.patient = :patient AND a.appointmentDate >= :date AND a.status IN ('SCHEDULED', 'RESCHEDULED')")
    int countUpcomingAppointmentsForPatient(@Param("patient") Patient patient, @Param("date") LocalDate date);

    @Query("SELECT COUNT(a) FROM Appointments a WHERE a.patient = :patient AND a.status = 'CANCELLED'")
    int countCancelledAppointmentsForPatient(@Param("patient") Patient patient);

    @Query("SELECT COUNT(a) FROM Appointments a WHERE a.patient = :patient AND a.status = 'COMPLETED'")
    int countCompletedAppointmentsForPatient(@Param("patient") Patient patient);
    
    @Query("SELECT COUNT(a) FROM Appointments a WHERE a.doctor = :doctor AND a.appointmentDate >= :date AND a.status IN ('SCHEDULED', 'RESCHEDULED')")
    int countUpcomingAppointmentsForDoctor(@Param("doctor") Doctor doctor, @Param("date") LocalDate date);

    @Query("SELECT COUNT(a) FROM Appointments a WHERE a.doctor = :doctor AND a.status = 'CANCELLED'")
    int countCancelledAppointmentsForDoctor(@Param("doctor") Doctor doctor);

    @Query("SELECT COUNT(a) FROM Appointments a WHERE a.doctor = :doctor AND a.status = 'COMPLETED'")
    int countCompletedAppointmentsForDoctor(@Param("doctor") Doctor doctor);

    
    List<Appointments> findByPatientAndStatusIn(Patient patient, List<Appointments.Status> statuses);

    List<Appointments> findByDoctorAndStatusIn(Doctor doctor, List<Appointments.Status> statuses);

    Long countByPatientAndStatusIn(Patient patient, List<Appointments.Status> statuses);

    Long countByDoctorAndStatusIn(Doctor doctor, List<Appointments.Status> statuses);

    boolean existsByDoctorAndAppointmentDateAndAppointmentTimeAndStatusIn(
            Doctor doctor,
            LocalDate appointmentDate,
            LocalTime appointmentTime,
            List<Appointments.Status> statuses
    );

    // Auto Generated Methods : save(Appointments appointments), findById(Integer id), findAll() & deleteById(Integer id)
}
