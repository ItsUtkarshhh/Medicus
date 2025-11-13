import React from 'react';
import styles from './GetInTouch.module.css';
import docimage from '../../assets/docimage.png';

const GetInTouch = () => {
  const handleClick = () => {
    alert('Contact feature coming soon!');
  };

  return (
    <section className={styles.getInTouchSection}>
      <div className={styles.contentWrapper}>
        <div className={styles.ctaHeading}>
          <h1>Reach out for expert care & support today</h1>
          <p>
            Contact our dedicated team for any queries, appointments, or guidance.
            Your health and wellbeing is our highest priority.
          </p>
          <button className={styles.buttonStyle} onClick={handleClick}>
            GET IN TOUCH
          </button>
        </div>

        <div className={styles.imgContainer}>
          <img src={docimage} alt="Doctor illustration" />
        </div>
      </div>
    </section>
  );
};

export default GetInTouch;