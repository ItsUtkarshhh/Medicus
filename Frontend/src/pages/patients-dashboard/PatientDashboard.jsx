import React, { useEffect, useState } from 'react';
import styles from './PatientDashboard.module.css';
import FooterPage from '../../components/footer/FooterPage';
import PatientNavbar from '../../components/navbars/PatientNavbar';
import { patientService } from '../../Services/patientService';
import { patientAppointmentService } from '../../Services/patientAppointmentService';
import { useNavigate } from 'react-router-dom';
import { appointmentService } from "../../Services/appointmentService";

const PatientDashboard = () => {
  const [activeTab, setActiveTab] = useState("UPCOMING");
  const [appointments, setAppointments] = useState([]);
  const [selectedAppointmentId, setSelectedAppointmentId] = useState(null);
  const [appointmentDetails, setAppointmentDetails] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [patientData, setPatientData] = useState(null);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const navigate = useNavigate();


  useEffect(() => {
    const userId = sessionStorage.getItem('userId');
    const role = sessionStorage.getItem('role');

    if (!userId || role !== 'PATIENT') {
      setError('Unauthorized access. Please log in as a patient.');
      setLoading(false);
      return;
    }

    const fetchDashboard = async () => {
      try {
        const profile = await patientService.getPatientProfileByUserId(userId);
        setPatientData(profile);

        const patientId = profile?.patientId;
        if (!patientId) throw new Error("Patient profile not found for this user.");

        const dashboardStats = await patientAppointmentService.getDashboardStats(patientId);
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

  const getCountForStatus = (status) => {
    if (status === "UPCOMING") return stats?.upcomingAppointmentsCount || 0;
    if (status === "COMPLETED") return stats?.completedAppointmentCount || 0;
    if (status === "CANCELLED") return stats?.cancelledAppointmentCount || 0;
    return 0;
  };

  useEffect(() => {
    const fetchAppointments = async () => {
      try {
        const patientId = patientData?.patientId;
        if (!patientId) return;

        let data = [];
        if (activeTab === "UPCOMING") {
          data = await patientAppointmentService.getUpcomingAppointments(patientId);
        } else if (activeTab === "COMPLETED") {
          data = await patientAppointmentService.getCompletedAppointments(patientId);
        } else if (activeTab === "CANCELLED") {
          data = await patientAppointmentService.getCancelledAppointments(patientId);
        }

        setAppointments(data);
      } catch (err) {
        console.error("Failed to fetch appointments:", err);
      }
    };

    fetchAppointments();
  }, [activeTab, patientData]);

  useEffect(() => {
    const fetchDetails = async () => {
      if (!selectedAppointmentId) return;
      try {
        const details = await patientAppointmentService.getAppointmentDetails(selectedAppointmentId);
        setAppointmentDetails(details);
      } catch (err) {
        console.error("Failed to fetch appointment details:", err);
      }
    };

    if (showModal) fetchDetails();
  }, [selectedAppointmentId, showModal]);

  const refreshAppointments = async () => {
    try {
      const patientId = patientData?.patientId;
      if (!patientId) return;

      let data = [];
      if (activeTab === "UPCOMING") {
        data = await patientAppointmentService.getUpcomingAppointments(patientId);
      } else if (activeTab === "COMPLETED") {
        data = await patientAppointmentService.getCompletedAppointments(patientId);
      } else if (activeTab === "CANCELLED") {
        data = await patientAppointmentService.getCancelledAppointments(patientId);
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
      <PatientNavbar patientData={patientData} />

      <div className={styles.dashboardContainer}>
        <div className={styles.greetings}>
          <h2>Hello, {patientData?.name || 'Patient'}</h2>
          <p>You have <strong>{stats?.upcomingAppointmentsCount || 0}</strong> upcoming appointments.</p>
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
            <p>No {activeTab.toLowerCase()} appointments.</p>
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
                <h3>{app.doctorName}</h3>
                <p>{app.doctorSpecialization}</p>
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
          <div className={styles.modalContent} onClick={(e) => e.stopPropagation()}>
            <h2 className={styles.modalTitle}>Appointment Details</h2>

            <div className={styles.gridBlock}>
              <div className={styles.detailField}><label>Doctor:</label><span>{appointmentDetails.doctorName}</span></div>
              <div className={styles.detailField}><label>Specialization:</label><span>{appointmentDetails.doctorSpecialization}</span></div>
              <div className={styles.detailField}><label>Date:</label><span>{appointmentDetails.appointmentDate}</span></div>
              <div className={styles.detailField}><label>Time:</label><span>{appointmentDetails.appointmentTime}</span></div>
              <div className={styles.detailField}><label>Status:</label><span>{appointmentDetails.status}</span></div>
              <div className={styles.detailField}><label>Type:</label><span>{appointmentDetails.type}</span></div>
              <div className={styles.detailField}><label>Payment:</label><span>{appointmentDetails.paymentMethod}</span></div>
              <div className={styles.detailField}><label>Concern:</label><span>{appointmentDetails.concern}</span></div>
              <div className={styles.detailField}><label>Allergies:</label><span>{appointmentDetails.allergies?.trim() || "None reported."}</span></div>
            </div>

            <div className={styles.notesBlock}>
              <div className={styles.detailField}><label>Medications:</label><span>{appointmentDetails.medications?.trim() || "No medications prescribed."}</span></div>
              <div className={styles.detailField}><label>Feedback:</label><span>{appointmentDetails.feedback?.trim() || "No feedback provided."}</span></div>
            </div>

            <div className={styles.modalActions}>
              <button onClick={() => setShowModal(false)}>Close</button>

              {(appointmentDetails.status === "SCHEDULED" || appointmentDetails.status === "RESCHEDULED") && (
                <button
                  onClick={() => handleCancel(appointmentDetails.appointmentId)}
                  className={styles.cancelBtn}
                >
                  Cancel Appointment
                </button>
              )}

              {(appointmentDetails.status === "SCHEDULED" || appointmentDetails.status === "RESCHEDULED") && (
                <button
                  className={styles.rescheduleButton}
                  onClick={() => {
                    sessionStorage.setItem("rescheduleAppointmentId", appointmentDetails.appointmentId);
                    navigate("/patient-handle-appointment");
                  }}
                >
                  Reschedule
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

const StatCard = ({ label, count }) => (
  <div className={styles.statCard}>
    <h4>{count}</h4>
    <p>{label}</p>
  </div>
);

export default PatientDashboard;