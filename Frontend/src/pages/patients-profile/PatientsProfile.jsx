import React, { useEffect, useState } from 'react';
import styles from './PatientsProfile.module.css';
import FooterPage from '../../components/footer/FooterPage';
import patimage from '../../assets/patimage.webp';
import PatientNavbar from '../../components/navbars/PatientNavbar';
import { useNavigate } from 'react-router-dom';
import { patientService } from '../../Services/patientService';
import { medicalHistoryService } from "../../Services/medicalHistoryService";

const bloodGroups = [
  'A_POS', 'A_NEG', 'B_POS', 'B_NEG', 'AB_POS', 'AB_NEG', 'O_POS', 'O_NEG'
];

const bloodGroupLabels = {
  A_POS: 'A+',
  A_NEG: 'A−',
  B_POS: 'B+',
  B_NEG: 'B−',
  AB_POS: 'AB+',
  AB_NEG: 'AB−',
  O_POS: 'O+',
  O_NEG: 'O−',
};

const PatientProfile = () => {
  const [patientData, setPatientData] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [loading, setLoading] = useState(true);
  const [fieldErrors, setFieldErrors] = useState({});
  const navigate = useNavigate();
  const [medicalHistory, setMedicalHistory] = useState([]);
  const [loadingHistory, setLoadingHistory] = useState(true);

  useEffect(() => {
  const fetchHistory = async () => {
    try {
      const history = await medicalHistoryService.getFullMedicalHistory();
      setMedicalHistory(history || []);
    } catch (err) {
      console.error("Failed to load medical history:", err);
    } finally {
      setLoadingHistory(false);
    }
  };

    fetchHistory();
  }, []);

  useEffect(() => {
    const userId = sessionStorage.getItem('userId');
    const role = sessionStorage.getItem('role');

    if (!userId || role !== 'PATIENT') {
      setLoading(false);
      return;
    }

    const fetchData = async () => {
      try {
        const profile = await patientService.getPatientProfileByUserId(userId);
        setPatientData(profile);
      } catch (err) {
        console.error('Error loading patient profile:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const validateProfile = () => {
    const errors = {};
    const { phoneNumber, emergencyContact, dateOfBirth } = patientData;

    if (!/^[6-9]\d{9}$/.test(phoneNumber)) {
      errors.phoneNumber = 'Phone must start with 6-9 and be 10 digits';
    }

    if (!/^[6-9]\d{9}$/.test(emergencyContact)) {
      errors.emergencyContact = 'Emergency contact must start with 6-9 and be 10 digits';
    }

    if (new Date(dateOfBirth) >= new Date()) {
      errors.dateOfBirth = 'Date of birth must be in the past';
    }

    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setPatientData((prev) => ({ ...prev, [name]: value }));
    setFieldErrors((prev) => ({ ...prev, [name]: '' }));
  };

  const handleSaveProfile = async () => {
    if (!validateProfile()) return;

    try {
      await patientService.patchPatientProfile(patientData);
      alert('Profile updated successfully!');
      setIsEditing(false);
    } catch (err) {
      alert(err.message || 'Update failed. Please try again.');
    }
  };

  const formatDateTime = (dateStr, timeStr) => {
    const date = new Date(`${dateStr}T${timeStr}`);
    return new Intl.DateTimeFormat("en-IN", {
      weekday: "short",
      day: "numeric",
      month: "short",
      year: "numeric",
      hour: "numeric",
      minute: "numeric",
      hour12: true
    }).format(date);
  };

  const formatBloodGroup = (code) => {
    const map = {
      A_POS: 'A+',
      A_NEG: 'A−',
      B_POS: 'B+',
      B_NEG: 'B−',
      AB_POS: 'AB+',
      AB_NEG: 'AB−',
      O_POS: 'O+',
      O_NEG: 'O−',
    };
    return map[code] || 'Not set';
  };

  const handleDeactivate = async () => {
    const confirm = window.confirm('Are you sure you want to deactivate your account?');
    if (!confirm) return;

    try {
      await patientService.deactivatePatient(patientData.patientId);
      alert('Account deactivated. Please register again to reactivate.');
      sessionStorage.clear();
      navigate('/choose-login');
    } catch (err) {
      alert(err.message || 'Deactivation failed.');
    }
  };

  if (loading) return <div className={styles.loading}>Loading profile...</div>;
  if (!patientData) return <div className={styles.loading}>Patient profile not found.</div>;

  return (
    <div>
      <PatientNavbar patientData={patientData} />

      <div className={styles.container}>
        {/* 🔹 Header */}
        <div className={styles.header}>
          <h2>Patient Profile</h2>
          <h3>Manage your personal details and emergency information</h3>
        </div>

        {/* 🔹 Profile Header */}
        <div className={styles.profileHeader}>
          <img src={patimage} alt="Patient" />
          <div>
            <h3>{patientData.name}</h3>
            <h4>Blood Group : {formatBloodGroup(patientData.bloodGroup)}</h4>
          </div>
        </div>

        {/* 🔹 Personal Details */}
        <ProfileSection title="Personal Details">
          <div className={styles.grid}>
            <div>
              <label>Name</label>
              <input type="text" value={patientData.name} disabled />
            </div>
            <div>
              <label>Gender</label>
              <input type="text" value={patientData.gender} disabled />
            </div>
            <div>
              <label>Email</label>
              <input type="email" value={patientData.email} disabled />
            </div>
            <div>
              <label>Phone</label>
              <input
                name="phoneNumber"
                value={patientData.phoneNumber}
                onChange={handleChange}
                disabled={!isEditing}
              />
              {fieldErrors.phoneNumber && <p className={styles.error}>{fieldErrors.phoneNumber}</p>}
            </div>
            <div>
              <label>Date of Birth</label>
              <input
                name="dateOfBirth"
                type="date"
                value={patientData.dateOfBirth}
                onChange={handleChange}
                disabled={!isEditing}
              />
              {fieldErrors.dateOfBirth && <p className={styles.error}>{fieldErrors.dateOfBirth}</p>}
            </div>
            <div>
              <label>Address</label>
              <input
                name="address"
                value={patientData.address || ''}
                onChange={handleChange}
                disabled={!isEditing}
              />
            </div>
          </div>
        </ProfileSection>

        {/* 🔹 Emergency Details */}
        <ProfileSection title="Emergency Details">
          <div className={styles.grid}>
            <div>
              <label>Blood Group</label>
              <select
                name="bloodGroup"
                value={patientData.bloodGroup || ''}
                onChange={handleChange}
                disabled={!isEditing}
              >
                <option value="">Select</option>
                {bloodGroups.map((group) => (
                  <option key={group} value={group}>
                    {bloodGroupLabels[group] || group}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label>Emergency Contact</label>
              <input
                name="emergencyContact"
                value={patientData.emergencyContact || ''}
                onChange={handleChange}
                disabled={!isEditing}
              />
              {fieldErrors.emergencyContact && <p className={styles.error}>{fieldErrors.emergencyContact}</p>}
            </div>
          </div>
        </ProfileSection>

        {/* 🔹 User Details */}
        <ProfileSection title="User Details">
          <div className={styles.grid}>
            <div>
              <label>User ID</label>
              <input type="text" value={patientData.userId} disabled />
            </div>
            <div>
              <label>Password</label>
              <input type="password" value="********" disabled />
            </div>
          </div>
        </ProfileSection>

        {/* 🔹 Action Buttons */}
        <div className={styles.actions}>
          <button onClick={handleSaveProfile} disabled={!isEditing}>Save</button>
          <button onClick={() => setIsEditing(true)}>Edit</button>
          <button onClick={handleDeactivate} className={styles.deactivate}>Deactivate Account</button>
        </div>

        {/* 🔹 Medical History Section */}
        <div className={styles.section}>
          <div className={styles.medicalHistorySection}>
            <h3>Medical History</h3>

            {loadingHistory ? (
              <p className={styles.historyStatus}>Loading medical history...</p>
            ) : medicalHistory.length === 0 ? (
              <p className={styles.historyStatus}>No medical history available.</p>
            ) : (
              <ul className={styles.historyList}>
                {medicalHistory.map((entry, index) => (
                  <li key={index} className={styles.historyCard}>
                    <div className={styles.historyRow}>
                      <span className={styles.label}>Date</span>
                      <span>{formatDateTime(entry.appointmentDate, entry.appointmentTime)}</span>
                    </div>
                    <div className={styles.historyRow}>
                      <span className={styles.label}>Doctor</span>
                      <span>Dr. {entry.doctorName}</span>
                    </div>
                    <div className={styles.historyRow}>
                      <span className={styles.label}>Concern</span>
                      <span>{entry.concern}</span>
                    </div>
                    <div className={styles.historyRow}>
                      <span className={styles.label}>Medications</span>
                      <span>{entry.medications}</span>
                    </div>
                    <div className={styles.historyRow}>
                      <span className={styles.label}>Feedback</span>
                      <span>{entry.feedback}</span>
                    </div>
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
      </div>
      <FooterPage />
    </div>
  );
};

// 🔹 Reusable section wrapper
const ProfileSection = ({ title, children }) => (
  <div className={styles.section}>
    <h3>{title}</h3>
    <div className={styles.grid}>{children}</div>
  </div>
);

// 🔹 Reusable input field
const ProfileField = ({ label, name, value, onChange, disabled, type = "text", error }) => (
  <>
    <label>{label}</label>
    <input type={type} name={name} value={value} onChange={onChange} disabled={disabled} />
    {error && <p className={styles.error}>{error}</p>}
  </>
);

export default PatientProfile;