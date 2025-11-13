import React from 'react';
import CardContainer from './CardContainer';
import styles from './ServiceOffered.module.css';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

const ServiceOffered = () => {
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
    <div id="services" className={styles.serviceContainer}>
      <div className={styles.ServicesHeading}>
        <h2><span>Full range of solutions to enhance</span> your personal wellbeing</h2>
        <p>Comprehensive Healthcare services designed to meet all your medical needs, with convenience & expertise</p>
      </div>

      <CardContainer />

      <div className={styles.bookbtn}>
        <button onClick={handleBookAppointment}>
          <p id={styles.bookIt}>Book Appointment</p>
          <span id={styles.bookArr}>&rarr;</span>
        </button>
      </div>
    </div>
  );
};

export default ServiceOffered;