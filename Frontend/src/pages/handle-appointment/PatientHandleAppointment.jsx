import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import styles from "./PatientHandleAppointment.module.css";
import NavbarSwitcher from "../../components/NavbarSwitcher";
import FooterPage from "../../components/footer/FooterPage";
import Calendar from "react-calendar";
import DocImage from "../../assets/DocImage.png";

import { patientService } from "../../Services/patientService";
import { patientAppointmentService } from "../../Services/patientAppointmentService";
import { doctorScheduleService } from "../../Services/doctorScheduleService";
import { appointmentService } from "../../Services/appointmentService";

const DEFAULT_SLOTS = [
  "09:00", "10:00", "11:00", "12:00",
  "14:00", "15:00", "16:00", "17:00"
];

const PatientHandleAppointment = () => {
  const navigate = useNavigate();

  const appointmentId = sessionStorage.getItem("rescheduleAppointmentId");
  const patientUserId = sessionStorage.getItem("userId");

  const [doctor, setDoctor] = useState(null);
  const [patient, setPatient] = useState(null);
  const [appointment, setAppointment] = useState(null);

  const [selectedDate, setSelectedDate] = useState(new Date());
  const [selectedSlot, setSelectedSlot] = useState("");
  const [slots, setSlots] = useState([]);
  const [leaveDates, setLeaveDates] = useState([]);
  const [loadingSlots, setLoadingSlots] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!appointmentId || !patientUserId) {
      alert("Missing appointment or patient info.");
      navigate("/patient-dashboard");
    }
  }, [appointmentId, patientUserId, navigate]);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const app = await patientAppointmentService.getAppointmentDetails(appointmentId);
        console.log("Appointment Data:", app);
        console.log(app.doctorId);
        const pat = await patientService.getPatientProfileByUserId(patientUserId);
        const doc = await patientService.getDoctorProfileForPatient(app.doctorId);

        setAppointment(app);
        setPatient(pat);
        setDoctor(doc);
      } catch (err) {
        console.error("Failed to load data:", err);
        alert("Error loading appointment data.");
        navigate("/patient-dashboard");
      }
    };

    fetchData();
  }, [appointmentId, patientUserId, navigate]);

  useEffect(() => {
    if (!doctor?.doctorId) return;

    const fetchLeaveDates = async () => {
      try {
        const dates = await doctorScheduleService.getLeaveDates(doctor.doctorId);
        setLeaveDates(dates || []);
      } catch (err) {
        console.error("Failed to fetch leave dates:", err);
      }
    };

    fetchLeaveDates();
  }, [doctor]);

  useEffect(() => {
    if (!doctor?.doctorId || !patient?.patientId || !appointment?.appointmentId) return;

    const fetchSlots = async () => {
      console.log("Fetching slots for date:", selectedDate);
      setLoadingSlots(true);
      try {
        const dateStr = selectedDate.toISOString().split("T")[0];
        const isLeaveDay = leaveDates.includes(dateStr);

        const appointments = await patientAppointmentService.getUpcomingAppointments(patient.patientId);
        const bookedTimes = appointments
          .filter(a => a.appointmentDate === dateStr && a.appointmentId !== appointment.appointmentId)
          .map(a => a.appointmentTime);

        const computed = DEFAULT_SLOTS.map(time => {
          if (isLeaveDay) return { time, status: "leave" };
          if (bookedTimes.includes(time)) return { time, status: "booked" };
          return { time, status: "available" };
        });

        setSlots(computed);
        if (!computed.find(s => s.time === selectedSlot && s.status === "available")) {
          setSelectedSlot("");
        }
      } catch (err) {
        console.error("Slot fetch failed:", err);
      } finally {
        setLoadingSlots(false);
      }
    };

    fetchSlots();
  }, [selectedDate, doctor, patient, appointment, selectedSlot, leaveDates]);

  const handleReschedule = async () => {
    if (!selectedSlot) {
      alert("Please select a slot.");
      return;
    }

    try {
      setSubmitting(true);
      await appointmentService.rescheduleAppointment({
        appointmentId: appointment.appointmentId,
        newDate: selectedDate,
        newTime: selectedSlot
      });
      alert("Appointment rescheduled successfully!");
      // sessionStorage.removeItem("rescheduleAppointmentId");
      navigate("/patient-dashboard");
    } catch (err) {
      console.error("Reschedule failed:", err);
      alert("Failed to reschedule appointment.");
    } finally {
      setSubmitting(false);
    }
  };

  if (!doctor || !patient || !appointment) {
    return <div className={styles.loading}>Loading...</div>;
  }

  return (
    <div>
  <NavbarSwitcher patientData={patient} />

  <main className={styles.bookingContainer}>
    <h2 className={styles.pageTitle}>
      <p>Rescheduling Appointment with</p>
      <span>{doctor.name || 'Our Specialist'}</span>
    </h2>

    <section className={styles.doctorInfo} aria-labelledby="doctor-info">
      <div className={styles.profileHeader}>
        <img src={DocImage} alt={`Dr. ${doctor.name}`} />
        <div>
          <h3>Dr. {doctor.name}</h3>
          <h4>{doctor.speciality || 'Unknown'}</h4>
        </div>
      </div>
    </section>

    <section className={styles.bookingDetails}>
      <h3>Existing Appointment</h3>
      <div className={styles.formGrid}>
        <div className={styles.formGroup}>
          <label htmlFor="concern">Concern</label>
          <textarea id="concern" value={appointment.concern} disabled />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="type">Type</label>
          <select id="type" value={appointment.type} disabled>
            <option>{appointment.type}</option>
          </select>
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="allergies">Allergies</label>
          <textarea id="allergies" value={appointment.allergies} disabled />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="paymentMethod">Payment Method</label>
          <input id="paymentMethod" value={appointment.paymentMethod} disabled />
        </div>
      </div>
    </section>

    <section className={styles.dateAndSlots}>
      <div className={styles.calendarWrap}>
        <label>Select New Date</label>
        <Calendar
          onChange={setSelectedDate}
          value={selectedDate}
          tileDisabled={({ date }) => date < new Date()}
          tileClassName={({ date }) => {
            const dateStr = date.toISOString().split("T")[0];
            return leaveDates.includes(dateStr) ? styles.leaveDate : null;
          }}
        />
      </div>

      <div className={styles.slotsWrap}>
        <label>Available Slots</label>
        {loadingSlots ? (
          <p className={styles.status}>Loading slots...</p>
        ) : (
          <div className={styles.slotGrid}>
            {slots.map(slot => (
              <button
                key={slot.time}
                className={[
                  styles.slot,
                  slot.status === "available" && styles.available,
                  slot.status === "booked" && styles.booked,
                  slot.status === "leave" && styles.leave,
                  selectedSlot === slot.time && styles.selected
                ].join(" ")}
                disabled={slot.status !== "available"}
                onClick={() => setSelectedSlot(slot.time)}
              >
                {slot.time}
              </button>
            ))}
          </div>
        )}
      </div>
    </section>

    <section className={styles.ctaBtns}>
      <button
        type="submit"
        onClick={handleReschedule}
        disabled={submitting || !selectedSlot}
      >
        {submitting ? "Rescheduling..." : "Confirm Reschedule"}
      </button>
      <button
        type="button"
        onClick={() => setSelectedSlot("")}
        className={styles.secondaryBtn}
      >
        Clear Selection
      </button>
    </section>
  </main>

  <FooterPage />
</div>
  );
};

export default PatientHandleAppointment;