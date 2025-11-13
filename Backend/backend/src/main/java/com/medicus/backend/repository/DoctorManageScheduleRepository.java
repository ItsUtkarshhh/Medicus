package com.medicus.backend.repository;

import com.medicus.backend.entity.DoctorManageSchedule;
import com.medicus.backend.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DoctorManageScheduleRepository extends JpaRepository<DoctorManageSchedule, Integer> {

    List<DoctorManageSchedule> findByDoctor(Doctor doctor);

    boolean existsByDoctorAndUnavailableDate(Doctor doctor, LocalDate unavailableDate);

    Optional<DoctorManageSchedule> findByDoctorAndUnavailableDate(Doctor doctor, LocalDate unavailableDate);

    void deleteByDoctorAndUnavailableDate(Doctor doctor, LocalDate unavailableDate);

    void deleteByDoctor(Doctor doctor);

    // Auto Generated Methods : save(DoctorManageSchedule doctorManageSchedule), findById(Integer id), findAll() & deleteById(Integer id)
}