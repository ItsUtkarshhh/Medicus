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

export const doctorService = {
  getDoctorProfileByUserId: async (userId) => {
    if (!userId) throw new Error("User ID is required to fetch doctor profile.");
    try {
      const response = await axios.get(`${API_BASE_URL}/doctors/profile/${userId}`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch doctor profile");
    }
  },

  updateDoctorProfile: async (profileData) => {
    if (!profileData?.doctorId) throw new Error("Doctor ID is required to update profile.");
    try {
      const response = await axios.put(`${API_BASE_URL}/doctors/profile`, profileData, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to update doctor profile");
    }
  },

  patchDoctorProfile: async (patchData) => {
    if (!patchData?.doctorId) throw new Error("Doctor ID is required to patch profile.");
    try {
      const response = await axios.patch(`${API_BASE_URL}/doctors/profile`, patchData, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to patch doctor profile");
    }
  },

  getAllActiveDoctors: async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/doctors/active`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch active doctors");
    }
  },

  deactivateDoctor: async (doctorId) => {
    if (!doctorId) throw new Error("Doctor ID is required to deactivate.");
    try {
      const response = await axios.put(`${API_BASE_URL}/doctors/${doctorId}/deactivate`, {}, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to deactivate doctor");
    }
  },

  getPatientProfileForDoctor: async (patientId) => {
    console.log("Fetching patient profile for doctor:", patientId);
    if (!patientId) throw new Error("Patient ID is required to fetch patient profile.");
    console.log("Patient ID is valid, proceeding with API call.");
    try {
      const response = await axios.get(`${API_BASE_URL}/doctors/patients/${patientId}`, getAuthHeaders());
      console.log("Received patient profile data:", response.data);
      return response.data;
      } catch (error) {
      handleError(error, "Failed to fetch patient profile for doctor");
    }
  }
};