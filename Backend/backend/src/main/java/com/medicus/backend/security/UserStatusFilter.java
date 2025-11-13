package com.medicus.backend.security;

import com.medicus.backend.entity.Doctor;
import com.medicus.backend.entity.Patient;
import com.medicus.backend.entity.User;
import com.medicus.backend.repository.DoctorRepository;
import com.medicus.backend.repository.PatientRepository;
import com.medicus.backend.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class UserStatusFilter extends OncePerRequestFilter {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UserDetails userDetails) {

            String email = userDetails.getUsername();
            User user = userRepository.findByEmail(email).orElse(null);

            if (user != null) {
                switch (user.getRole()) {
                    case DOCTOR -> {
                        Doctor doctor = doctorRepository.findByUser(user).orElse(null);
                        if (doctor != null && doctor.getStatus() == Doctor.DoctorStatus.INACTIVE) {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                                    "Doctor account is deactivated. Please register again.");
                            return;
                        }
                    }
                    case PATIENT -> {
                        Patient patient = patientRepository.findByUser(user).orElse(null);
                        if (patient != null && patient.getStatus() == Patient.PatientStatus.INACTIVE) {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                                    "Patient account is deactivated. Please register again.");
                            return;
                        }
                    }
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
