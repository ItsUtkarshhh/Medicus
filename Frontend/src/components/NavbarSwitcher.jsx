import React from 'react';
import { useAuth } from '../context/AuthContext';
import DefaultNavbar from './navbars/DefaultNavbar';
import DoctorNavbar from './navbars/DoctorNavbar';
import PatientNavbar from './navbars/PatientNavbar';

const NavbarSwitcher = ({ doctorData, patientData }) => {
  const { role } = useAuth();

  if (!role || role === 'DEFAULT') {
    return <DefaultNavbar />;
  }

  console.log('NavbarSwitcher - doctorData:', doctorData);
  console.log('NavbarSwitcher - patientData:', patientData);

  switch (role) {
    case 'DOCTOR':
      return <DoctorNavbar doctorData={doctorData} />;
    case 'PATIENT':
      return <PatientNavbar patientData={patientData} />;
    default:
      console.warn(`Unknown role: ${role}`);
      return <DefaultNavbar />;
  }
};

export default NavbarSwitcher;