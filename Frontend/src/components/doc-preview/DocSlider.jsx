import React from 'react';
import styles from './DocSlider.module.css';
import docImage from '../../assets/DocImage.png';

const doctors = [
  { id: 1, name: 'Utkarsh Verma', image: docImage },
  { id: 2, name: 'Aman Raj', image: docImage },
  { id: 3, name: 'Harsha', image: docImage },
  { id: 4, name: 'Adnan Memon', image: docImage },
  { id: 5, name: 'Arjun', image: docImage },
  { id: 6, name: 'Priya Sharma', image: docImage },
  { id: 7, name: 'Ravi Kumar', image: docImage },
  { id: 8, name: 'Sneha Patel', image: docImage }
];

const DocSlider = () => {
  return (
    <section className={styles.sliderContainer}>
      {doctors.map((doctor) => (
        <div key={doctor.id} className={styles.docCard}>
          <img src={doctor.image} alt={`Dr. ${doctor.name}`} />
          <h3>Dr. {doctor.name}</h3>
        </div>
      ))}
    </section>
  );
};

export default DocSlider;