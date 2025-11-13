import React, { useState, useEffect } from "react";
import axios from "axios";
import DoctorCard from "./DoctorCard";
import styles from "./PatientDocList.module.css";
import docCard from "../../assets/DocImage.png";
import PatientNavbar from "../../components/navbars/PatientNavbar";
import FooterPage from "../../components/footer/FooterPage";
import { API_BASE_URL } from "../../Services/api-config";
import { getPatientFromStorage } from "../../Services/session";

const PatientDocList = () => {
  const [search, setSearch] = useState("");
  const [specialization, setSpecialization] = useState("");
  const [doctors, setDoctors] = useState([]);
  const [loading, setLoading] = useState(true);
  const patient = getPatientFromStorage();

  useEffect(() => {
    const fetchDoctors = async () => {
      try {
        const token = sessionStorage.getItem('token');
        const response = await axios.get(`${API_BASE_URL}/patients/doctors/active`, {
          headers: {
            Authorization: `Bearer ${token}`
          }
        });
        const enrichedDoctors = response.data.map((doc) => ({
          ...doc,
          image: docCard
        }));
        setDoctors(enrichedDoctors);
      } catch (error) {
        console.error("Error fetching doctors:", error);
        if (error.response?.status === 403) {
          alert("Access denied. Please log in as a patient.");
        }
      } finally {
        setLoading(false);
      }
    };

    fetchDoctors();
  }, []);

  const filteredDoctors = doctors.filter(
    (doctor) =>
      doctor.name.toLowerCase().includes(search.toLowerCase()) &&
      (specialization === "" || doctor.speciality === specialization)
  );

  return (
    <>
      <PatientNavbar patientData={patient} />
      <div className={styles.doctorsContainer}>
        <h1 className={styles.title}>
          <span>Book an Appointment</span>, from our <span>renowned Specialists</span>, in just one click
        </h1>

        <div className={styles.controls}>
          <div className={styles.searchWrapper}>
            <input
              type="text"
              placeholder="Enter Doctor's Name"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <button className={styles.searchBtn}>
              <span className={styles.searchIcon}>
                <i className="fa fa-search" aria-hidden="true"></i>
              </span>
            </button>
          </div>

          <div className={styles.dropdownWrapper}>
            <label>Sort with specialization :</label>
            <select
              value={specialization}
              onChange={(e) => setSpecialization(e.target.value)}
            >
              <option value="">Select</option>
              <option value="Dentist">Dentist</option>
              <option value="Cardiologist">Cardiologist</option>
              <option value="Neurologist">Neurologist</option>
              <option value="Dermatologist">Dermatologist</option>
              <option value="Orthopedic">Orthopedic</option>
              <option value="Pediatrician">Pediatrician</option>
              <option value="Psychiatrist">Psychiatrist</option>
              <option value="ENT">ENT</option>
              <option value="General Physician">General Physician</option>
              <option value="Gynecologist">Gynecologist</option>
            </select>
          </div>
        </div>

        <div className={styles.doctorsGrid}>
          {loading ? (
            <p>Loading doctors...</p>
          ) : filteredDoctors.length > 0 ? (
            filteredDoctors.map((doctor) => (
              <DoctorCard key={doctor.doctorId} doctor={doctor} />
            ))
          ) : (
            <p>No doctors found matching your criteria.</p>
          )}
        </div>
      </div>
      <FooterPage />
    </>
  );
};

export default PatientDocList;