package com.medicus.backend.repository;

import com.medicus.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Auto Generated Methods : save(User user), findById(Integer id), findAll() & deleteById(Integer id)
}