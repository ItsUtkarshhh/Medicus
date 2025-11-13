import React from 'react';
import styles from './Hero.module.css';
import DocImage from '../assets/DocImage.png';
import doctorPatient from '../assets/docpat.webp';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

function Hero() {
  const navigate = useNavigate();
  const { role } = useAuth();

  const handleBookAppointment = () => {
    if (role === 'PATIENT') {
      navigate('/patient-doctorlist');
    } else if (role === 'DOCTOR') {
      alert('Only patients can book appointments.');
    } else {
      navigate('/login-patient');
    }
  };

  return (
    <main className={styles.hero}>
      <div className={styles.heroLeft}>
        <p className={styles.rating}><span>&#9733;</span> 4.9 (4824 Reviews)</p>
        <h1>Exceptional Health Care, Every Step Of The Way</h1>
        <p className={styles.subHeading}>
          Seamless healthcare access, book appointments, manage profiles and track medical history with ease, anytime, anywhere.
        </p>

        <button onClick={handleBookAppointment} className={styles.bookButton}>
          Book Appointment
        </button>

        <div className={styles.smallCards}>
          <div className={styles.smallCardB}>
            <p className={styles.cardTitle}>24/7 Service <br /> Available</p>
            <img src={DocImage} alt="Doctor" />
          </div>
          <div className={styles.smallCardP}>
            <p className={styles.cardTitle}>Find The Best <br /> Doctors</p>
            <img src={DocImage} alt="Doctor" />
          </div>
        </div>
      </div>

      <div className={styles.heroRight}>
        <div className={styles.overlay}></div>
        <img src={doctorPatient} alt="Doctor and Patient" />
        <div className={styles.statsBox}>
          <div>
            <h3>100+</h3>
            <p>Doctors</p>
          </div>
          <div>
            <h3>400+</h3>
            <p>Recovered Patients</p>
          </div>
          <div>
            <h3>98%</h3>
            <p>Satisfied Clients</p>
          </div>
        </div>
      </div>
    </main>
  );
}

export default Hero;