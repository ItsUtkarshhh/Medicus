import React from 'react';
import ServiceCard from './ServiceCard';
import styles from './CardContainer.module.css';
import profileImages from '../../assets/health.png';

const services = [
  { title: "General Consultations", content: "Expert medical advice for all ages, focusing on prevention, diagnosis, and overall wellness." },
  { title: "Diagnostics", content: "Accurate lab tests and imaging services to detect health issues quickly and effectively." },
  { title: "Physician", content: "Personalized care for chronic and acute illnesses, promoting long-term health and recovery." },
  { title: "Dentists", content: "Comprehensive dental care, from cleaning to cosmetic treatments, ensuring healthy teeth and gums." },
  { title: "Dermatologist", content: "Specialized treatment for skin, hair, and nail conditions with advanced medical solutions." },
  { title: "Neurologist", content: "Diagnosis and treatment of brain, spine, and nerve disorders for improved neurological health." },
  { title: "Oncologist", content: "Comprehensive cancer care, including diagnosis, treatment planning, and ongoing patient support." },
  { title: "Cardiologist", content: "Heart health screenings, diagnostics, and treatments to prevent and manage cardiovascular diseases." },
  { title: "Psychiatrist", content: "Mental health evaluation, therapy, and medication management for emotional well-being." },
  { title: "Radiologist", content: "Expert interpretation of X-rays, MRIs, and CT scans for accurate medical diagnoses." },
  { title: "Immunologist", content: "Diagnosis and treatment of immune system disorders, allergies, and autoimmune diseases." },
  { title: "Orthopedics", content: "Specialized care for bone, joint, and muscle conditions, injuries, and rehabilitation." }
];

const CardContainer = () => {
  return (
    <div className={styles.cardContainer}>
      {services.map((service, index) => (
        <ServiceCard
          key={index}
          imageURL={profileImages}
          imagetext={service.title}
          cardTitle={service.title}
          cardContent={service.content}
        />
      ))}
    </div>
  );
};

export default CardContainer;