import docimage1 from '../../assets/doctor1.avif';
import patientimage1 from '../../assets/patient1.jpg';
import patientimage2 from '../../assets/patient2.webp';
import patientimage3 from '../../assets/patient3.webp';
import TestimonialCard from './TestimonialCard';
import styles from './About.module.css';

const testimonials = [
  {
    name: 'Dr. Kristin Palmer',
    comment: 'I used to wait hours just to get a slot...',
    date: 'Sept 1, 2025',
    image: docimage1
  },
  {
    name: 'Ms. Aisha Mehra',
    comment: 'The doctors are incredibly professional...',
    date: 'Oct 12, 2025',
    image: patientimage1
  },
  {
    name: 'Mr. Rohan Desai',
    comment: 'As a physician myself, I’m impressed...',
    date: 'Aug 28, 2025',
    image: patientimage2
  },
  {
    name: 'Mrs. Neha Kapoor',
    comment: 'I’ve never felt more in control...',
    date: 'July 15, 2025',
    image: patientimage3
  }
];


const About = () => {
  return (
    <section id="about" className={styles.aboutContainer}>
      <div className={styles.testimonialCard}>
        <div className={styles.testimonialHeader}>
          <h2>
            <span>Our reputation isn't built on ads.</span> It's built on trust
          </h2>
          <p>
            Trusted by 60,000+ users | <span>★★★★★</span> 4.9/5
          </p>
        </div>

        <div className={styles.cards}>
          {testimonials.map((t, index) => (
            <TestimonialCard
              key={index}
              name={t.name}
              comment={t.comment}
              date={t.date}
              image={t.image}
            />
          ))}
        </div>
      </div>
    </section>
  );
};

export default About;