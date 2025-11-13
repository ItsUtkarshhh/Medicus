package com.medicus.backend.repository;

import com.medicus.backend.entity.Doctor;
import com.medicus.backend.entity.MedicalHistory;
import com.medicus.backend.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MedicalHistoryRepository extends JpaRepository<MedicalHistory, Integer> {

    List<MedicalHistory> findByPatientOrderByAppointmentDateDescAppointmentTimeDesc(Patient patient);

    @Query("SELECT mh FROM MedicalHistory mh WHERE mh.patient = :patient AND mh.appointmentDate >= :fromDate ORDER BY mh.appointmentDate DESC, mh.appointmentTime DESC")
    List<MedicalHistory> findRecentHistoryForPatient(Patient patient, LocalDate fromDate);

    List<MedicalHistory> findByDoctor(Doctor doctor);

    MedicalHistory findByAppointment_AppointmentId(String appointmentId);

    // Auto Generated Methods : save(MedicalHistory medicalHistory), findById(Integer id), findAll() & deleteById(Integer id)
}
