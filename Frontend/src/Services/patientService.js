import axios from "axios";
import { API_BASE_URL } from "./api-config";

const getAuthHeaders = () => {
  const token = sessionStorage.getItem("token");
  if (!token) throw new Error("Authentication token not found.");
  return {
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json"
    }
  };
};

const handleError = (error, fallbackMessage) => {
  console.error("API call failed:", error);
  const message = error.response?.data?.message || fallbackMessage;
  throw new Error(message);
};

export const patientService = {
  getPatientProfileByUserId: async (userId) => {
    if (!userId) throw new Error("User ID is required to fetch patient profile.");
    try {
      const response = await axios.get(`${API_BASE_URL}/patients/profile/${userId}`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch patient profile");
    }
  },

  getAllPatients: async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/patients/all`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch all patients");
    }
  },

  updatePatientProfile: async (dto) => {
    if (!dto?.patientId) throw new Error("Patient ID is required to update profile.");
    try {
      const response = await axios.put(`${API_BASE_URL}/patients/profile`, dto, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to update patient profile");
    }
  },

  patchPatientProfile: async (dto) => {
    if (!dto?.patientId) throw new Error("Patient ID is required to patch profile.");
    try {
      const response = await axios.patch(`${API_BASE_URL}/patients/profile`, dto, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to patch patient profile");
    }
  },

  deactivatePatient: async (patientId) => {
    if (!patientId) throw new Error("Patient ID is required to deactivate.");
    try {
      const response = await axios.put(`${API_BASE_URL}/patients/${patientId}/deactivate`, {}, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to deactivate patient");
    }
  },

  getAllActiveDoctorsForPatient: async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/patients/doctors/active`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch active doctors for patient");
    }
  },

  getDoctorProfileForPatient: async (userId) => {
    if (!userId) throw new Error("User ID is required to fetch doctor profile.");
    try {
      const response = await axios.get(`${API_BASE_URL}/patients/doctors/${userId}`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch doctor profile for patient");
    }
  }
};