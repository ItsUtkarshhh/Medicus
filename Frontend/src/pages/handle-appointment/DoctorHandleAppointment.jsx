import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import styles from "./DoctorHandleAppointment.module.css";
import NavbarSwitcher from "../../components/NavbarSwitcher";
import FooterPage from "../../components/footer/FooterPage";
import Calendar from "react-calendar";
import DocImage from "../../assets/DocImage.png";

import { doctorAppointmentService } from "../../Services/doctorAppointmentService";
import { doctorScheduleService } from "../../Services/doctorScheduleService";
import { appointmentService } from "../../Services/appointmentService";
import { doctorService } from "../../Services/doctorService";

const DEFAULT_SLOTS = [
  "09:00", "10:00", "11:00", "12:00",
  "14:00", "15:00", "16:00", "17:00"
];

const DoctorHandleAppointment = () => {
  const navigate = useNavigate();

  const appointmentId = sessionStorage.getItem("doctorHandleAppointmentId");
  const doctorUserId = sessionStorage.getItem("userId");

  const [doctor, setDoctor] = useState(null);
  const [patient, setPatient] = useState(null);
  const [appointment, setAppointment] = useState(null);

  const [selectedDate, setSelectedDate] = useState(new Date());
  const [selectedSlot, setSelectedSlot] = useState("");
  const [slots, setSlots] = useState([]);
  const [leaveDates, setLeaveDates] = useState([]);
  const [loadingSlots, setLoadingSlots] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const [medications, setMedications] = useState("");
  const [feedback, setFeedback] = useState("");

  useEffect(() => {
    if (!appointmentId || !doctorUserId) {
      alert("Missing appointment or doctor info.");
      navigate("/doctor-dashboard");
    }
  }, [appointmentId, doctorUserId, navigate]);

  useEffect(() => {
  const fetchData = async () => {
  try {
      const app = await doctorAppointmentService.getAppointmentDetails(appointmentId);
      console.log("Fetched appointment:", app);

      const doc = await doctorService.getDoctorProfileByUserId(doctorUserId);
      console.log("Fetched doctor:", doc);

      const pat = await doctorService.getPatientProfileForDoctor(app.patientId);
      console.log("Fetched patient:", pat);

      setAppointment(app);
      setDoctor(doc);
      setPatient(pat);
  } catch (err) {
      console.error("Failed to load data:", err);
      alert("Error loading appointment data.");
      navigate("/doctor-dashboard");
  }
  };

  fetchData();
  }, [appointmentId, doctorUserId, navigate]);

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
    if (!doctor?.doctorId || !appointment?.appointmentId) return;

    const fetchSlots = async () => {
      setLoadingSlots(true);
      try {
        const dateStr = selectedDate.toISOString().split("T")[0];
        const isLeaveDay = leaveDates.includes(dateStr);

        const appointments = await doctorAppointmentService.getUpcomingAppointments(doctor.doctorId);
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
  }, [selectedDate, doctor, appointment, selectedSlot, leaveDates]);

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
      navigate("/doctor-dashboard");
    } catch (err) {
      console.error("Reschedule failed:", err);
      alert("Failed to reschedule appointment.");
    } finally {
      setSubmitting(false);
    }
  };

  const handleComplete = async () => {
    if (!medications.trim() || !feedback.trim()) {
      alert("Please fill in both medications and feedback.");
      return;
    }

    try {
      setSubmitting(true);
      await doctorAppointmentService.completeAppointment({
        appointmentId: appointment.appointmentId,
        medications,
        feedback
      });
      alert("Appointment marked as completed.");
      navigate("/doctor-dashboard");
    } catch (err) {
      console.error("Completion failed:", err);
      alert("Failed to complete appointment.");
    } finally {
      setSubmitting(false);
    }
  };

  if (!doctor || !patient || !appointment) {
    return <div className={styles.loading}>Loading...</div>;
  }

  return (
    <div>
      <NavbarSwitcher doctorData={doctor} />

      <div className={styles.bookingContainer}>
        <div>
          <h2>Manage Appointment with</h2>
          <span id={styles.patientName}>{patient.name}</span>
        </div>

        <div className={styles.profileHeader}>
          <img src={DocImage} alt="Doctor" />
          <div>
            <h3>Dr. {doctor.name}</h3>
            <h4>{doctor.speciality}</h4>
          </div>
        </div>

        <div className={styles.bookingDetails}>
          <h3>Existing Appointment</h3>
          <div className={styles.appointmentInfo}>
            <div>
              <label>Concern</label>
              <textarea value={appointment.concern} rows={1} disabled /> 
            </div>

            <div>
              <label>Type</label>
              <select value={appointment.type} disabled>
                <option>{appointment.type}</option>
              </select>
            </div>

            <div>
              <label>Allergies</label>
              <textarea value={appointment.allergies} rows={1} disabled />
            </div>

            <div>
              <label>Payment Method</label>
              <input value={appointment.paymentMethod} disabled />
            </div>
          </div>

        </div>

        <div className={styles.dateAndSlots}>
          <div>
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

          <div>
            <label>Available Slots</label>
            {loadingSlots ? (
              <p>Loading slots...</p>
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
        </div>

        <div className={styles.bookingDetails}>
          <h3>Complete Appointment</h3>

          <label>Medications</label>
          <textarea
            value={medications}
            onChange={e => setMedications(e.target.value)}
            placeholder="Prescribed medications..."
          />

          <label>Feedback</label>
          <textarea
            value={feedback}
            onChange={e => setFeedback(e.target.value)}
            placeholder="Doctor's feedback..."
          />
        </div>

        <div className={styles.ctaBtns}>
          <button
            onClick={handleReschedule}
            disabled={submitting || !selectedSlot}
          >
            {submitting ? "Rescheduling..." : "Confirm Reschedule"}
          </button>

          <button
            onClick={handleComplete}
            disabled={submitting || !medications.trim() || !feedback.trim()}
          >
            {submitting ? "Submitting..." : "Complete Appointment"}
          </button>

          <button
            onClick={() => {
              setSelectedSlot("");
              setMedications("");
              setFeedback("");
            }}
            className={styles.secondaryBtn}
          >
            Clear All
          </button>
        </div>
      </div>

      <FooterPage />
    </div>
  );
};

export default DoctorHandleAppointment;
