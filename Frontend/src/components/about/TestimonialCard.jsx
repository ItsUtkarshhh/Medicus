import React from 'react';
import styles from './TestimonialCard.module.css';
import docimage from '../../assets/docimage.png';

const TestimonialCard = ({
  name = 'Mr. Kristin Palmer',
  comment = 'I used to wait hours just to get a slot. Now I book in seconds and get reminders before every visit. It’s life changing!',
  date = 'Sept 1, 2025',
  image = docimage
}) => {
  return (
    <div className={styles.card}>
      <div className={styles.header}>
        <img src={image} alt={`Photo of ${name}`} className={styles.avatar} />
        <div className={styles.meta}>
          <h3 className={styles.name}>{name}</h3>
          <span className={styles.date}>{date}</span>
        </div>
      </div>

      <blockquote className={styles.comment}>
        “{comment}”
      </blockquote>
    </div>
  );
};

export default TestimonialCard;