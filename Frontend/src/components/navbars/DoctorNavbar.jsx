import React, { useState, useEffect, useRef } from 'react';
import styles from './DoctorNavbar.module.css';
import DocPatient from '../../assets/doctor1.avif';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

function DoctorNavbar({ doctorData }) {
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

  const doctorName = doctorData?.name?.trim() || 'Not set';
  const doctorSpeciality = doctorData?.speciality?.trim() || 'Not set';

  return (
    <header className={styles.navContainer}>
      <Link to="/doctor-dashboard" className={styles.navLeft} aria-label="Go to dashboard">
        Medicus
      </Link>

      <ul className={styles.navCenter}>
        <li>
          <Link to="/doctor-dashboard" className={styles.navLink} aria-label="Dashboard">
            Dashboard
          </Link>
        </li>
      </ul>

      <div className={styles.navRight} ref={dropdownRef}>
        <button
          className={styles.profileTrigger}
          onClick={() => setShowDropdown(prev => !prev)}
          aria-label="Open profile menu"
        >
          {doctorData ? (
            <>
              <img src={DocPatient} alt="Doctor avatar" />
              <div className={styles.profileDetails}>
                <p>Dr. {doctorName}</p>
                <p>{doctorSpeciality}</p>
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
            <Link to="/doctor-profile" className={styles.dropdownItem}>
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

export default DoctorNavbar;