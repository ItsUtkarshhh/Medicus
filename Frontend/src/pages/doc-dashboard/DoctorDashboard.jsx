import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from './DoctorDashboard.module.css';
import NavbarSwitcher from '../../components/NavbarSwitcher';
import FooterPage from '../../components/footer/FooterPage';
import { doctorService } from '../../Services/doctorService';
import { doctorAppointmentService } from '../../Services/doctorAppointmentService';
import { appointmentService } from "../../Services/appointmentService";

const DoctorDashboard = () => {
  const navigate = useNavigate();

  const [doctorData, setDoctorData] = useState(null);
  const [stats, setStats] = useState(null);
  const [appointments, setAppointments] = useState([]);
  const [selectedAppointmentId, setSelectedAppointmentId] = useState(null);
  const [appointmentDetails, setAppointmentDetails] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [activeTab, setActiveTab] = useState("UPCOMING");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const userId = sessionStorage.getItem('userId');
    const role = sessionStorage.getItem('role');

    if (!userId || role !== 'DOCTOR') {
      setError('Unauthorized access. Please log in as a doctor.');
      setLoading(false);
      return;
    }

    const fetchDashboard = async () => {
      try {
        const profile = await doctorService.getDoctorProfileByUserId(userId);
        setDoctorData(profile);

        const doctorId = profile?.doctorId;
        if (!doctorId) throw new Error("Doctor profile not found for this user.");

        const dashboardStats = await doctorAppointmentService.getDashboardStats(doctorId);
        setStats(dashboardStats);
      } catch (err) {
        console.error('Dashboard fetch failed:', err);
        setError(err.message || 'Failed to load dashboard. Please try again later.');
      } finally {
        setLoading(false);
      }
    };

    fetchDashboard();
  }, []);

  useEffect(() => {
    const fetchAppointments = async () => {
      try {
        const doctorId = doctorData?.doctorId;
        if (!doctorId) return;

        let data = [];
        if (activeTab === "UPCOMING") {
          data = await doctorAppointmentService.getUpcomingAppointments(doctorId);
        } else if (activeTab === "COMPLETED") {
          data = await doctorAppointmentService.getCompletedAppointments(doctorId);
        } else if (activeTab === "CANCELLED") {
          data = await doctorAppointmentService.getCancelledAppointments(doctorId);
        }

        setAppointments(data);
      } catch (err) {
        console.error("Failed to fetch appointments:", err);
      }
    };

    fetchAppointments();
  }, [activeTab, doctorData]);

  useEffect(() => {
    const fetchDetails = async () => {
      if (!selectedAppointmentId) return;
      try {
        const details = await doctorAppointmentService.getAppointmentDetails(selectedAppointmentId);
        setAppointmentDetails(details);
      } catch (err) {
        console.error("Failed to fetch appointment details:", err);
      }
    };

    if (showModal) fetchDetails();
  }, [selectedAppointmentId, showModal]);

  const refreshAppointments = async () => {
    try {
      const doctorId = doctorData?.doctorId;
      if (!doctorId) return;

      let data = [];
      if (activeTab === "UPCOMING") {
        data = await doctorAppointmentService.getUpcomingAppointments(doctorId);
      } else if (activeTab === "COMPLETED") {
        data = await doctorAppointmentService.getCompletedAppointments(doctorId);
      } else if (activeTab === "CANCELLED") {
        data = await doctorAppointmentService.getCancelledAppointments(doctorId);
      }

      setAppointments(data);
    } catch (err) {
      console.error("Failed to refresh appointments:", err);
    }
  };

  const handleCancel = async (appointmentId) => {
    const confirm = window.confirm("Are you sure you want to cancel this appointment?");
    if (!confirm) return;

    try {
      await appointmentService.cancelAppointment(appointmentId);
      alert("Appointment cancelled successfully.");
      setShowModal(false);
      refreshAppointments();
    } catch (error) {
      console.error("Cancellation failed:", error);
      alert("Failed to cancel appointment.");
    }
  };

  const getCountForStatus = (status) => {
    if (status === "UPCOMING") return stats?.upcomingAppointmentsCount || 0;
    if (status === "COMPLETED") return stats?.completedAppointmentCount || 0;
    if (status === "CANCELLED") return stats?.cancelledAppointmentCount || 0;
    return 0;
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


  if (loading) {
    return <div className={styles.loadingContainer}><p>Loading your dashboard...</p></div>;
  }

  if (error) {
    return <div className={styles.loadingContainer}><p>{error}</p></div>;
  }

  return (
    <div>
      <NavbarSwitcher doctorData={doctorData} />

      <div className={styles.dashboardContainer}>
        <div className={styles.greetings}>
          <div>
            <h2>Hello, Dr. {stats?.doctorName || doctorData?.name || 'Doctor'}</h2>
            <p><strong>{doctorData?.speciality?.trim() || 'Not set'}</strong></p>
          </div>
          <p className="upcoming-apts">You have <strong>{stats?.upcomingAppointmentsCount || 0}</strong> upcoming appointments.</p>
        </div>

        <div className={styles.appointmentTabs}>
          {["UPCOMING", "COMPLETED", "CANCELLED"].map(status => (
            <div
              key={status}
              className={`${styles.tabItem} ${activeTab === status ? styles.activeTab : ""}`}
              onClick={() => setActiveTab(status)}
            >
              <p>{status.charAt(0) + status.slice(1).toLowerCase()}</p>
              <span>{getCountForStatus(status)}</span>
            </div>
          ))}
        </div>

        <div className={styles.cardContainer}>
          {appointments.length === 0 ? (
            <p className={styles.defaultAppointments}>No {activeTab.toLowerCase()} appointments.</p>
          ) : (
            appointments.map(app => (
              <div
                key={app.appointmentId}
                className={styles.appointmentCard}
                onClick={() => {
                  setSelectedAppointmentId(app.appointmentId);
                  setShowModal(true);
                }}
              >
                <h3>{app.patientName}</h3>
                <p>{formatDateTime(app.appointmentDate, app.appointmentTime)}</p>
                <p>Type : {app.type}</p>
                <p>{app.status}</p>
              </div>
            ))
          )}
        </div>
      </div>

      {showModal && appointmentDetails && (
        <div className={styles.modalOverlay} onClick={() => setShowModal(false)}>
          <div className={styles.modalContent}>
            <h2 className={styles.modalTitle}>Appointment Details</h2>

            <div className={styles.gridBlock}>
              <div className={styles.detailField}><label>Patient:</label><span>{appointmentDetails.patientName}</span></div>
              <div className={styles.detailField}><label>Date:</label><span>{appointmentDetails.appointmentDate}</span></div>
              <div className={styles.detailField}><label>Time:</label><span>{appointmentDetails.appointmentTime}</span></div>
              <div className={styles.detailField}><label>Status:</label><span>{appointmentDetails.status}</span></div>
              <div className={styles.detailField}><label>Type:</label><span>{appointmentDetails.type}</span></div>
              <div className={styles.detailField}><label>Concern:</label><span>{appointmentDetails.concern}</span></div>
            </div>

            <div className={styles.notesBlock}>
              <div className={styles.detailField}><label>Medications:</label><span>{appointmentDetails.medications?.trim() || "No medications prescribed."}</span></div>
              <div className={styles.detailField}><label>Feedback:</label><span>{appointmentDetails.feedback?.trim() || "No feedback provided."}</span></div>
            </div>

            <div className={styles.modalActions}>
              <button onClick={() => setShowModal(false)}>Close</button>

              {(appointmentDetails.status === "SCHEDULED" || appointmentDetails.status === "RESCHEDULED") && (
                <button onClick={() => handleCancel(appointmentDetails.appointmentId)} className={styles.cancelBtn}>
                  Cancel Appointment
                </button>
              )}

              {(appointmentDetails.status === "SCHEDULED" || appointmentDetails.status === "RESCHEDULED") && (
                <button
                  className={styles.handleButton}
                  onClick={() => {
                    sessionStorage.setItem("doctorHandleAppointmentId", appointmentDetails.appointmentId);
                    navigate("/doctor-handle-appointment");
                  }}
                >
                  Handle Appointment
                </button>
              )}
            </div>
          </div>

        </div>
      )}

      <FooterPage />
    </div>
  );
};

export default DoctorDashboard;