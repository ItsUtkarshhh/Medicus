import React from 'react';
import { useNavigate } from 'react-router-dom';
import styles from './NotFound.module.css';

const NotFound = () => {
  const navigate = useNavigate();

  const handleRedirect = () => {
    const role = sessionStorage.getItem('role');
    if (role === 'PATIENT') {
      navigate('/patient-dashboard');
    } else if (role === 'DOCTOR') {
      navigate('/doctor-dashboard');
    } else {
      navigate('/');
    }
  };

  return (
    <main className={styles.container}>
      <section className={styles.card}>
        <h1 className={styles.code}>404</h1>
        <p className={styles.message}>This page isn’t available.</p>
        <p className={styles.subtext}>It might have been removed or the URL might be incorrect.</p>
        <button className={styles.homeButton} onClick={handleRedirect}>
          Return to Home
        </button>
      </section>
    </main>
  );
};

export default NotFound;