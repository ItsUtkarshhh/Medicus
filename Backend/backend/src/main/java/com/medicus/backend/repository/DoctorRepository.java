package com.medicus.backend.repository;

import com.medicus.backend.entity.Doctor;
import com.medicus.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Integer> {

    Optional<Doctor> findByEmail(String email);

    Optional<Doctor> findByUser(User user);

    Optional<Doctor> findByUser_Id(Integer id);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    List<Doctor> findBySpecialityIgnoreCase(String speciality);

    List<Doctor> findByStatus(Doctor.DoctorStatus status);

    List<Doctor> findBySpecialityIgnoreCaseAndStatus(String speciality, Doctor.DoctorStatus status);

    Optional<Doctor> findByDoctorIdAndStatus(Integer doctorId, Doctor.DoctorStatus status);

    // Auto Generated Methods : save(Doctor doctor), findById(Integer id), findAll() & deleteById(Integer id)
}