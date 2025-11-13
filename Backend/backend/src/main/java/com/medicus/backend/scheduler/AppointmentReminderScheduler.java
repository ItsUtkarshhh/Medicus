package com.medicus.backend.scheduler;

import com.medicus.backend.entity.Appointments;
import com.medicus.backend.repository.AppointmentRepository;
import com.medicus.backend.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.medicus.backend.entity.Appointments.Status;

import java.time.LocalDate;
import java.util.List;
@Component
public class AppointmentReminderScheduler {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private EmailService emailService;

    @Value("${medicus.email.enabled}")
    private boolean emailEnabled;

    @Scheduled(cron = "0 0 9 * * ?")
    public void sendReminders() {
        if (!emailEnabled) return;

        LocalDate targetDate = LocalDate.now().plusDays(2);
        List<Appointments> appointments = appointmentRepository.findByAppointmentDate(targetDate);

        for (Appointments appointment : appointments) {
            if (appointment.getStatus() != Status.SCHEDULED && appointment.getStatus() != Status.RESCHEDULED) continue;

            sendReminderToPatient(appointment);
            sendReminderToDoctor(appointment);
        }
    }

    private void sendReminderToPatient(Appointments appointment) {
        String email = appointment.getPatient().getEmail();
        if (isValidEmail(email)) {
            emailService.sendEmail(
                    email,
                    "Upcoming Appointment Reminder",
                    "Hi " + appointment.getPatient().getName() +
                            ", this is a reminder that you have an appointment with Dr. " +
                            appointment.getDoctor().getName() + " on " + appointment.getAppointmentDate() +
                            " at " + appointment.getAppointmentTime() + ".\n\nRegards,\nMedicus Team"
            );
        }
    }

    private void sendReminderToDoctor(Appointments appointment) {
        String email = appointment.getDoctor().getEmail();
        if (isValidEmail(email)) {
            emailService.sendEmail(
                    email,
                    "Upcoming Appointment Reminder",
                    "Hi Dr. " + appointment.getDoctor().getName() +
                            ", this is a reminder that you have an appointment with patient " +
                            appointment.getPatient().getName() + " on " + appointment.getAppointmentDate() +
                            " at " + appointment.getAppointmentTime() + ".\n\nRegards,\nMedicus Team"
            );
        }
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@gmail\\.com$");
    }
}