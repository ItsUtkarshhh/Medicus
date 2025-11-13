import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { patientService } from "../../Services/patientService";
import { doctorScheduleService } from "../../Services/doctorScheduleService";
import { patientAppointmentService } from "../../Services/patientAppointmentService";
import styles from "./BookAppointment.module.css";
import NavbarSwitcher from "../../components/NavbarSwitcher.jsx";
import DocImage from "../../assets/DocImage.png";
import Calendar from "react-calendar";
import FooterPage from "../../components/footer/FooterPage.jsx";

const DEFAULT_SLOTS = [
  "09:00", "10:00", "11:00", "12:00",
  "14:00", "15:00", "16:00", "17:00"
];

const BookAppointment = () => {
  const navigate = useNavigate();

  const doctorId = sessionStorage.getItem("doctorId");
  const patientUserId = sessionStorage.getItem("userId");
  const role = sessionStorage.getItem("role");

  const [doctor, setDoctor] = useState(null);
  const [patient, setPatient] = useState(null);
  const [selectedDate, setSelectedDate] = useState(new Date());
  const [slots, setSlots] = useState([]);
  const [selectedSlot, setSelectedSlot] = useState("");
  const [formData, setFormData] = useState({
    concern: "",
    type: "",
    paymentMethod: "",
    allergies: ""
  });

  const [loadingSlots, setLoadingSlots] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!doctorId) {
      console.warn("Missing doctorId in sessionStorage");
      navigate("/patient-doctorlist", { replace: true });
    }
  }, [doctorId, navigate]);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [doc, pat] = await Promise.all([
          patientService.getDoctorProfileForPatient(doctorId),
          patientService.getPatientProfileByUserId(patientUserId)
        ]);
        setDoctor(doc);
        setPatient(pat);
      } catch (err) {
        console.error("Failed to load doctor or patient:", err);
      }
    };

    if (doctorId && patientUserId) fetchData();
  }, [doctorId, patientUserId]);

  useEffect(() => {
    const fetchSlots = async () => {
      if (!doctor?.doctorId) return;
      setLoadingSlots(true);
      try {
        const dateStr = selectedDate.toISOString().split("T")[0];

        const leaveDates = await doctorScheduleService.getLeaveDates(doctorId);
        const isLeaveDay = Array.isArray(leaveDates) && leaveDates.includes(dateStr);

        const appointments = await doctorAppointmentService.getUpcomingAppointments(doctorId);
        const bookedTimes = appointments
          .filter(a => {
            const appointmentDateStr = new Date(a.appointmentDate).toISOString().split("T")[0];
            return appointmentDateStr === dateStr && ["SCHEDULED", "RESCHEDULED"].includes(a.status);
          })
          .map(a => a.appointmentTime?.slice(0, 5)); // "09:00:00" → "09:00"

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
        setSlots(DEFAULT_SLOTS.map(t => ({ time: t, status: "available" })));
      } finally {
        setLoadingSlots(false);
      }
    };

    fetchSlots();
  }, [selectedDate, doctor?.doctorId, selectedSlot]);

  const updateForm = (field, value) => {
    setFormData(prev => ({ ...prev, [field]: value }));
  };

  const handleSubmit = async () => {
    if (!patientUserId || role !== "PATIENT") {
      alert("Please log in as a patient.");
      navigate("/patient-login");
      return;
    }

    if (!selectedSlot || !formData.type || !formData.paymentMethod) {
      alert("Please fill all required fields.");
      return;
    }

    try {
      setSubmitting(true);
      const payload = {
        patientId: parseInt(patient.patientId),
        doctorId: doctor.doctorId,
        appointmentDate: selectedDate,
        appointmentTime: selectedSlot,
        concern: formData.concern,
        type: formData.type,
        paymentMethod: formData.paymentMethod,
        allergies: formData.allergies
      };

      await patientAppointmentService.bookAppointment(payload);
      alert("Appointment booked successfully!");
      navigate("/patient-dashboard");
    } catch (err) {
      console.error("Booking failed:", err);
      alert(err.message || "Failed to book appointment.");
    } finally {
      setSubmitting(false);
    }
  };

  const isProfileComplete = patient => {
    return patient.name?.trim() &&
          patient.gender &&
          patient.email &&
          patient.phoneNumber &&
          patient.bloodGroup &&
          patient.dateOfBirth;
  };

  if (!doctor || !patient) {
    return <div className={styles.loading}>Loading...</div>;
  }

  return (
    <div>
      <NavbarSwitcher patientData={patient} />

      <main className={styles.bookingContainer}>
        <h2 className={styles.pageTitle}>
          <p>Thank you for choosing</p>
          <span>{doctor.name || 'our specialist'}</span>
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
          <h3>Booking Details</h3>
          <div className={styles.formGrid}>
            <div className={styles.formGroup}>
              <label htmlFor="concern">Concern</label>
              <textarea
                id="concern"
                value={formData.concern}
                onChange={(e) => updateForm("concern", e.target.value)}
                rows={1}
              />
            </div>

            <div className={styles.formGroup}>
              <label htmlFor="type">Type</label>
              <select
                id="type"
                value={formData.type}
                onChange={(e) => updateForm("type", e.target.value)}
                rows={1}
              >
                <option value="">Select</option>
                <option value="Online">Online</option>
                <option value="In Person">In Person</option>
              </select>
            </div>

            <div className={styles.formGroup}>
              <label htmlFor="allergies">Allergies (optional)</label>
              <textarea
                id="allergies"
                value={formData.allergies}
                onChange={(e) => updateForm("allergies", e.target.value)}
              />
            </div>

            <fieldset className={styles.formGroup} id={styles.paymentMethodFieldset}>
              <legend>Payment Method</legend>
              <div className={styles.paymentOptions}>
                {["Card", "UPI", "Cash"].map((method) => (
                  <label key={method}>
                    <input
                      type="radio"
                      name="paymentMethod"
                      value={method}
                      checked={formData.paymentMethod === method}
                      onChange={(e) => updateForm("paymentMethod", e.target.value)}
                    />
                    {method}
                  </label>
                ))}
              </div>
            </fieldset>
          </div>
        </section>

        <section className={styles.dateAndSlots}>
          <div className={styles.calendarWrap}>
            <label>Select Date</label>
            <Calendar
              onChange={setSelectedDate}
              value={selectedDate}
              tileDisabled={({ date }) => date < new Date()}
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
                  ].filter(Boolean).join(" ")}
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
            onClick={handleSubmit}
            disabled={
              submitting ||
              !selectedSlot ||
              !formData.type ||
              !formData.paymentMethod ||
              !isProfileComplete(patient)
            }
          >
            {submitting ? "Booking..." : "Book Now"}
          </button>
          <button
            type="button"
            onClick={() => setSelectedSlot("")}
            className={styles.secondaryBtn}
          >
            Re-schedule
          </button>
          
          </section>
        {!isProfileComplete(patient) && (
            <p className={styles.warning}>
              *Please complete your profile before booking an appointment.
            </p>
          )}
      </main>

      <FooterPage />
    </div>
  );
};

export default BookAppointment;