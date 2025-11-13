import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Hero from '../../components/Hero';
import ServiceOffered from '../../components/service-offered/ServiceOffered';
import DocPreview from '../../components/doc-preview/DocPreview';
import GetInTouch from '../../components/getintouch/GetInTouch';
import About from '../../components/about/About';
import FooterPage from '../../components/footer/FooterPage';
import styles from './PatientsHome.module.css';
import PatientNavbar from '../../components/navbars/PatientNavbar';
import { useAuth } from '../../context/AuthContext';

const PatientsHome = () => {
  const navigate = useNavigate();
  const { role, userData } = useAuth();
  const [patientData, setPatientData] = useState(null);

  useEffect(() => {
    if (!userData?.userId || role !== 'PATIENT') {
      navigate('/login-patient');
      return;
    }

    setPatientData(userData);
  }, [role, userData, navigate]);

  if (!patientData) {
    return (
      <div className={styles.loadingContainer}>
        <p className={styles.loadingText}>Loading your dashboard...</p>
      </div>
    );
  }

  return (
    <div className={styles.homepage}>
      <PatientNavbar patientData={patientData} />
      <Hero />
      <ServiceOffered />
      <DocPreview />
      <About />
      <GetInTouch />
      <FooterPage />
    </div>
  );
};

export default PatientsHome;