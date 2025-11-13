import React from 'react';
import styles from './FooterPage.module.css';

const FooterPage = () => {
  return (
    <footer id="footer" className={styles.footerContainer}>
      <div className={styles.footerHeading}>
        <h1>MEDICUS</h1>
        <p>
          Where smart scheduling meets compassionate care — your health, just a click away.
        </p>
      </div>

      <div className={styles.footerContent}>
        <div className={styles.footerContentColumn}>
          <p>About Us</p>
          <p>Services</p>
          <p>Doctors</p>
          <p>Appointments</p>
          <p>Blog</p>
        </div>

        <div className={styles.footerContentColumn}>
          <p>Support</p>
          <p>Help</p>
          <p>FAQ</p>
          <p>Contact</p>
        </div>

        <div className={styles.contactTime}>
          <div className={styles.contact}>
            <div className={styles.phone}>
              <i className="fa-solid fa-phone" aria-hidden="true"></i>
            </div>
            <div>
              <p>Helpline</p>
              <p>+91 - XXXXX XXXXX</p>
            </div>
          </div>

          <div className={styles.timings}>
            <div className={styles.calendar}>
              <i className="fa-solid fa-calendar-week" aria-hidden="true"></i>
            </div>
            <div>
              <p>Timings</p>
              <p>9:00 AM - 6:00 PM, Mon - Fri</p>
            </div>
          </div>
        </div>

        <div className={styles.connect}>
          <p>Connect with us for regular updates</p>
          <div>
            <input
              className={styles.textbox}
              type="email"
              placeholder="Email Address"
              aria-label="Email Address"
            />
            <button className={styles.buttonStyle}>Subscribe</button>
          </div>
        </div>
      </div>

      <div className={styles.footerEndStyle}>
        <p className={styles.item1}>
          &copy; Copyright 2025 | All Rights Reserved
        </p>
        <div className={styles.terms}>
          <p>Privacy Policy</p>
          <p>Terms and Conditions</p>
          <p>Cookies Settings</p>
        </div>
      </div>
    </footer>
  );
};

export default FooterPage;