import React from 'react';
import styles from './DefaultNavbar.module.css';
import { Link } from 'react-router-dom';

const DefaultNavbar = () => {
  return (
    <header className={styles.navContainer}>
      <a href="#home" className={styles.navLeft}>Medicus</a>

      <nav>
        <ul className={styles.navCenter}>
          <li><a href="#home">Home</a></li>
          <li><a href="#services">Services</a></li>
          <li><a href="#doctors">Doctors</a></li>
          <li><a href="#about">About</a></li>
          <li><a href="#footer">Contact</a></li>
        </ul>
      </nav>

      <Link to="/choose-login" className={styles.navRight}>Register</Link>
    </header>
  );
};

export default DefaultNavbar;