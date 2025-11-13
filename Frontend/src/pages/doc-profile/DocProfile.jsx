import React, { useEffect, useState } from 'react';
import styles from './DocProfile.module.css';
import FooterPage from '../../components/footer/FooterPage';
import docimage from '../../assets/docimage.png';
import DoctorNavbar from '../../components/navbars/DoctorNavbar';
import Calendar from 'react-calendar';
import 'react-calendar/dist/Calendar.css';
import { useNavigate } from 'react-router-dom';
import { doctorService } from '../../Services/doctorService';
import { doctorScheduleService } from '../../Services/doctorScheduleService';

const languageOptions = [
  'English', 'Hindi', 'Tamil', 'Telugu', 'Kannada', 'Malayalam', 'French', 'German', 'Russian'
];

const DoctorProfile = () => {
  const [doctorData, setDoctorData] = useState(null);
  const [leaveDates, setLeaveDates] = useState([]);
  const [isEditing, setIsEditing] = useState(false);
  const [savingLeave, setSavingLeave] = useState(false);
  const [loading, setLoading] = useState(true);
  const [fieldErrors, setFieldErrors] = useState({});
  const navigate = useNavigate();

  useEffect(() => {
    const userId = sessionStorage.getItem('userId');
    const role = sessionStorage.getItem('role');

    if (!userId || role !== 'DOCTOR') {
      setLoading(false);
      return;
    }

    const fetchData = async () => {
      try {
        const profile = await doctorService.getDoctorProfileByUserId(userId);
        setDoctorData(profile);

        const schedule = await doctorScheduleService.getLeaveDates(profile.doctorId);
        setLeaveDates(schedule || []);
      } catch (err) {
        console.error('Error loading doctor profile:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const validateProfile = () => {
    const errors = {};
    const { phoneNumber, consultationFees, yearsOfExperience } = doctorData;

    if (!/^[6-9]\d{9}$/.test(phoneNumber)) {
      errors.phoneNumber = 'Phone must start with 6-9 and be 10 digits';
    }

    if (consultationFees <= 0) {
      errors.consultationFees = 'Fees must be positive';
    }

    if (yearsOfExperience < 0) {
      errors.yearsOfExperience = 'Experience must be non-negative';
    }

    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setDoctorData((prev) => ({ ...prev, [name]: value }));
    setFieldErrors((prev) => ({ ...prev, [name]: '' }));
  };

  const handleLanguageChange = (e) => {
    setDoctorData((prev) => ({ ...prev, language: e.target.value }));
  };

  const handleSaveProfile = async () => {
    if (!validateProfile()) return;

    try {
      await doctorService.patchDoctorProfile(doctorData);
      alert('Profile updated successfully!');
      setIsEditing(false);
    } catch (err) {
      alert(err.message || 'Update failed. Please try again.');
    }
  };

  const toggleLeaveDate = (date) => {
    const formatted = date.toISOString().split('T')[0];
    setLeaveDates((prev) =>
      prev.includes(formatted) ? prev.filter((d) => d !== formatted) : [...prev, formatted]
    );
  };

  const handleSaveLeaveDates = async () => {
    setSavingLeave(true);
    try {
      await doctorScheduleService.saveLeaveDates(doctorData.doctorId, leaveDates);
      alert('Leave dates updated successfully!');
    } catch (err) {
      alert(err.message || 'Failed to update leave dates.');
    } finally {
      setSavingLeave(false);
    }
  };

  const handleDeactivate = async () => {
    const confirm = window.confirm('Are you sure you want to deactivate your account?');
    if (!confirm) return;

    try {
      await doctorService.deactivateDoctor(doctorData.doctorId);
      alert('Account deactivated. Please register again to reactivate.');
      sessionStorage.clear();
      navigate('/choose-login');
    } catch (err) {
      alert(err.message || 'Deactivation failed.');
    }
  };

  if (loading) return <div className={styles.loading}>Loading profile...</div>;
  if (!doctorData) return <div className={styles.loading}>Doctor profile not found.</div>;

  return (
    <div>
      <DoctorNavbar doctorData={doctorData} />

      <div className={styles.container}>
        <div className={styles.header}>
          <h2>Doctor Profile</h2>
          <h3>Manage your personal and professional details</h3>
        </div>

        <div className={styles.profileHeader}>
          <img src={docimage} alt="Doctor" />
          <div>
            <h3>Dr. {doctorData.name}</h3>
            <h4>{doctorData.speciality || 'Not set'}</h4>
          </div>
        </div>

        <ProfileSection title="Personal Details">
          <div className={styles.grid}>
            <div>
              <label>Name</label>
              <input type="text" value={doctorData.name} disabled />
            </div>

            <div>
              <label>Gender</label>
              <input type="text" value={doctorData.gender} disabled />
            </div>

            <div>
              <label>Email</label>
              <input type="email" value={doctorData.email} disabled />
            </div>

            <div>
              <label>Phone</label>
              <input
                name="phoneNumber"
                value={doctorData.phoneNumber}
                onChange={handleChange}
                disabled={!isEditing}
              />
              {fieldErrors.phoneNumber && <p className={styles.error}>{fieldErrors.phoneNumber}</p>}
            </div>

            <div>
              <label>Language</label>
              <select value={doctorData.language} onChange={handleLanguageChange} disabled={!isEditing}>
                <option value="">Select</option>
                {languageOptions.map((lang) => (
                  <option key={lang} value={lang}>{lang}</option>
                ))}
              </select>
            </div>
          </div>
        </ProfileSection>

        <ProfileSection title="Professional Details">
          <div className={styles.grid}>
            <div>
              <label>Speciality</label>
              <input
                name="speciality"
                value={doctorData.speciality}
                onChange={handleChange}
                disabled={!isEditing}
              />
            </div>

            <div>
              <label>Experience</label>
              <input
                name="yearsOfExperience"
                type="number"
                value={doctorData.yearsOfExperience}
                onChange={handleChange}
                disabled={!isEditing}
              />
              {fieldErrors.yearsOfExperience && <p className={styles.error}>{fieldErrors.yearsOfExperience}</p>}
            </div>
            
            <div>
              <label>Fees</label>
              <input
                name="consultationFees"
                type="number"
                value={doctorData.consultationFees}
                onChange={handleChange}
                disabled={!isEditing}
              />
              {fieldErrors.consultationFees && <p className={styles.error}>{fieldErrors.consultationFees}</p>}
            </div>

            <div>
              <label>Clinic Address</label>
              <input
                name="clinicAddress"
                value={doctorData.clinicAddress}
                onChange={handleChange}
                disabled={!isEditing}
              />
            </div>
          </div>
        </ProfileSection>

        <ProfileSection title="User Details">
          <div className={styles.grid}>
            <div>
              <label>User ID</label>
              <input type="text" value={doctorData.userId} disabled />
            </div>

            <div>
              <label>Password</label>
              <input type="password" value="********" disabled />
            </div>
          </div>
        </ProfileSection>

        <div className={styles.actions}>
          <button onClick={handleSaveProfile} disabled={!isEditing}>Save</button>
          <button onClick={() => setIsEditing(true)}>Edit</button>
          <button onClick={handleDeactivate} className={styles.deactivate}>Deactivate Account</button>
        </div>

        <div className={styles.scheduleSection}>
  <div className={styles.scheduleHeader}>
    <h3>Manage Schedule</h3>
    <p>Select dates to mark your availability or leaves.</p>
  </div>

  <div className={styles.calendarWrapper}>
    <Calendar
      onClickDay={toggleLeaveDate}
      tileClassName={({ date }) => {
        const formatted = date.toISOString().split('T')[0];
        return leaveDates.includes(formatted) ? styles.leaveMarked : null;
      }}
    />
  </div>

  <div className={styles.leaveSummary}>
    <label>Marked Leaves :</label>
    <div className={styles.leaveTags}>
      {leaveDates.length > 0 ? (
        leaveDates.map(date => (
          <span key={date} className={styles.leaveTag}>{date}</span>
        ))
      ) : (
        <span className={styles.leaveTag}>None</span>
      )}
    </div>
  </div>

  <div className={styles.saveWrapper}>
    <button
      className={styles.saveBtn}
      onClick={handleSaveLeaveDates}
      disabled={savingLeave}
    >
      {savingLeave ? 'Saving...' : 'Save Leave Dates'}
    </button>
  </div>
</div>

      </div>

      <FooterPage />
    </div>

  );
};

const ProfileSection = ({ title, children }) => (
  <div className={styles.section}>
    <h3>{title}</h3>
    <div className={styles.grid}>{children}</div>
  </div>
);

export default DoctorProfile;