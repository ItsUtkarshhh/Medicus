package com.medicus.backend.security;

import com.medicus.backend.entity.Doctor;
import com.medicus.backend.entity.Patient;
import com.medicus.backend.entity.User;
import com.medicus.backend.repository.DoctorRepository;
import com.medicus.backend.repository.PatientRepository;
import com.medicus.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        switch (user.getRole()) {
            case DOCTOR -> {
                Doctor doctor = doctorRepository.findByUser(user)
                        .orElseThrow(() -> new UsernameNotFoundException("Doctor profile not found"));
                if (doctor.getStatus() == Doctor.DoctorStatus.INACTIVE) {
                    throw new DisabledException("Doctor account is deactivated. Please register again.");
                }
            }
            case PATIENT -> {
                Patient patient = patientRepository.findByUser(user)
                        .orElseThrow(() -> new UsernameNotFoundException("Patient profile not found"));
                if (patient.getStatus() == Patient.PatientStatus.INACTIVE) {
                    throw new DisabledException("Patient account is deactivated. Please register again.");
                }
            }
        }

        return new org.springframework.security.core.userdetails.User(
            user.getEmail(),
            user.getPassword(),
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
}
