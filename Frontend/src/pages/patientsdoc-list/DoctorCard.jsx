import React from "react";
import { useNavigate } from "react-router-dom";
import styles from "./DoctorCard.module.css";

const DoctorCard = ({ doctor }) => {
  const navigate = useNavigate();

  const handleBookClick = () => {
    if (!doctor?.doctorId || !doctor?.userId) {
      alert("Doctor ID or User ID is missing.");
      return;
    }

    sessionStorage.setItem("doctorId", doctor.doctorId);
    sessionStorage.setItem("doctorUserId", doctor.userId);

    const patientUserId = sessionStorage.getItem("userId");
    if (!patientUserId) {
      alert("Patient is not logged in.");
      navigate("/patient-login");
      return;
    }

    sessionStorage.setItem("patientId", patientUserId);

    console.log("Stored Doctor ID:", doctor.doctorId);
    console.log("Stored Patient ID:", patientUserId);

    navigate("/book-appointment");
  };

  return (
    <div className={styles.card}>
      <div className={styles.newTabIcon}>&rarr;</div>

      <img src={doctor.image} alt={doctor.name} className={styles.doctorImg} />

      <div className={styles.info}>
        <h3 className={styles.name}>{doctor.name}</h3>
        <p className={styles.specialization}>{doctor.speciality?.trim() ? doctor.speciality : 'Unknown'}</p>
        <p className={styles.phone}>
          <span className={styles.icon}>
            <i className="fa-solid fa-phone"></i>
          </span>{" "}
          {doctor.phoneNumber}
        </p>
      </div>

      <button className={styles.bookBtn} onClick={handleBookClick}>
        Book Appointment
      </button>
    </div>
  );
};

export default DoctorCard;