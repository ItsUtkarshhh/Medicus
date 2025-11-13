import React, { useState, useEffect, useRef } from 'react';
import styles from './PatientNavbar.module.css';
import patimage from '../../assets/patimage.webp';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

function PatientNavbar({ patientData }) {
  const navigate = useNavigate();
  const { setUserId, setRole, setUserData, setToken } = useAuth();

  const [showDropdown, setShowDropdown] = useState(false);
  const dropdownRef = useRef(null);

  useEffect(() => {
    window.scrollTo(0, 0);
  }, []);

  useEffect(() => {
    function handleClickOutside(event) {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setShowDropdown(false);
      }
    }
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const handleLogout = () => {
    sessionStorage.clear();
    if (setRole) setRole(null);
    if (setUserData) setUserData(null);
    if (setUserId) setUserId(null);
    if (setToken) setToken(null);
    navigate('/choose-login', { replace: true});
  };

  const patientName = patientData?.name?.trim() || 'Patient';
  const patientAge = patientData?.age ?? 'N/A';

  return (
    <header className={styles.navContainer}>
      <Link to="/patient-home" className={styles.navLeft} aria-label="Go to home">
        Medicus
      </Link>

      <ul className={styles.navCenter}>
        <li>
          <Link to="/patient-home" className={styles.navLink} aria-label="Home">
            Home
          </Link>
        </li>
        <li>
          <Link to="/patient-dashboard" className={styles.navLink} aria-label="Dashboard">
            Dashboard
          </Link>
        </li>
        <li>
          <Link to="/patient-doctorlist" className={styles.navLink} aria-label="Doctors">
            Doctors
          </Link>
        </li>
      </ul>

      <div className={styles.navRight} ref={dropdownRef}>
        <button
          className={styles.profileTrigger}
          onClick={() => setShowDropdown(prev => !prev)}
          aria-label="Open profile menu"
        >
          {patientData ? (
            <>
              <img src={patimage} alt="Patient avatar" />
              <div className={styles.profileDetails}>
                <p>{patientName}</p>
                <p>Age : {patientAge}</p>
              </div>
            </>
          ) : (
            <div className={styles.profileDetails}>
              <p>Loading profile...</p>
            </div>
          )}
        </button>

        {showDropdown && (
          <div className={styles.dropdownMenu}>
            <Link to="/patient-profile" className={styles.dropdownItem}>
              Visit Profile
            </Link>
            <button onClick={handleLogout} className={styles.dropdownItem}>
              Logout
            </button>
          </div>
        )}
      </div>
    </header>
  );
}

export default PatientNavbar;