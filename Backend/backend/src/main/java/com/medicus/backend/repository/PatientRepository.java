package com.medicus.backend.repository;

import com.medicus.backend.entity.Patient;
import com.medicus.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Integer> {

    Optional<Patient> findByEmail(String email);

    Optional<Patient> findByUser(User user);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    List<Patient> findByStatus(Patient.PatientStatus status);

    Optional<Patient> findByPatientIdAndStatus(Integer patientId, Patient.PatientStatus status);

    // Auto Generated Methods : save(Patient patient), findById(Integer id), findAll() & deleteById(Integer id)
}